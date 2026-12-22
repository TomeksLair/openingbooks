package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.Database;
import v2.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ManualCpUpdater extends IContext {

    private static final Logger logger = LoggerFactory.getLogger(ManualCpUpdater.class);

    public static ManualCpUpdater INSTANCE = new ManualCpUpdater();

    @Override
    public void constructors() {

    }

    @Override
    public void loads() {
    }

    @Override
    public void saves() {
    }


    public void run(MoveList moveList) {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }

        run(board);

    }

    public void run(Board board) {
        String fen = board.getFen();

        Position byFen = Database.INSTANCE.getByFen(fen);

        List<Move> moves = board.legalMoves();
        List<Integer> subCp = new ArrayList<>(moves.size());
        for (Move move : moves) {
            try {
                board.doMove(move);

                Position byFen1 = Database.INSTANCE.getByFen(board.getFen());
                if (byFen1.getManualCp() != null || byFen1.getMasters() != null || byFen1.getStockfishNode() != null) {
                    run(board);
                    byFen1 = Database.INSTANCE.getByFen(board.getFen());
                    if (byFen1.getManualCp() != null) {
                        subCp.add(byFen1.getManualCp());
                    }
                }

            } finally {
                board.undoMove();
            }
        }

        try {
            Integer backup = byFen.getManualCp();
            if (subCp.isEmpty()) {
                if (byFen.getStockfishNode() != null) {
                    byFen.setManualCp(byFen.getStockfishNode().getCp());
                }
            } else {
                int manualCp = -Collections.min(subCp);
                byFen.setManualCp(manualCp);
            }
            logger.info("{}{} Maintain FEN: [{}] [{}] ", "  ".repeat(board.getMoveCounter()), board.getSideToMove() == Side.BLACK ? "  " : "", fen, byFen.getManualCp());
            if (!Objects.equals(byFen.getManualCp(), backup)) {
                Database.INSTANCE.saveByFen(fen, byFen);
            }
        } catch (Exception ignored) {

        }
    }

    public static void main() {
        INSTANCE.constructors();
        INSTANCE.loads();
        INSTANCE.run(new MoveList());
        INSTANCE.saves();
    }

}
