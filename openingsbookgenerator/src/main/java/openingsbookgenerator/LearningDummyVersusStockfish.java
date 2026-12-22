package openingsbookgenerator;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.ManualCpUpdater;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static database.Utils.getDbKeyBySan;

public class LearningDummyVersusStockfish {

    private static final Logger logger = LoggerFactory.getLogger(LearningDummyVersusStockfish.class);

    static void main() {
        extracted();
    }

    private static void extracted() {

        LearningDummy white = new LearningDummy();
        StockfishEngine black = StockfishEngine.getChessifyStockfishEngine();

        Board board = new Board();
        MoveList moveList = new MoveList();

        try {
            while (!board.isMated() && !board.isDraw()) {

                Utils.getFromDB(moveList, false, false, true);
                EngineNode stockfishNode = board.getSideToMove() == Side.BLACK ?
                        black.getBestMove(moveList) : white.getBestMove(moveList);
                Move next = board.legalMoves().stream().filter(it -> it.toString().equals(stockfishNode.getBestMove().getUci())).toList().getFirst();


                board.doMove(next, true);
                moveList.add(next);
                System.err.println(moveList.toSanWithMoveNumbers());
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveList));
        while (!moveList.isEmpty()) {
            logger.info(moveList.toSanWithMoveNumbers());
            moveList.removeLast();
            ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveList));
        }

        StockfishEngine.getChessifyStockfishEngine().quit();
    }

}
