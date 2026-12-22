package chess.stockfish;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.MoveList;
import jdk.jshell.spi.ExecutionControl;
import v2.StockfishNode;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class StockfishFactory {

    //    private static final String PATH = "/home/orange/Downloads/stockfish18/stockfish-ubuntu-x86-64-avx2";

    public static IStockfishService getTimeoutingStockfish() {
        return new StockfishService(
                "timeout 31 ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'",
                "go depth 30",
                Collections.singleton("/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30/"),
                "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30/"
        );
    }

    public static IStockfishService getMovetime300000Stockfish() {
        return new StockfishService(
                "ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'",
                "go depth 30 movetime 300000",
                Collections.singleton("/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 300000/"),
                "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 300000/"
        );
    }

    public static IStockfishService getMovetime30000Stockfish() {
        return new StockfishService(
                "ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'",
                "go depth 30 movetime 30000",
                Collections.singleton("/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 30000/"),
                "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 30000/"
        );
    }

    public static IStockfishService getMovetime10000Stockfish() {
        return new StockfishService(
                "ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'",
                "go depth 30 movetime 10000",
                List.of(
                        "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 10000/",
                        "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 300000/",
                        "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30/"),
                "/opt/IdeaProjects/OpeningBooks/stockfish-cache/18/go depth 30 movetime 10000/"
        );
    }

    public static IStockfishService getFacade() {
        return new IStockfishService() {

            private final IStockfishService timeuting = StockfishFactory.getTimeoutingStockfish();

            private final IStockfishService limited = StockfishFactory.getMovetime30000Stockfish();

            @Override
            public StockfishNode getBestMove(String fen, MoveList moves, Side sideToMove) throws InterruptedException, IOException {
                try {
                    return timeuting.getBestMoveCacheOnly(fen, moves, sideToMove);
                } catch (Exception e) {
                    try {
                        return limited.getBestMoveCacheOnly(fen, moves, sideToMove);
                    } catch (Exception ex) {
                        try {
                            return timeuting.getBestMove(fen, moves, sideToMove);
                        } catch (Exception e2) {
                            return limited.getBestMove(fen, moves, sideToMove);
                        }
                    }
                }
            }

            @Override
            public StockfishNode getBestMoveCacheOnly(String fen, MoveList moves, Side sideToMove) throws
                    InterruptedException, IOException {
                throw new RuntimeException();
            }


        };
    }
}