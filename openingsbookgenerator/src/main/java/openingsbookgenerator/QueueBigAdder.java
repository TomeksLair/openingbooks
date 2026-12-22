package openingsbookgenerator;

import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import com.github.bhlangonijr.chesslib.pgn.PgnIterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.sql.DriverManager;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class QueueBigAdder {

    private static final Logger logger = LoggerFactory.getLogger(QueueBigAdder.class);

    private static final Random RANDOM = new Random();

    private final static String filename = switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934" -> "d:\\pgns\\DESKTOP-34MSTI6.sqlite";
        default -> throw new IllegalStateException("Unexpected value: " + System.getenv("COMPUTERNAME"));
    };


    public static String getFilename() {
        return filename;
    }

    static void main(String[] args) throws Exception {

        ddl();

        scheduler.scheduleWithFixedDelay(
                () -> logger.info("Progress: {}", progress),
                10,
                10,
                TimeUnit.SECONDS
        );

        File directory = new File("d:\\pgns\\lichess_db_standard_rated_2026-11");
        if (directory.isDirectory()) {

            for (String file : Arrays.stream(directory.list()).filter(it -> !it.endsWith(".delete")).toList()) {
                try {
                    String splittedPath = directory.getAbsolutePath() + "\\" + file;
                    File toDelete = new File(splittedPath + ".delete");
                    if (toDelete.exists()) {
                        new File(splittedPath).delete();
                        new File(splittedPath + ".delete").delete();
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }

            List<String> files = new ArrayList<>(
                    Arrays.asList(directory.list()).stream().filter(it -> !it.endsWith(".delete")).toList());

            Collections.shuffle(files);
            for (String file : files) {
                try {
                    String splittedPath = directory.getAbsolutePath() + "\\" + file;
                    File toDelete = new File(splittedPath + ".delete");
                    if (!toDelete.exists()) {
                        onePgn2(splittedPath);
                        toDelete.createNewFile();
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }

        scheduler.shutdown();

    }


    private final static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private static int progress = 0;

    private static void onePgn2(String pgnPath) {

        try (PgnIterator pgnIterator = new PgnIterator(pgnPath)) {

            Iterator<Game> iterator = pgnIterator.iterator();
            List<String> cachedGames = new ArrayList<>();
            while (iterator.hasNext()) {

                Game next = iterator.next();

                next.loadMoveText();


                List<Move> halfMoves = next.getHalfMoves();


                MoveList moveList = new MoveList();
                moveList.addAll(halfMoves);

                String sanWithMoveNumbers = moveList.toSanWithMoveNumbers();

                cachedGames.add(sanWithMoveNumbers);
            }
            addGame(cachedGames);
            progress++;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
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

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var stmt = conn.createStatement()) {
            stmt.execute(ddl);
            logger.debug(ddl);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

        ddl = """
                CREATE TABLE IF NOT EXISTS games (
                sampleFullGame VARCHAR NOT NULL,
                lastProcessed LONG,
                 PRIMARY KEY (sampleFullGame));
                """;

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var stmt = conn.createStatement()) {
            stmt.execute(ddl);
            logger.debug(ddl);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        ddl = """
                CREATE INDEX  IF NOT EXISTS index_games_lastProcessed ON games (lastProcessed);
                """;

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var stmt = conn.createStatement()) {
            stmt.execute(ddl);
            logger.debug(ddl);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

    private static void addGame(List<String> sampleFullGames) {

        Properties properties = new Properties();
        properties.put("transaction_mode", "IMMEDIATE");

        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename, properties);
        ) {
            conn.setAutoCommit(false);
            var pstmt = conn.createStatement();
            for (String sampleFullGame : sampleFullGames) {
                var sql = "INSERT INTO games(sampleFullGame,lastProcessed) VALUES(':sampleFullGame',:lastProcessed) ON CONFLICT DO NOTHING;";
                String replaced = sql
                        .replaceAll(":sampleFullGame", sampleFullGame)
                        .replaceAll(":lastProcessed", String.valueOf(System.currentTimeMillis()));
                logger.debug(replaced);
                pstmt.addBatch(replaced);
            }
            pstmt.executeBatch();
            conn.commit();
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

}
