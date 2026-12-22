package v3.battles;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.ManualCpUpdater;
import database.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static database.Utils.*;

public class Battleship {

    private static final Logger logger = LoggerFactory.getLogger(Battleship.class);

    static void main() {
        extracted("");
    }

    private static void extracted(String san) {

        IUCIEngine white = StockfishEngine.getChessifyStockfishEngine();
        IUCIEngine black = StockfishEngine.getChessifyStockfishEngine();

        boolean queryChessDbCn = true;

        Board board = new Board();
        MoveList moveList = new MoveList();

        {
            MoveList input = new MoveList();
            input.loadFromSan(san);

            for (Move move : input) {
                {
                    Position fromDB = getFromDB(getDbKeyBySan(moveList), queryChessDbCn || useEndGameTableBase(moveList), false, true);
                    if (fromDB.getChessDBNode() != null && fromDB.getChessDBNode().status.equals("ok") &&
                            fromDB.getChessDBNode().moves.stream().noneMatch(it -> it.score.canConvertToInt())
                    ) {
                        queryChessDbCn = false;
                    }
                }
                board.doMove(move, true);
                moveList.add(move);
            }
        }

        int lastWhiteScore = Integer.MAX_VALUE;
        int lastBlackStore = Integer.MIN_VALUE;

        try {
            while (!board.isMated() && !board.isDraw() && !useEndGameTableBase(moveList)) {

                {
                    Position fromDB = getFromDB(moveList, queryChessDbCn || useEndGameTableBase(moveList), false, true);
                    if (fromDB.getChessDBNode() != null && fromDB.getChessDBNode().status.equals("ok") &&
                            fromDB.getChessDBNode().moves.stream().noneMatch(move -> move.score.canConvertToInt())
                    ) {
                        queryChessDbCn = false;
                    }
                }

                EngineNode stockfishNode = board.getSideToMove() == Side.BLACK ?
                        black.getBestMove(moveList, 0, true) : white.getBestMove(moveList, 0, true);
                if (board.getSideToMove() == Side.BLACK) {
                    lastBlackStore = stockfishNode.getBestMove().getCp();
                } else {
                    lastWhiteScore = stockfishNode.getBestMove().getCp();
                }
                Move next = board.legalMoves().stream().filter(it -> it.toString().equals(stockfishNode.getBestMove().getUci())).toList().getFirst();
                board.doMove(next, true);
                moveList.add(next);
                logger.info("{} [{} vs {} ({})]", moveList.toSanWithMoveNumbers(), lastWhiteScore, lastBlackStore, board.getHalfMoveCounter());
                logger.info("{} moves {}", (new Board()).getFen(false, true), String.join(" ", moveList.stream().map(Move::toString).toList()));


//        if (stopCondition(lastBlackStore, lastWhiteScore, moveList)) {
//          break;
//        }

                if (Math.abs(lastBlackStore) > 20_000 && Math.abs(lastWhiteScore) > 20_000 &&
                        Math.abs(lastBlackStore) <= 25_000 && Math.abs(lastWhiteScore) <= 25_000) {
                    break;
                }
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveList));
        while (!moveList.isEmpty()) {
            moveList.removeLast();
            ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveList));
        }

    }

    private static boolean stopCondition(int lastBlackStore, int lastWhiteScore, MoveList moveList) {
        switch (Math.max(Math.abs(lastBlackStore), Math.abs(lastWhiteScore))) {
//      case 0:
            case 1:
                if (moveList.size() > 3) {
                    return true;
                }
                break;
            default:
                return true;
        }
        return false;
    }
}
