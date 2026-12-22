package v2.enemymovedispatchers;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

import java.io.IOException;
import java.util.List;

public interface IEnemyMoveGenerator {


    List<Move> get(Board board, String enforcedMoveInUci, Long frequency) throws IOException;
}
