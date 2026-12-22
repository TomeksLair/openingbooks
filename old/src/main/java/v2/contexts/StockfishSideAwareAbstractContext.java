package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Database;
import v2.Openings;
import v2.Position;
import v2.StockfishNode;

import java.io.IOException;

import static v2.Utils.stockfish;

public abstract class StockfishSideAwareAbstractContext extends SideAwareAbstractContext {

    private static final Logger logger = LoggerFactory.getLogger(StockfishSideAwareAbstractContext.class);


    protected void calculateBestMove(
            Openings opening,
            Board board,
            MoveList moveList,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException {
        String fen = board.getFen();

        logger.info("calculateBestMove FEN: {}", fen);
        logger.info("calculateBestMove PGN: {}", moveList.toSanWithMoveNumbers());

        if (board.isRepetition() || board.isInsufficientMaterial() || board.isMated() || board.isStaleMate()) {
            return;
        }
        if (runConfig.getMaxDepth() != null && moveList.size() > runConfig.getMaxDepth()) {
            return;
        }

        Position byFen = Database.INSTANCE.getByFen(fen);
        if (byFen.getStockfishNode() == null) {
            StockfishNode bestMove = stockfish(moveList);
            byFen.setStockfishNode(bestMove);
            Database.INSTANCE.saveByFen(fen, byFen);
        }

        if (runConfig.getAdvantageThreshold() != null &&
                byFen.getStockfishNode().getCp() >= runConfig.getAdvantageThreshold()) {
            logger.info("Skipping because of outstanding advantage!");
            return;
        }

        try {
            Move myPreparedMove = board.legalMoves().stream().filter(
                    it -> it.toString().equals(byFen.getStockfishNode().getBestMove())
            ).toList().getFirst();

            board.doMove(myPreparedMove, true);
            moveList.add(myPreparedMove);


            dispatchEnemyMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);


        } finally {
            moveList.removeLast();
            board.undoMove();
        }

    }

    public abstract void dispatchEnemyMove(
            Openings opening,
            Board board,
            MoveList moveList,
            boolean calculateCpEvenItsNotNeeded,
            RunConfig runConfig,
            Long frequency) throws IOException;

}
