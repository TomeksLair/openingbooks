package chess.stockfish;

import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Stockfish;
import v2.StockfishNode;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public abstract class IStockfishService {

    private static final Logger logger = LoggerFactory.getLogger(IStockfishService.class);

    private static final ReentrantLock reentrantLock = new ReentrantLock();

    public abstract StockfishNode getBestMove(String fen, MoveList moves, Side sideToMove) throws InterruptedException, IOException;

    public abstract StockfishNode getBestMoveCacheOnly(String fen, MoveList moves, Side sideToMove) throws InterruptedException, IOException;

    public static StockfishNode trulyRunProcessNotCache(String fen, String processCommand, String uciCommand, List<String> postponedLogz) throws IOException, InterruptedException {
        if (!reentrantLock.tryLock(310, TimeUnit.SECONDS)) {
            throw new RuntimeException();
        }
        try {
            for(String line : postponedLogz){
                logger.info(line);
            }
            Stockfish stockfish = new Stockfish(processCommand, uciCommand);
            stockfish.startEngine();
            StockfishNode bestMove = stockfish.getBestMove(fen, 10000);
            stockfish.stopEngine();
            return bestMove;
        } finally {
            reentrantLock.unlock();
        }
    }

}
