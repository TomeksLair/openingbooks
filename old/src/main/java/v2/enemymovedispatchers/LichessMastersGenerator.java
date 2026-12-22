package v2.enemymovedispatchers;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.*;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class LichessMastersGenerator implements IEnemyMoveGenerator {

    private static final Logger logger = LoggerFactory.getLogger(LichessMastersGenerator.class);

    public static LichessMastersGenerator INSTANCE = new LichessMastersGenerator();

    private LichessMastersGenerator() {
    }

    @Override
    public List<Move> get(Board board, String enforcedMoveInUci, Long frequency) throws IOException {

        Position position = Database.INSTANCE.getByFen(
                board.getFen());

        if (position.getMasters() == null) {
            LichessNode fromLichessByFen = MastersLichessService.INSTANCE.workarroundGetFromLichessByFen(board.getFen());
            position.setMasters(fromLichessByFen);
            Database.INSTANCE.saveByFen(board.getFen(), position);
        }

        List<Move> retVal = board.legalMoves();
        List<LichessNode.LichessSubnode> moves = position.getMasters().moves.stream().filter(
                it -> it.white + it.draws + it.black >= frequency).toList();

        position.getMasters().moves.stream().filter(
                it -> it.white + it.draws + it.black < frequency).forEach(
                it -> {
                    Utils.LEFT_POSITION_COUNT.putIfAbsent(it.white + it.draws + it.black, 0L);
                    Utils.LEFT_POSITION_COUNT.put(
                            it.white + it.draws + it.black,
                            Utils.LEFT_POSITION_COUNT.get(it.white + it.draws + it.black) + 1);
                }

        );
        logger.info(Utils.LEFT_POSITION_COUNT.toString());

        if (!moves.isEmpty()) {
            return retVal.stream().filter(it ->
                    /* it.toString().equals(enforcedMoveInUci) ||*/
                    moves.stream().map(lichessMove -> lichessMove.uci).collect(Collectors.toSet()).contains(it.toString())
            ).toList();
        }
        return Collections.emptyList();

    }

}
