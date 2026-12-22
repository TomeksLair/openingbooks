package v3.battles;

import com.fasterxml.jackson.databind.node.IntNode;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

import static database.Utils.getDbKeyBySan;
import static database.Utils.getNote;

public class StockfishEngine implements IUCIEngine {

    private static final Logger logger = LoggerFactory.getLogger(StockfishEngine.class);

    private final Stockfish stockfish;

    private static StockfishEngine chessifyStockfishEngine;

    private StockfishEngine(String path) {
        this.stockfish = new Stockfish(path);
        this.stockfish.startEngine();

    }

    public static StockfishEngine getChessifyStockfishEngine() {
        if (chessifyStockfishEngine == null) {
            chessifyStockfishEngine = new StockfishEngine("C:\\Program Files\\Chessify\\Engine\\ChessifyClientStockfish.exe");
        }
        return chessifyStockfishEngine;
    }

    public void warmup() throws IOException {
        stockfish.getBestMove("position startpos");
    }

    public EngineNode getBestMove(String dbKey) {
        Position byFen = Database.INSTANCE.getByFen(dbKey);
        ChessDBNode chessDBNode = byFen.getChessDBNode();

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
                moves.stream().filter(it -> it.stockfishCp != null).toList().size();

        boolean eventual2 = chessDBNode.
                moves.stream().filter(it -> it.stockfishCp == null).toList().isEmpty();

        if (eventual < 6 && !eventual2) {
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

//    if (chessDBNode.
//        moves.stream().anyMatch(it -> !it.score.canConvertToInt())) {
//      System.err.println("All children should be filled but aren't");
//      System.exit(-1);
//    }

        var moveNodes = chessDBNode.moves.stream().sorted(Comparator.comparing(o -> o.score.asInt())).toList();

        EngineNode engineNode = new EngineNode();
        engineNode.setBestMove(new EngineNode.BestMove(moveNodes.getLast().score.asInt(), moveNodes.getLast().uci));
        return engineNode;
    }

    @Override
    public EngineNode getBestMove(MoveList moveList, int tolerance, boolean random) throws IOException {
        String dbKey = Utils.getDbKeyBySan(moveList);
        Position byFen = Database.INSTANCE.getByFen(dbKey);
        ChessDBNode chessDBNode = byFen.getChessDBNode();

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

        List<MoveNode> eventual = new ArrayList<>(chessDBNode.
                moves.stream().filter(it -> it.stockfishCp != null).toList());

        if (eventual.size() < 6 && eventual.size() < chessDBNode.moves.size()) {
            Collection<EngineNode.Move> bestMoves = stockfish.getBestMove(moveList).getMultiPv().values();
            for (EngineNode.Move bestMove : bestMoves) {
                Optional<MoveNode> moveNode = chessDBNode.
                        moves.stream().filter(it -> it.uci.equals(bestMove.getUci())).
                        findFirst();
                if (moveNode.isPresent()) {
                    moveNode.get().score = new IntNode(bestMove.getCp());
                    moveNode.get().stockfishCp = bestMove.getCp();
                    moveNode.get().note = getNote(moveNode.get());
                    Database.INSTANCE.saveByFen(getDbKeyBySan(moveList), byFen);
                }
            }
        }
        int max = Collections.max(chessDBNode.
                moves.stream().filter(it -> it.stockfishCp != null).map(it -> it.stockfishCp).toList());
        eventual = new ArrayList<>(chessDBNode.
                moves.stream().filter(it -> it.stockfishCp != null).

                filter(it -> Math.abs(max - it.stockfishCp) <= 0).toList());

        if (random) {
            Collections.shuffle(eventual);
        } else {
            eventual.sort(Comparator.comparing(o -> o.uci));
        }

        EngineNode engineNode = new EngineNode();
        engineNode.setBestMove(new EngineNode.BestMove(eventual.getFirst().score.asInt(), eventual.getFirst().uci));
        return engineNode;
    }

    public void quit() {
        stockfish.stopEngine();
    }
}