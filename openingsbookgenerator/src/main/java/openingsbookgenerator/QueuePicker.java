package openingsbookgenerator;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.ManualCpUpdater;
import database.Position;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.DriverManager;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static database.Utils.getDbKeyBySan;
import static database.Utils.getFromDB;
import static openingsbookgenerator.StockfishEngine.suitsAnalysis;

public class QueuePicker {

    private static final Logger logger = LoggerFactory.getLogger(QueuePicker.class);

    private static final Random RANDOM = new Random();

    private final static String filename = switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934" ->
                "C:\\Users\\User\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        case "DESKTOP-34MSTI6" ->
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        default -> throw new IllegalStateException("Unexpected value: " + System.getenv("COMPUTERNAME"));
    };

    static void main(String[] args) throws Exception {

        StockfishEngine.getChessifyStockfishEngine().warmup();

        scheduler.scheduleWithFixedDelay(
                QueuePicker::submitTheMostPopular,
                10,
                10,
                TimeUnit.MILLISECONDS
        );
    }


    private final static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private static void delete(String fen) {
        var sql = "DELETE FROM fen_games WHERE simpleFen = '" + fen + "';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var pstmt = conn.createStatement()) {

            pstmt.execute(sql);

            logger.debug(sql);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        sql = "DELETE FROM fens WHERE simpleFen = '" + fen + "';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var pstmt = conn.createStatement()) {

            pstmt.execute(sql);

            logger.debug(sql);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private static void submitTheMostPopular() {

        while (true) {
            String moveList = null;
            long count;

            var sql = "SELECT moveList, count FROM fens ORDER BY count DESC, moveListSize  ASC LIMIT 1;";
            try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
                 var stmt = conn.createStatement();
                 var rs = stmt.executeQuery(sql)) {

                if (rs.next()) {
                    moveList = rs.getString(1);
                    count = rs.getLong(2);
                    logger.info("[{}] [{}]", moveList, count);
                } else {
                    Utils.sleep(10_000, 10_001);
                    return;
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);

            }

            MoveList moveListObj = new MoveList();
            moveListObj.loadFromSan(moveList);
            Board board = new Board();
            moveListObj.forEach(it -> board.doMove(it, true));
            Position fromDB = Utils.getFromDB(moveListObj, false, false, false);
            if (!suitsAnalysis(fromDB.getChessDBNode(), Utils.getDbKeyBySan(moveListObj))) {
                delete(board.getFen(false, true));
                continue;
            }
            while (!moveListObj.isEmpty()) {

                logger.info("Anazyzing in backgrond: {}", moveListObj.toSanWithMoveNumbers());

                getFromDB(moveListObj, true, true, true);
                StockfishEngine.getChessifyStockfishEngine().getBestMove(getDbKeyBySan(moveListObj));
                moveListObj.removeLast();
                ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveListObj));
            }
        }
    }

}
