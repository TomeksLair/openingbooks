package v2;

import com.github.bhlangonijr.chesslib.move.MoveList;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static v3.Config.STOCKFISH_COMMAND;
import static v3.Config.STOCKFISH_UCI_COMMAND;

public class Utils {

    public static Map<Long, Long> LEFT_POSITION_COUNT = new ConcurrentHashMap<>();

    public static String pathify(String sanWithNumbers) {
        String[] split = sanWithNumbers.split(" ");

        StringBuilder retVal = new StringBuilder();
        retVal.append(split[0]);
        for (int i = 1; i < split.length; i++) {
            if (i % 3 == 1) {
                retVal.append(" ");
            } else {
                retVal.append("/");
            }
            retVal.append(split[i]);
        }
        return retVal.toString();
    }

    public static StockfishNode stockfish(MoveList moveList) throws IOException {
        for (int i = 0; i < 3; i++) {
            try {
                Stockfish stockfish = new Stockfish(STOCKFISH_COMMAND, STOCKFISH_UCI_COMMAND);
                stockfish.startEngine();
                StockfishNode bestMove = stockfish.getBestMove(moveList);
                stockfish.stopEngine();
                return bestMove;
            } catch (Exception ignored) {
            }
        }
        throw new RuntimeException();
    }
}
