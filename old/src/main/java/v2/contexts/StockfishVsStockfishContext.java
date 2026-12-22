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

import java.io.IOException;
import java.util.Optional;

import static v2.Utils.stockfish;

public class StockfishVsStockfishContext extends StockfishSideAwareAbstractContext {

    public static final StockfishVsStockfishContext INSTANCE = new StockfishVsStockfishContext();

    private static final Logger logger = LoggerFactory.getLogger(StockfishVsStockfishContext.class);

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
        if (byFen.getStockfishNode() == null) {
            try {
                StockfishNode bestMove = stockfish(moveList);
                byFen.setStockfishNode(bestMove);
                Database.INSTANCE.saveByFen(fen, byFen);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        Optional<Move> moves = board.legalMoves().stream().filter(
                it -> it.toString().equals(byFen.getStockfishNode().getBestMove())
        ).findFirst();

        for (Move myOpponentsMove : moves.stream().toList()) {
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
//        MoveList moveList = new MoveList();
//        moveList.loadFromSan("1. e4 e5 2. Nf3 Nf6 3. d4 Nxe4 4. dxe5 Bc5 5. Bc4 Nxf2 6. Bxf7+ Kxf7 7. Qd5+ Kg6 8. Qxc5 Nxh1 ");
//        INSTANCE.run(moveList, Side.WHITE, true, null, null, null);
        INSTANCE.run(Openings.WHITE_STARTING_POSITION.getMoveList(), Side.WHITE, true, null, null);
//        INSTANCE.run(Openings.BLACK_CAROKANN_DEFENSE.getMoveList(), Side.BLACK, true);
        INSTANCE.saves();
    }

}
