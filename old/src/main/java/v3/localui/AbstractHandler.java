package v3.localui;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Utils;
import v3.battles.LocalTexel;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Random;

public class AbstractHandler {

    private final Random random = new Random();

    private final LocalTexel localTexel;

    public AbstractHandler(LocalTexel localTexel) {
        this.localTexel = localTexel;
    }

    protected String getTexelBestMove(MoveList moveList) throws IOException {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        long x = random.nextInt(5) + 1;

        String firstTry = localTexel.getBestMove(moveList, 3, 3000, 1000).getBestMove().getUci();

        Optional<Move> first = board.legalMoves().stream().filter(it -> it.toString().equals(firstTry)).findFirst();
        if (first.isPresent()) {
            if (board.getPiece(first.get().getTo()) != Piece.NONE ||
                    board.getPiece(first.get().getFrom()) == Piece.WHITE_KING &&
                            board.getPiece(first.get().getFrom()) == Piece.BLACK_KING || board.isKingAttacked()) {
                Utils.sleep(1, (4L * x + 1) * 30);
                return firstTry;
            }
        }

        long enginePower = ChronoUnit.DAYS.between(LocalDate.of(
                2026, 9, 13), LocalDate.now());

        String uci = localTexel.getBestMove(moveList, 2, 3000, 107).getBestMove().getUci();

        Optional<Move> first1 = board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst();
        if (first1.isPresent()) {
            if (board.getPiece(first1.get().getTo()) == Piece.NONE &&
                    board.getPiece(first1.get().getFrom()) != Piece.WHITE_KING &&
                    board.getPiece(first1.get().getFrom()) != Piece.BLACK_KING && !board.isKingAttacked()) {
                Utils.sleep(x * x * 100, (x + 1) * (x + 1) * 100);
            } else {
                Utils.sleep(1, (4 * x + 1) * 30);
            }
        }
        return uci;
    }

    enum GameType {
        ULTRA_BULLET_JEDNA_CZWARTA, BLITZ_TRZY_PLUS_ZERO, BULLET_JEDEN_PLUS_ZERO
    }

}
