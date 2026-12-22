package openingsbookgenerator;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Position;
import database.Utils;

import java.util.Collections;

import static database.Utils.SCORE_THEN_UCI_MOVE_NODE_COMPARATOR;


public class LearningDummy {

    public EngineNode getBestMove(MoveList moveList) {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        EngineNode engineNode = new EngineNode();

        String candidate = getStoredOrOverridenBestMove(moveList);

        if (candidate == null) {
            StockfishEngine.getChessifyStockfishEngine().getBestMove(Utils.getDbKeyBySan(moveList));
            candidate = board.legalMoves().getFirst().toString();
        }

        engineNode.setBestMove(new EngineNode.BestMove(0, candidate));
        return engineNode;
    }

    private static String getStoredOrOverridenBestMove(MoveList moveList) {
        switch (moveList.toSanWithMoveNumbers()) {
            case "":
                return "d2d4";
            case "1. d4 ":
                return "g8f6";
            case "1. d4 Nf6 ":
            case "1. d4 d5 ":
                return "c2c4";
            case "1. e4 ":
                return "c7c6";
            case "1. d4 d5 2. c4 dxc4 ":
                return "e2e4";
            case "1. e4 c6 2. d4 d5 3. e5 ":
                return "c6c5";
            case "1. d4 d5 2. c4 e6 ":
                return "b1c3";
        }
        Position byFen = Utils.getFromDB(moveList, false, false, false);

        return byFen.getChessDBNode() != null &&
                byFen.getChessDBNode().moves != null &&
                !byFen.getChessDBNode().moves.isEmpty() &&
                Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).score.canConvertToInt() ?
                Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).uci
                : null;
    }
}
