package v3.localui;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v3.battles.EngineNode;
import v3.battles.LocalTexel;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class AbstractHandler {

    private static final Logger logger = LoggerFactory.getLogger(AbstractHandler.class);

    private final Random random = new Random();

    private final LocalTexel localTexel;
    private final GameType gameType;

    public AbstractHandler(LocalTexel localTexel, GameType gameType) {
        this.localTexel = localTexel;
        this.gameType = gameType;
    }

    protected String getTexelBestMove(MoveList moveList) throws IOException {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        List<Move> legalMoves = board.legalMoves();

        long x = random.nextInt(5) + 1;

        long start = System.currentTimeMillis();

        var firstTry = localTexel.getBestMove(moveList, 6, 3000, 1000);

        Optional<Move> first = legalMoves.stream().filter(it -> it.toString().equals(firstTry.getBestMove().getUci())).findFirst();
        if (first.isPresent()) {
            if (board.getPiece(first.get().getTo()) != Piece.NONE ||
                    (List.of("e1g1", "e8g8", "e1c1", "e8c8").contains(first.toString()) &&
                            (board.getPiece(first.get().getFrom()) == Piece.WHITE_KING
                                    || board.getPiece(first.get().getFrom()) == Piece.BLACK_KING))
                    || board.isKingAttacked()) {
                Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
                return firstTry.getBestMove().getUci();
            }
        }

        var uci = localTexel.getBestMove(moveList, 6, 3000, 112);

        Optional<EngineNode.Move> first3 = uci.getMultiPv().values().stream().filter(move -> {
            if (board.isKingAttacked()) {
                return true;
            }
            Optional<Move> first2 = legalMoves.stream().filter(it -> it.toString().equals(move.getUci())).findFirst();
            if (first2.isPresent()) {
                if (board.getPiece(first2.get().getTo()) == Piece.NONE && (board.getPiece(first2.get().getFrom()) == Piece.WHITE_KING || board.getPiece(first2.get().getFrom()) == Piece.BLACK_KING)) {
                    if (List.of("e1g1", "e8g8", "e1c1", "e8c8").contains(move.getUci())) {
                        return true;
                    } else {
                        logger.info("Stuping king walk: " + move.getUci());
                        return false;
                    }
                }
                if (board.getPiece(first2.get().getFrom()) == Piece.WHITE_PAWN || board.getPiece(first2.get().getFrom()) == Piece.BLACK_PAWN) {
                    if (!List.of("a2a4", "h2h4", "a7a5", "h7h5").contains(move.getUci())) {
                        return true;
                    } else {
                        logger.info("Aggressive pawn push: " + move.getUci());
                        return false;
                    }
                }
                if (board.getPiece(first2.get().getTo()) == Piece.NONE && board.getPiece(first2.get().getFrom()) == Piece.WHITE_KNIGHT) {
                    if (!move.getUci().endsWith("b1") && !move.getUci().endsWith("g1")) {
                        return true;
                    } else {
                        logger.info("Return of the knight: " + move.getUci());
                        return false;
                    }
                }
                if (board.getPiece(first2.get().getTo()) == Piece.NONE && board.getPiece(first2.get().getFrom()) == Piece.BLACK_KNIGHT) {
                    if (!move.getUci().endsWith("b8") && !move.getUci().endsWith("g8")) {
                        return true;
                    } else {
                        logger.info("Return of the knight: " + move.getUci());
                        return false;
                    }
                }
            }
            return true;
        }).findFirst();

        if (first3.isPresent()) {
            Optional<Move> first1 = legalMoves.stream().filter(it -> it.toString().equals(first3.get().getUci())).findFirst();
            if (first1.isPresent()) {

                if (board.getPiece(first1.get().getTo()) == Piece.NONE && board.getPiece(first1.get().getFrom()) != Piece.WHITE_KING && board.getPiece(first1.get().getFrom()) != Piece.BLACK_KING && !board.isKingAttacked()) {
                    Utils.sleepUntil(start + x * x * gameType.getNonTakeDelay(),
                            start + 3 * (x + 1) * (x + 1) * gameType.getNonTakeDelay() / 2);
                } else {
                    Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
                }
            }
            return first3.get().getUci();
        }

        Optional<Move> first1 = legalMoves.stream().filter(it -> it.toString().equals(uci.getBestMove().getUci())).findFirst();
        if (first1.isPresent()) {

            if (board.getPiece(first1.get().getTo()) == Piece.NONE && board.getPiece(first1.get().getFrom()) != Piece.WHITE_KING && board.getPiece(first1.get().getFrom()) != Piece.BLACK_KING && !board.isKingAttacked()) {
                Utils.sleepUntil(start + x * x * gameType.getNonTakeDelay(),
                        start + 3 * (x + 1) * (x + 1) * gameType.getNonTakeDelay() / 2);
            } else {
                Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
            }
        }
        return uci.getBestMove().getUci();
    }

}
