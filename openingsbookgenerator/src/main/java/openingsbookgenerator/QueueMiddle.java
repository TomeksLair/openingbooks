package openingsbookgenerator;


import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Position;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.DriverManager;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static database.Utils.SCORE_THEN_UCI_MOVE_NODE_COMPARATOR;

public class QueueMiddle {

    private static final Logger logger = LoggerFactory.getLogger(QueueMiddle.class);

    private final static String inputFileName = switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934" -> "d:\\pgns\\DESKTOP-34MSTI6.sqlite";
        case "DESKTOP-VJ2NA43" -> "d:\\pgns\\DESKTOP-VJ2NA43.sqlite";
//        case "DESKTOP-VJ2NA43" -> "C:\\Users\\User\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        case "DESKTOP-34MSTI6" ->
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        default -> throw new IllegalStateException("Unexpected value: " + System.getenv("COMPUTERNAME"));
    };

    private final static String outputFileName = switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934", "DESKTOP-VJ2NA43" ->
                "C:\\Users\\User\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        case "DESKTOP-34MSTI6" ->
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
        default -> throw new IllegalStateException("Unexpected value: " + System.getenv("COMPUTERNAME"));
    };

    private static int progress = 0;
    private static long timestamp = 0;

    private static synchronized void incProgress() {
        progress++;
    }

    private static synchronized void setTimestamp(long newTimestamp) {
        timestamp = newTimestamp;
    }

    private static synchronized int getProgress() {
        return progress;
    }


    private static synchronized void clearProgress() {
        progress = 0;
    }


    public static void ddl() {
        var ddl = """
                CREATE TABLE IF NOT EXISTS fens (
                simpleFen VARCHAR NOT NULL,
                count INT NOT NULL,
                movelist VARCHAR NOT NULL,
                movelistSize INT NOT NULL,
                 PRIMARY KEY (simpleFen));
                CREATE INDEX  IF NOT EXISTS count_moveList ON fens (count, movelistSize);
                """;

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var stmt = conn.createStatement()) {
            stmt.execute(ddl);
            logger.debug(ddl);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ddl = "CREATE TABLE IF NOT EXISTS fen_games ("
                + "	simpleFen VARCHAR NOT NULL,"
                + "	sampleFullGame VARCHAR NOT NULL," +
                " PRIMARY KEY (simpleFen, sampleFullGame));";

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var stmt = conn.createStatement()) {
            stmt.execute(ddl);
            logger.debug(ddl);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }


    static void main(String[] args) throws Exception {

        ddl();

        scheduler.scheduleWithFixedDelay(
                QueueMiddle::job,
                0,
                1,
                TimeUnit.NANOSECONDS
        );

        scheduler.scheduleWithFixedDelay(
                () -> {
                    logger.info("Progress: {}", getProgress());
                    logger.info("Picking up entry created on: {}",
                            LocalDateTime.ofEpochSecond(timestamp / 1000,
                                    (int) (Math.abs(timestamp) % 1000) * 1_000_000, ZoneOffset.UTC));

                    clearProgress();
                },
                1,
                1,
                TimeUnit.SECONDS
        );
    }


    private final static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);


    private static void job() {
        String test = pickUpOneGameForAnalyzis();
        if (test == null) {
            return;
        }
        onePgn(test);
        putAtTheEndOfQueueGame(test);
        incProgress();
    }

    private static String pickUpOneGameForAnalyzis() {

        var sql = "SELECT sampleFullGame, lastProcessed FROM games ORDER BY lastProcessed ASC LIMIT 1;";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + inputFileName);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                setTimestamp(rs.getLong(2));
                return rs.getString(1);
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

        }
        return null;
    }

    private static void onePgn(String pgn) {

        MoveList moveList = new MoveList();
        moveList.loadFromSan(pgn);
        Board board = new Board();
        moveList.forEach(it -> board.doMove(it, true));

        MoveList moveListToAnalysis1 = willHappenWhenPlayingWhite(moveList);
        MoveList moveListToAnalysis2 = willHappenWhenPlayingBlack(moveList);

        List<MoveList> moveLists = new ArrayList<>();

        moveLists.add(moveListToAnalysis1);

        if (moveListToAnalysis2 != null) {
            moveLists.add(moveListToAnalysis2);
        }

        for (MoveList moveListToAnalysis : moveLists) {
            Board board2 = new Board();
            moveListToAnalysis.forEach(it -> board2.doMove(it, true));

            if (board2.isDraw() || board2.isMated()) {
                continue;
            }
            logger.debug("Extracted {} from {}", moveListToAnalysis.toSanWithMoveNumbers(), moveList.toSanWithMoveNumbers());
            Position fromDB = Utils.getFromDB(moveListToAnalysis, false, false, false);
            if (fromDB.getChessDBNode() == null) {
                saveGame(board2.getFen(false, true),
                        pgn, moveListToAnalysis);
            } else {
                if (StockfishEngine.suitsAnalysis(fromDB.getChessDBNode(), Utils.getDbKeyBySan(moveList))) {
                    saveGame(board2.getFen(false, true),
                            pgn, moveListToAnalysis);
                } else {
                    delete(board2.getFen(false, true));
                }
            }
        }
    }

    private static MoveList willHappenWhenPlayingWhite(MoveList moveList) {
        MoveList moveListCopy = new MoveList();

        for (int i = 0; i + 1 < moveList.size(); i += 2) {
            Collection<String> best = getBestMove(moveListCopy);
            if (!best.contains(moveList.get(i).toString())) {
                logger.debug("FALSE Path: [{}] Subpath: [{}] My choice: [{}]. Their choice: [{}]",
                        moveList.toSanWithMoveNumbers(),
                        moveListCopy.toSanWithMoveNumbers(),
                        best,
                        moveList.get(i).toString());
                return moveListCopy;
            }
            moveListCopy.add(moveList.get(i));
            moveListCopy.add(moveList.get(i + 1));

        }
        getBestMove(moveListCopy);
        return moveListCopy;
    }

    private static List<String> getBestMove(MoveList moveList) {
        switch (moveList.toSanWithMoveNumbers()) {
            case "":
                return Collections.singletonList("d2d4");
            case "1. d4 ":
                return Collections.singletonList("g8f6");
            case "1. d4 d5 ":
            case "1. d4 Nf6 ":
                return Collections.singletonList("c2c4");
            case "1. d4 Nf6 2. c4 e6 ":
                return List.of("g2g3", "g1f3", "b1c3");
            case "1. e4 ":
                return List.of("c7c6", "c7c5");
            case "1. d4 d5 2. c4 dxc4 ":
                return Collections.singletonList("e2e4");
            case "1. e4 c6 2. d4 d5 3. e5 ":
                return Collections.singletonList("c6c5");
            case "1. d4 d5 2. c4 e6 ":
                return Collections.singletonList("b1c3");
            case "1. d4 g6 2. e4 Bg7 ":
                return List.of("g1f3");
        }
        Position byFen = Utils.getFromDB(moveList, true, false, false);
        return byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).score.canConvertToInt() ?
                Collections.singletonList(Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).uci)
                : Collections.emptyList();
    }

    private static MoveList willHappenWhenPlayingBlack(MoveList moveList) {

        if (moveList.isEmpty()) {
            return null;
        }
        MoveList moveListCopy = new MoveList();
        moveListCopy.add(moveList.getFirst());

        for (int i = 1; i + 1 < moveList.size(); i += 2) {
            Collection<String> best = getBestMove(moveListCopy);
            if (!best.contains(moveList.get(i).toString())) {
                logger.debug("FALSE Path: [{}] Subpath: [{}] My choice: [{}]. Their choice: [{}]",
                        moveList.toSanWithMoveNumbers(),
                        moveListCopy.toSanWithMoveNumbers(),
                        best,
                        moveList.get(i).toString());
                return moveListCopy;
            }
            moveListCopy.add(moveList.get(i));
            moveListCopy.add(moveList.get(i + 1));
        }
        getBestMove(moveListCopy);
        return moveListCopy;
    }


    private static void saveGame(String fen, String sampleFullGame, MoveList movelist) {
        var sql = "INSERT INTO fen_games(simpleFen,sampleFullGame) VALUES(':simpleFen',':sampleFullGame') ON CONFLICT DO NOTHING;";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var pstmt = conn.createStatement()) {

            String replaced = sql.replaceAll(":simpleFen", fen).replaceAll(":sampleFullGame", sampleFullGame);
            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        sql = """
                INSERT INTO fens(simpleFen,count,moveList,moveListSize) VALUES(
                ':simpleFen',
                (select count(*) from fen_games where simpleFen = ':simpleFen') ,
                ':movelist',:moveListSize) ON CONFLICT DO UPDATE
                SET count = (select count(*) from fen_games where simpleFen = ':simpleFen');
                """;
        String replaced = sql
                .replaceAll(":simpleFen", fen)
                .replaceAll(":moveListSize", String.valueOf(movelist.size()))
                .replaceAll(":movelist", movelist.toSanWithMoveNumbers());
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var pstmt = conn.createStatement()) {

            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

    private static void putAtTheEndOfQueueGame(String sampleFullGame) {
        var sql = "UPDATE games SET lastProcessed = :lastProcessed WHERE sampleFullGame = ':sampleFullGame';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + inputFileName);
             var pstmt = conn.createStatement()) {

            String replaced = sql
                    .replaceAll(":sampleFullGame", sampleFullGame)
                    .replaceAll(":lastProcessed", String.valueOf(System.currentTimeMillis()));
            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

    private static void delete(String fen) {
        var sql = "DELETE FROM fen_games WHERE simpleFen = '" + fen + "';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var pstmt = conn.createStatement()) {

            pstmt.execute(sql);

            logger.debug(sql);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        sql = "DELETE FROM fens WHERE simpleFen = '" + fen + "';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + outputFileName);
             var pstmt = conn.createStatement()) {

            pstmt.execute(sql);

            logger.debug(sql);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

}
