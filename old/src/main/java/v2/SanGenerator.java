package v2;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

public class SanGenerator {

    static void main(String[] args) {

        Board board = new Board();
        MoveList moveList = new MoveList();
        for (Move move : board.legalMoves()) {

            board.doMove(move, true);
            moveList.add(move);

            System.out.println(moveList.toSanWithMoveNumbers());

            moveList.removeLast();
            board.undoMove();
        }
    }
}
