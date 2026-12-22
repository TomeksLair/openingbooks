package openingsbookgenerator;

import com.fasterxml.jackson.databind.node.IntNode;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

import static database.Utils.getNote;


public class StockfishEngine {

    private static final Logger logger = LoggerFactory.getLogger(StockfishEngine.class);

    private final Stockfish stockfish;

    private static StockfishEngine chessifyStockfishEngine;

    private StockfishEngine(String path) {
        this.stockfish = new Stockfish(path);
        this.stockfish.startEngine();

    }

    public static StockfishEngine getChessifyStockfishEngine() {
        if (chessifyStockfishEngine == null) {
            chessifyStockfishEngine = new StockfishEngine("c:\\Program Files\\Chessify\\Engine\\ChessifyClientStockfish.exe");
        }
        return chessifyStockfishEngine;
    }

    public void warmup() throws IOException {
        stockfish.getBestMove("position startpos");
    }

    public static boolean suitsAnalysis(ChessDBNode chessDBNode, String dbKey) {
        if (chessDBNode == null) {
            System.err.println("Engine called in situation when it shouldn't (chessDBnode == null) ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        if (chessDBNode.moves == null) {
            System.err.println("Damaged entry in DB (moves == null): ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        int eventual = chessDBNode.
                moves.stream().filter(it -> it.score.canConvertToInt()).toList().size();

        boolean eventual2 = chessDBNode.
                moves.stream().allMatch(it -> it.score.canConvertToInt());

        return eventual < 6 && !eventual2;
    }

    public EngineNode getBestMove(MoveList moveList) {
        return getBestMove(Utils.getDbKeyBySan(moveList));
    }

    public EngineNode getBestMove(String dbKey) {
        Position byFen = Database.INSTANCE.getByFen(dbKey);
        ChessDBNode chessDBNode = byFen.getChessDBNode();


        if (suitsAnalysis(chessDBNode, dbKey)) {
            Collection<EngineNode.Move> bestMoves = stockfish.getBestMove("position fen " + dbKey).getMultiPv().values();
            for (EngineNode.Move bestMove : bestMoves) {
                Optional<MoveNode> moveNode = chessDBNode.
                        moves.stream().filter(it -> it.uci.equals(bestMove.getUci())).
                        findFirst();
                if (moveNode.isPresent()) {
                    if (!moveNode.get().score.canConvertToInt()) {
                        moveNode.get().score = new IntNode(bestMove.getCp());
                    }
                    moveNode.get().stockfishCp = bestMove.getCp();
                    moveNode.get().note = getNote(moveNode.get());
                    Database.INSTANCE.saveByFen(dbKey, byFen);
                }
            }
        }

        var moveNodes = chessDBNode.moves.stream().filter(it -> it.score.canConvertToInt())
                .sorted(Comparator.comparing(o -> o.score.asInt())).toList();

        EngineNode engineNode = new EngineNode();
        engineNode.setBestMove(new EngineNode.BestMove(moveNodes.getLast().score.asInt(), moveNodes.getLast().uci));
        return engineNode;
    }

    public void quit() {
        stockfish.stopEngine();
    }
}