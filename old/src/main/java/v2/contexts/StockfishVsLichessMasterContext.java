package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.*;
import v2.enemymovedispatchers.LichessMastersGenerator;

import java.io.IOException;
import java.util.List;

import static v2.Utils.stockfish;

public class StockfishVsLichessMasterContext extends StockfishSideAwareAbstractContext {


    public static final StockfishVsLichessMasterContext INSTANCE = new StockfishVsLichessMasterContext();

    private static final Logger logger = LoggerFactory.getLogger(StockfishVsLichessMasterContext.class);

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
    public void dispatchEnemyMove(Openings opening,
                                  Board board,
                                  MoveList moveList,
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

        List<Move> moves = LichessMastersGenerator.INSTANCE.get(board, byFen.getStockfishNode().getBestMove(), frequency);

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
        long i = 9;
        while (i > 0) {
            try {
                // Nh3
                INSTANCE.run(
                        Openings.BLACK_AMAR_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // Na3
                INSTANCE.run(
                        Openings.BLACK_SODIUM_ATTACK.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // a3
                INSTANCE.run(
                        Openings.BLACK_ANDERSSENS_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // a4
                INSTANCE.run(
                        Openings.BLACK_WARE_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // d3
                INSTANCE.run(
                        Openings.BLACK_MIESES_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // f3
                INSTANCE.run(
                        Openings.BLACK_MIESES_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                i = (long) Math.min(i * 0.98, i - 1);
                Utils.LEFT_POSITION_COUNT.clear();
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        i = 9;
        while (i > 0) {
            try {

                // b3
                INSTANCE.run(
                        Openings.BLACK_NIMZOLARSEN_ATTACK.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // b4
                INSTANCE.run(
                        Openings.BLACK_POLISH_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // c3
                INSTANCE.run(
                        Openings.BLACK_SARAGOSSA_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // c4
                INSTANCE.run(
                        Openings.BLACK_ENGLISH_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // e4
                INSTANCE.run(
                        Openings.BLACK_CAROKANN_DEFENSE.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);
                INSTANCE.run(
                        Openings.BLACK_SICILIAN_DEFENSE.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);
                // d4
                INSTANCE.run(
                        Openings.BLACK_QUEENS_PAWN_GAME.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // f4
                INSTANCE.run(
                        Openings.BLACK_BARNES_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // g3
                INSTANCE.run(
                        Openings.BLACK_HUNGARIAN_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);
                // g4
                INSTANCE.run(
                        Openings.BLACK_GROB_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // h3
                INSTANCE.run(
                        Openings.BLACK_CLEMENZ_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);
                // h4
                INSTANCE.run(
                        Openings.BLACK_KADAS_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // Nc3
                INSTANCE.run(
                        Openings.BLACK_VAN_GEET_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // Nf3
                INSTANCE.run(
                        Openings.BLACK_ZUKERTORT_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                // e3
                INSTANCE.run(
                        Openings.BLACK_VANT_KRUIJS_OPENING.getMoveList(),
                        Side.BLACK, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                INSTANCE.run(
                        Openings.WHITE_STARTING_POSITION.getMoveList(),
                        Side.WHITE, true,
                        new RunConfig.RunConfigBuilder().createRunConfig(), i);

                Utils.LEFT_POSITION_COUNT.clear();
                logger.info("progress: {}", i);
                i = (long) Math.min(i * 0.98, i - 1);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        INSTANCE.saves();
    }

}
//{1=65485, 2=27230, 3=16799, 4=13610, 5=10989, 6=8355, 7=7161}