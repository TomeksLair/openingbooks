package v2.enemymovedispatchers;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import v2.Database;
import v2.LichessNode;
import v2.PlayerLichessService;
import v2.Position;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class LichessPlayerGenerator implements IEnemyMoveGenerator {

    public static LichessPlayerGenerator INSTANCE = new LichessPlayerGenerator();


    private LichessPlayerGenerator() {
    }

    @Override
    public List<Move> get(Board board, String enforcedMoveInUci, Long frequency) throws IOException {

        Position position = Database.INSTANCE.getByFen(
                board.getFen()
        );

        if (position.getPlayer() == null) {
            LichessNode fromLichessByFen = PlayerLichessService.INSTANCE.workarroundGetFromLichessByFen(board.getFen());
            position.setPlayer(fromLichessByFen);
            Database.INSTANCE.saveByFen(board.getFen(), position);
        }

        List<Move> retVal = board.legalMoves();
        List<LichessNode.LichessSubnode> moves = position.getPlayer().moves;

        return retVal.stream().filter(it ->
                (it.toString().equals(enforcedMoveInUci) && board.getMoveCounter() < 7) ||
                        moves.stream().map(lichessMove -> lichessMove.uci).collect(Collectors.toSet()).contains(it.toString())
        ).toList();

    }

}
