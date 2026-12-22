package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Openings;

import java.io.IOException;

public class StockfishVsAllContext extends StockfishSideAwareAbstractContext {

    public static final StockfishVsAllContext INSTANCE = new StockfishVsAllContext();

    private static final Logger logger = LoggerFactory.getLogger(StockfishVsAllContext.class);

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

        for (Move myOpponentsMove : board.legalMoves()) {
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
        INSTANCE.run(
                Openings.BLACK_CAROKANN_DEFENSE.getMoveList(),
                Side.BLACK,
                false,
                new RunConfig.RunConfigBuilder().
                        setAdvantageThreshold(0).
                        setMaxDepth(8).
                        createRunConfig(),
                null);
        INSTANCE.saves();
    }

}
