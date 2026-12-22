package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Database;
import v2.Position;

import java.io.IOException;
import java.util.List;

public class BestPvFinder extends IContext {

    private static final Logger logger = LoggerFactory.getLogger(BestPvFinder.class);

    public static BestPvFinder INSTANCE = new BestPvFinder();

    @Override
    public void constructors() {

    }

    @Override
    public void loads() {
    }

    @Override
    public void saves() {
    }


    public void run(MoveList moveList) throws IOException {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }

        run(board, moveList);

    }

    public void run(Board board, MoveList moveList) throws IOException {
        String fen = board.getFen();

        Position byFen = Database.INSTANCE.getByFen(fen);

        List<Move> moves = board.legalMoves();

        for (Move move : moves) {
            try {
                board.doMove(move);
                moveList.add(move);

                Position byFen1 = Database.INSTANCE.getByFen(board.getFen());
                if (byFen1.getManualCp() != null && byFen1.getManualCp() == -byFen.getManualCp()) {
                    run(board, moveList);
                    logger.info("{}{} Maintain FEN: [{}] [{}] ", "  ".repeat(board.getMoveCounter()), board.getSideToMove() == Side.BLACK ? "  " : "", board.getFen(), byFen.getManualCp());
                    logger.info("{}{} Maintain PGN: [{}] [{}] ", "  ".repeat(board.getMoveCounter()), board.getSideToMove() == Side.BLACK ? "  " : "", moveList.toSanWithMoveNumbers(), byFen.getManualCp());
                    return;
                }

            } finally {
                moveList.removeLast();
                board.undoMove();
            }
        }


    }

    public static void main() throws IOException {
        INSTANCE.constructors();
        INSTANCE.loads();
        INSTANCE.run(new MoveList());
        INSTANCE.saves();
    }

}
