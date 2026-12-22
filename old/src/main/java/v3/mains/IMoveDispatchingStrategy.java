package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;

import java.util.List;

public interface IMoveDispatchingStrategy {
    List<MoveNode> injectedStrategy(List<MoveNode> input, MoveList moveList);
}
