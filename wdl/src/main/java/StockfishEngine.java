import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

public class StockfishEngine {

    private static final Logger logger = LoggerFactory.getLogger(StockfishEngine.class);

    private final Stockfish stockfish;

    private static StockfishEngine chessifyStockfishEngine;

    private StockfishEngine(String path) {
        this.stockfish = new Stockfish(path);
        this.stockfish.startEngine();

        Runtime.getRuntime().addShutdownHook(new Thread(stockfish::stopEngine));
    }

    public static StockfishEngine getChessifyStockfishEngine() {
        if (chessifyStockfishEngine == null) {
            chessifyStockfishEngine = new StockfishEngine("C:\\Program Files (x86)\\Chessify\\Cloud Engine 3.0\\ChessifyClientStockfish.exe");
        }
        return chessifyStockfishEngine;
    }

    public void warmup() throws IOException {
        stockfish.getBestMove("position startpos");
    }

    public EngineNode getBestMove(MoveList moveList, boolean random) throws IOException {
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

        if (eventual.isEmpty()) {
            Collection<EngineNode.Move> bestMoves = stockfish.getBestMove(moveList).getMultiPv().values();
            for (EngineNode.Move bestMove : bestMoves) {
                Optional<MoveNode> moveNode = chessDBNode.
                        moves.stream().filter(it -> it.uci.equals(bestMove.getUci())).
                        findFirst();
                if (moveNode.isPresent()) {
                    moveNode.get().stockfishCp = bestMove.getCp();
                    Database.INSTANCE.saveByFen(Utils.getDbKeyBySan(moveList), byFen);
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

}