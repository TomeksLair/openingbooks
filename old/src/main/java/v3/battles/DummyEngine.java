package v3.battles;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

import java.util.Optional;

public class DummyEngine implements IUCIEngine {

    @Override
    public EngineNode getBestMove(MoveList moveList, int tolerance, boolean random) {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        EngineNode engineNode = new EngineNode();
        String candidate = board.legalMoves().getFirst().toString();

        switch (board.getKingSquare(Side.WHITE)) {
            case E1:
                switch (board.getKingSquare(Side.BLACK)) {
                    case E8:
                        switch (board.getPiece(Square.D2)) {
                            case WHITE_PAWN:
                                Optional<Move> first = board.legalMoves().stream().filter(it -> it.getFrom() == Square.D2 && it.getTo() == Square.D4).findFirst();
                                if (first.isPresent()) {
                                    candidate = first.get().toString();
                                }
                                break;
                        }
                }
        }

        engineNode.setBestMove(new EngineNode.BestMove(0, candidate));
        return engineNode;
    }

}
