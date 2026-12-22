package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Database;
import v2.Openings;
import v2.Position;
import v2.StockfishNode;
import v2.enemymovedispatchers.LichessPlebsGenerator;

import java.io.IOException;
import java.util.List;

import static v2.Utils.stockfish;

public class StockfishVsLichessPlebsContext extends StockfishSideAwareAbstractContext {

    public static final StockfishVsLichessPlebsContext INSTANCE = new StockfishVsLichessPlebsContext();

    private static final Logger logger = LoggerFactory.getLogger(StockfishVsLichessPlebsContext.class);

    @Override
    public void constructors() {

    }

    @Override
    public void loads() {
    }

    @Override
    public void saves() {

    }

    @Override
    public void dispatchEnemyMove(Openings opening, Board board, MoveList moveList,
                                  boolean calculateCpEvenItsNotNeeded,
                                  RunConfig runConfig,
                                  Long frequency) throws IOException {
        String fen = board.getFen();

        logger.info("dispatchEnemyMove FEN: {}", fen);
        logger.info("dispatchEnemyMove PGN: {}", moveList.toSanWithMoveNumbers());

        if (board.isRepetition() || board.isInsufficientMaterial() || board.isMated() || board.isStaleMate()) {
            return;
        }
        if (runConfig.getMaxDepth() != null && moveList.size() > runConfig.getMaxDepth()) {
            return;
        }

        Position byFen = Database.INSTANCE.getByFen(fen);
        if (byFen.getStockfishNode() == null && calculateCpEvenItsNotNeeded) {
            StockfishNode bestMove = stockfish(moveList);
            byFen.setStockfishNode(bestMove);
            Database.INSTANCE.saveByFen(fen, byFen);
        }

        List<Move> moves = LichessPlebsGenerator.INSTANCE.get(board, byFen.getStockfishNode().getBestMove(), frequency);

        for (Move myOpponentsMove : moves) {
            try {
                board.doMove(myOpponentsMove, true);
                moveList.add(myOpponentsMove);
                calculateBestMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);
            } finally {
                moveList.removeLast();
                board.undoMove();
            }
        }
    }

    static void main() throws IOException {
        INSTANCE.constructors();
        INSTANCE.loads();
        MoveList moveList = new MoveList();
        moveList.loadFromSan("1. f3 e5 2. g4 ");

        long i = 23_765;
        while (i > 0) {
            INSTANCE.run(moveList, Side.BLACK, true,
                    new RunConfig.RunConfigBuilder().createRunConfig(), i);
            i = (long) Math.min(i * 0.98, i - 1);
            logger.info("progress: {}", i);
        }
        INSTANCE.saves();
    }

}
