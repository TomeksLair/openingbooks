package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Database;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

import static database.Utils.getFromDB;

public class ZeroDiscover {
    private static final Logger logger = LoggerFactory.getLogger(ZeroDiscover.class);

    static void main(String[] args) throws Exception {
        MoveList moveList = new MoveList();
        String dbKey = Utils.getDbKeyBySan(moveList);
        getFromDB(dbKey, true, false, false);
        int depth = 1;
        int abs = Math.abs(
                Collections.max(Database.INSTANCE.getByFen(dbKey).getChessDBNode().
                        moves.stream().filter(it -> it.score.canConvertToInt()).map(it -> it.score.asInt()).toList()));


        while (abs == 0) {
            Engine engine = new Engine(ZeroLimitStrategy.forAbsLimit(Integer.MAX_VALUE, System.currentTimeMillis() + 5 * 60 * 1000));
            try {
                engine.run(dbKey, depth++, moveList);
            } catch (Exception e) {
                depth = 1;
                logger.error(e.getMessage(), e);
            }
            abs = Math.abs(
                    Collections.max(Database.INSTANCE.getByFen(dbKey).getChessDBNode().
                            moves.stream().filter(it -> it.score.canConvertToInt()).map(it -> it.score.asInt()).toList()));
        }


    }


}
