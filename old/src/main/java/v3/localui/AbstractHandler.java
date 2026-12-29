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

        var uciResponse = localTexel.getBestMove(moveList, 6, 3000, 1000);

        // the only legal move - we are not thinking

        if (uciResponse.getMultiPv() == null || uciResponse.getMultiPv().size() <= 1) {
            Utils.sleepUntil(start + x * x * gameType.getNonTakeDelay(),
                    start + 3 * (x + 1) * (x + 1) * gameType.getNonTakeDelay() / 2);
            Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
            return uciResponse.getBestMove().getUci();
        }

        int bestMoveMark = uciResponse.getBestMove().getCp();

        // the only good move - we are not thinking

        List<EngineNode.Move> notSoBadCandidates =
                uciResponse.getMultiPv().values().stream().filter(
                                it -> (it.getCp() + 49) / 100 == (bestMoveMark + 49) / 100).
                        toList();

        if (notSoBadCandidates.size() <= 1) {
            Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
            return uciResponse.getBestMove().getUci();
        }

        // firstly we are seeking for taking or castling:

        Optional<EngineNode.Move> takesOrCastling = notSoBadCandidates.stream().filter(move -> {
            Optional<Move> takesOrCastlingFromApi = legalMoves.stream().filter(it -> it.toString().equals(move.getUci())).findFirst();
            if (takesOrCastlingFromApi.isEmpty()) {
                return false;
            }
            if (move.getCp() >= 20_000) {
                return true;
            }
            if (
                    board.getPiece(takesOrCastlingFromApi.get().getFrom()) != Piece.WHITE_KING &&
                            board.getPiece(takesOrCastlingFromApi.get().getFrom()) != Piece.BLACK_KING &&
                            board.getPiece(takesOrCastlingFromApi.get().getTo()) != Piece.NONE) {
                return true;
            }
            if ((board.getPiece(takesOrCastlingFromApi.get().getFrom()) == Piece.WHITE_KING ||
                    board.getPiece(takesOrCastlingFromApi.get().getFrom()) == Piece.BLACK_KING)) {
                return List.of("e1g1", "e8g8", "e1c1", "e8c8").contains(move.getUci());
            }
            return false;
        }).findFirst();

        if (takesOrCastling.isPresent()) {
            Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
            return takesOrCastling.get().getUci();
        }

        // check - we are not thinking

        if (board.isKingAttacked()) {
            Optional<EngineNode.Move> anyInCaseOfKingAttack = notSoBadCandidates.stream().filter(move -> {
                Optional<Move> anyInCaseOfKingAttackFromApi = legalMoves.stream().filter(it -> it.toString().equals(move.getUci())).findFirst();
                return anyInCaseOfKingAttackFromApi.isPresent();
            }).findFirst();
            if (anyInCaseOfKingAttack.isPresent()) {
                Utils.sleepUntil(start + 1, start + (4L * x + 1) * gameType.getTakeDelay());
                return anyInCaseOfKingAttack.get().getUci();
            }
        }

        //any apart from aggressive pawn push, return of the knight or stupid king walk

        Optional<EngineNode.Move> anyApartFromAggressivePawnPushReturnOfTheKnight = notSoBadCandidates.stream().filter(move -> {
            Optional<Move> first2 = legalMoves.stream().filter(it -> it.toString().equals(move.getUci())).findFirst();
            if (first2.isPresent()) {
                if (board.getPiece(first2.get().getFrom()) == Piece.WHITE_KING || board.getPiece(first2.get().getFrom()) == Piece.BLACK_KING) {
                    logger.info("Stuping king walk: {}", move.getUci());
                    return false;
                }
                if (board.getPiece(first2.get().getFrom()) == Piece.WHITE_PAWN || board.getPiece(first2.get().getFrom()) == Piece.BLACK_PAWN) {
                    if (!List.of("a2a4", "h2h4", "a7a5", "h7h5").contains(move.getUci())) {
                        return true;
                    } else {
                        logger.info("Aggressive pawn push: {}", move.getUci());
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

        board.setSideToMove(board.getSideToMove().flip());
        EngineNode danger = localTexel.getBestMove(board.getFen(false, true), 6, 3000, 1000);

        return "think!<br />" + danger.getBestMove().getUci();

//        if (anyApartFromAggressivePawnPushReturnOfTheKnight.isPresent()) {
//            Utils.sleepUntil(start + x * x * gameType.getNonTakeDelay(),
//                    start + 3 * (x + 1) * (x + 1) * gameType.getNonTakeDelay() / 2);
//            return anyApartFromAggressivePawnPushReturnOfTheKnight.get().getUci();
//        }
//
//        Utils.sleepUntil(start + x * x * gameType.getNonTakeDelay(),
//                start + 3 * (x + 1) * (x + 1) * gameType.getNonTakeDelay() / 2);
//        return uciResponse.getBestMove().getUci();
    }

}
