package v3.battles;

import com.github.bhlangonijr.chesslib.move.MoveList;

public interface IUCIEngine {

    EngineNode getBestMove(MoveList moveList, int tolerance, boolean random) throws Exception;

}
