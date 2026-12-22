package v3.mains;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.game.Game;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import com.github.bhlangonijr.chesslib.pgn.PgnIterator;
import database.ManualCpUpdater;
import database.Position;
import database.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v3.battles.StockfishEngine;

import java.sql.DriverManager;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static database.Utils.getDbKeyBySan;
import static database.Utils.getFromDB;
import static v3.localui.ChessComHandler.MOVE_NODE_COMPARATOR;

public class ManualGameImporter {

    private static final Logger logger = LoggerFactory.getLogger(ManualGameImporter.class);

    private static final Random RANDOM = new Random();

    private final static String filename = "C:\\Users\\Pro\\IdeaProjects\\pgns\\database.sqlite";


    static void main(String[] args) throws Exception {

        ddl();


        onePgn("C:\\Users\\Pro\\Downloads\\GroobyTommy-white.pgn", Integer.MAX_VALUE);
        onePgn("C:\\Users\\Pro\\Downloads\\GroobyTommy-black.pgn", Integer.MAX_VALUE);
        onePgn("C:\\Users\\Pro\\IdeaProjects\\pgns\\lichess_db_standard_rated_2026-11.pgn", Integer.MAX_VALUE);


    }


    private final static ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private static int progress = 0;

    static {
        scheduler.scheduleWithFixedDelay(
                ManualGameImporter::submitTheMostPopular,
                10,
                10,
                TimeUnit.SECONDS
        );
        scheduler.scheduleWithFixedDelay(
                () -> logger.info("Progress: {}", progress),
                10,
                10,
                TimeUnit.SECONDS
        );
    }

    private static void onePgn(String pgnPath, int maxDepth) {

        long processedRecords = System.currentTimeMillis();

        try (PgnIterator pgnIterator = new PgnIterator(pgnPath)) {

            Iterator<Game> iterator = pgnIterator.iterator();
            while (iterator.hasNext()) {

                Game next = iterator.next();
                next.loadMoveText();

                progress++;
                if (progress < 2670625) {
                    continue;
                }

                List<Move> halfMoves = next.getHalfMoves().subList(0, Math.min(maxDepth, next.getHalfMoves().size()));

                MoveList moveList = new MoveList();
                moveList.addAll(halfMoves);

                while (!moveList.isEmpty()) {

                    Board board = new Board();
                    moveList.forEach(it -> board.doMove(it, true));

                    if (!board.isMated()
                            && !board.isDraw() && (
                            willHappenWhenPlayingWhite(moveList) || willHappenWhenPlayingBlack(moveList))) {

                        Position fromDB = Utils.getFromDB(moveList, false, false, false);
                        if (fromDB.getChessDBNode() == null) {
                            saveGame(board.getFen(false, true),
                                    next.getHalfMoves().toSanWithMoveNumbers(), moveList);
                        } else {
                            delete(board.getFen(false, true));
                        }
                    }

                    moveList.removeLast();
                }

                if (System.currentTimeMillis() - processedRecords > 10_000) {
                    processedRecords = System.currentTimeMillis();

                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean willHappenWhenPlayingWhite(MoveList moveList) {
        if (moveList.isEmpty()) {
            return false;
        }
        if (moveList.size() % 2 == 1) {
            return false;
        }
        for (int i = 0; i < moveList.size(); i += 2) {
            List<Move> moves = moveList.subList(0, i);
            MoveList moveListCopy = new MoveList();
            moveListCopy.addAll(moves);
            String best = getBestMove(moveListCopy);
            if (!moveList.get(i).toString().equals(best)) {
                logger.debug("FALSE Path: [{}] Subpath: [{}] My choice: [{}]. Their choice: [{}]",
                        moveList.toSanWithMoveNumbers(),
                        moveListCopy.toSanWithMoveNumbers(),
                        best,
                        moveList.get(i).toString());
                return false;
            }

        }
        return true;
    }

    private static String getBestMove(MoveList moveList) {
        switch (moveList.toSanWithMoveNumbers()) {
            case "":
                return "d2d4";
            case "1. d4 d5 ":
                return "g8f6";
            case "1. d4 ":
            case "1. d4 Nf6 ":
                return "c2c4";
            case "1. e4 ":
                return "c7c6";
            case "1. d4 d5 2. c4 dxc4 ":
                return "e2e4";
            case "1. e4 c6 2. d4 d5 3. e5 ":
                return "c6c5";
            case "1. d4 d5 2. c4 e6 ":
                return "b1c3";
        }
        Position byFen = Utils.getFromDB(moveList, false, false, false);
        if (byFen.getChessDBNode() == null) {
            return null;
        }
        return byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).score.canConvertToInt() ?
                Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).uci
                : null;
    }

    private static boolean willHappenWhenPlayingBlack(MoveList moveList) {

        if (moveList.size() % 2 == 0) {
            return false;
        }
        for (int i = 1; i < moveList.size(); i += 2) {
            List<Move> moves = moveList.subList(0, i);
            MoveList moveListCopy = new MoveList();
            moveListCopy.addAll(moves);
            String best = getBestMove(moveListCopy);
            if (!moveList.get(i).toString().equals(best)) {
                logger.debug("FALSE Path: [{}] Subpath: [{}] My choice: [{}]. Their choice: [{}]",
                        moveList.toSanWithMoveNumbers(),
                        moveListCopy.toSanWithMoveNumbers(),
                        best,
                        moveList.get(i).toString());
                return false;
            }

        }
        return true;
    }


    private static void ddl() {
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

    }

    private static void saveGame(String fen, String sampleFullGame, MoveList movelist) {
        var sql = "INSERT INTO fen_games(simpleFen,sampleFullGame) VALUES(':simpleFen',':sampleFullGame') ON CONFLICT DO NOTHING;";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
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
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var pstmt = conn.createStatement()) {

            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
    }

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
            Long count = null;

            var sql = "SELECT moveList, count FROM fens ORDER BY moveListSize  ASC,count DESC LIMIT 1;";
            try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
                 var stmt = conn.createStatement();
                 var rs = stmt.executeQuery(sql)) {

                if (rs.next()) {
                    moveList = rs.getString(1);
                    count = rs.getLong(2);
                    logger.info("[{}] [{}]", moveList, count);
//                    while (rs.next()) {
//                        logger.info("[{}] [{}]", rs.getString(1), rs.getLong(2));
//                    }
                } else {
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
            Utils.getDbKeyBySan(moveListObj);
            if (fromDB.getChessDBNode() != null) {
                delete(board.getFen(false, true));
                continue;
            }
            while (!moveListObj.isEmpty()) {

                logger.info("Anazyzing in backgrond: " + moveListObj.toSanWithMoveNumbers());

                getFromDB(moveListObj, true, true, true);
                StockfishEngine.getChessifyStockfishEngine().getBestMove(getDbKeyBySan(moveListObj));
                moveListObj.removeLast();
                ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveListObj));
            }
        }
    }

}
