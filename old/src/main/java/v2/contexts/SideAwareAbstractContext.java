package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Openings;

import java.io.IOException;

public abstract class SideAwareAbstractContext extends IContext {

    private static final Logger logger = LoggerFactory.getLogger(SideAwareAbstractContext.class);


    protected abstract void calculateBestMove(
            Openings opening,
            Board board,
            MoveList moveList,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException;

    public void run(MoveList moveList, Side bookForWhom, boolean calculateCpEvenItsNotNeeded,
                    RunConfig runConfig,
                    Long frequency) throws IOException {
        internalRun(null, moveList, bookForWhom, calculateCpEvenItsNotNeeded, runConfig, frequency);
    }

    private void internalRun(
            Openings opening,
            MoveList moveList,
            Side bookForWhom,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException {
        Board board = new Board();

        for (Move move : moveList) {
            board.doMove(move, true);
        }

        if (board.getSideToMove() == bookForWhom) {
            calculateBestMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);
        } else {
            dispatchEnemyMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);
        }
    }

    public void run(
            Openings opening,
            Side bookForWhom,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException {
        internalRun(opening, new MoveList(opening.getMoveList()), bookForWhom, calculateCpEvenItsNotNeeded,
                runConfig, frequency);
    }


    public abstract void dispatchEnemyMove(
            Openings opening,
            Board board,
            MoveList moveList,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException;

}
