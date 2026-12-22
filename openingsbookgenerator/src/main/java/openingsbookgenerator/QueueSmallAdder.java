package openingsbookgenerator;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.sql.DriverManager;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class QueueSmallAdder {

    private static final Logger logger = LoggerFactory.getLogger(QueueSmallAdder.class);

    private static final Random RANDOM = new Random();

    private final static String filename = switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934" -> "d:\\pgns\\DESKTOP-34MSTI6.sqlite";
        case "DESKTOP-34MSTI6" ->
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\toAnalysis.sqlite";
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

        List<String> files = List.of(
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\GroobyTommy-black.pgn",
                "C:\\Users\\Pro\\IdeaProjects\\openingbooks\\openingsbookgenerator\\src\\main\\resources\\GroobyTommy-white.pgn"
        );
        for (String file : files) {
            onePgn2(file);
        }

        scheduler.shutdown();

    }


    private final static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private static int progress = 0;

    private static void onePgn2(String pgnPath) {

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(pgnPath)))) {
            for (String pgn : br.readAllLines()) {
                try {
                    Board board = new Board();
                    MoveList moveList = new MoveList();
                    moveList.loadFromSan(pgn);

                    moveList.forEach(move -> {
                                if (!board.doMove(move, true)) {
                                    throw new IllegalStateException();
                                }
                                ;
                            }
                    );
                    addGame(moveList.toSanWithMoveNumbers());
                } catch (Exception _) {
                }
            }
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

    private static void addGame(String sampleFullGame) {
        var sql = "INSERT INTO games(sampleFullGame,lastProcessed) VALUES(':sampleFullGame',0) ON CONFLICT DO NOTHING;";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var pstmt = conn.createStatement()) {

            String replaced = sql
                    .replaceAll(":sampleFullGame", sampleFullGame);
            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }

    }

}
