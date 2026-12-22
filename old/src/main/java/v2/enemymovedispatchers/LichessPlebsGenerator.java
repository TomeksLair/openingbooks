package v2.enemymovedispatchers;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import v2.Database;
import v2.LichessNode;
import v2.PlebsLichessService;
import v2.Position;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class LichessPlebsGenerator implements IEnemyMoveGenerator {

    public static LichessPlebsGenerator INSTANCE = new LichessPlebsGenerator();

    private LichessPlebsGenerator() {
    }

    @Override
    public List<Move> get(Board board, String enforcedMoveInUci, Long frequency) throws IOException {

        Position position = Database.INSTANCE.getByFen(
                board.getFen());

        if (position.getPlebs() == null) {
            LichessNode fromLichessByFen = PlebsLichessService.INSTANCE.workarroundGetFromLichessByFen(board.getFen());
            position.setPlebs(fromLichessByFen);
            Database.INSTANCE.saveByFen(board.getFen(), position);
        }

        List<Move> retVal = board.legalMoves();
        List<LichessNode.LichessSubnode> moves = position.getPlebs().moves.stream().filter(
                it -> it.white + it.draws + it.black >= frequency).toList();

        if (moves.size() >= 12) {
            return retVal;
        }

        if (!moves.isEmpty()) {
            return retVal.stream().filter(it ->
                    it.toString().equals(enforcedMoveInUci) ||
                            moves.stream().map(lichessMove -> lichessMove.uci).collect(Collectors.toSet()).contains(it.toString())
            ).toList();
        }
        return Collections.emptyList();

    }

}
