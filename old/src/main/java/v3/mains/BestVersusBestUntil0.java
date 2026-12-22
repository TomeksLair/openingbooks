package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Database;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

import static database.Utils.getFromDB;

public class BestVersusBestUntil0 {
    private static final Logger logger = LoggerFactory.getLogger(BestVersusBestUntil0.class);

    public static void main(String... args) throws Exception {

        MoveList moveList = new MoveList();
        moveList.loadFromSan("");

        String dbKey = Utils.getDbKeyBySan(moveList);
        getFromDB(dbKey, true, false, false);
        int abs = Math.abs(
                Collections.max(Database.INSTANCE.getByFen(dbKey).getChessDBNode().
                        moves.stream().filter(it -> it.score.canConvertToInt()).map(it -> it.score.asInt()).toList()));

        while (abs > 0) {
            Engine engine = new Engine(AbsBestSingleton.forAbsLimit(abs, System.currentTimeMillis() + 5 * 60 * 1000));
            try {
                engine.run(dbKey, Integer.MAX_VALUE, moveList);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            abs = Math.abs(
                    Collections.max(Database.INSTANCE.getByFen(dbKey).getChessDBNode().
                            moves.stream().filter(it -> it.score.canConvertToInt()).map(it -> it.score.asInt()).toList()));

        }


    }


}
