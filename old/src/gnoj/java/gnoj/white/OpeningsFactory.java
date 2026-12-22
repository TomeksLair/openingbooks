package chess.gnoj.white;

import chess.ChessMain;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

import java.io.IOException;
import java.util.List;

public class OpeningsFactory {

    public static class White {

        public static void startingPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            MoveList moveList = new MoveList();
//            chessMain.check(moveList, Runner.DIRECTORY, submovesThreshold, " (" + submovesThreshold + ")");
        }

        public static void frenchDefence(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            MoveList moveList = new MoveList();
            moveList.add(new Move(Square.D2, Square.D4));
            moveList.add(new Move(Square.E7, Square.E6));

            Board board = new Board();
            for (Move move : moveList) {
                board.doMove(move, true);
            }
//            chessMain.check(moveList, Runner.DIRECTORY, submovesThreshold, " (" + submovesThreshold + ")");
        }

    }

}
