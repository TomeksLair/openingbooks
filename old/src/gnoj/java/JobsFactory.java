package chess;

import v2.PlebsLichessService;
import v2.LichessService;
import v2.MastersLichessService;
import v2.PlayerLichessService;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

public class JobsFactory {


    private static final Logger logger = LoggerFactory.getLogger(JobsFactory.class);

    private final LichessService playerLichessService = PlayerLichessService.INSTANCE;

    private final LichessService mastersLichessService = MastersLichessService.INSTANCE;

    private final LichessService lichessLichessService = PlebsLichessService.INSTANCE;

    private final ChessMain playerChessMain = new ChessMain(playerLichessService);

    private final ChessMain mastersChessMain = new ChessMain(mastersLichessService);

    private final ChessMain lichessChessMain = new ChessMain(lichessLichessService);

    private final Map<String, ChessMain> implementation = Map.of(
            "PLEBS", lichessChessMain,
            "MASTERS", mastersChessMain
    );

    public static JobsFactory INSTANCE = new JobsFactory();

    public final Runnable getAny(
            String database,
            MoveList moveList,
            String directory,
            int upperBound,
            int lowerBound,
            Side sideForWhichYouAreGenerating,
            String progress) {
        return () -> {

            Thread.currentThread().setName(directory.split("/")[directory.split("/").length - 1] + "-" + database);
            int i = upperBound;


            Board board = new Board();
            for (Move move : moveList) {
                if (!board.doMove(move, true)) {
                    logger.error("Invalid move sequence: {}", moveList);
                    System.exit(-1);
                }
            }
            {
                File test = new File(directory + ".git");

                if (!test.exists()) {
                    if (!ChessMain.missingDirectories.containsKey(board.getFen(false, true))) {
                        System.err.println("Missing directory: " + test.getAbsolutePath());
                        ChessMain.missingDirectories.putIfAbsent(board.getFen(false, true), moveList.toSanWithMoveNumbers() + " - Missing directory: " + test.getAbsolutePath());
                    }
                    return;
                } else {
                    try {
                        TimeZone tz = TimeZone.getTimeZone("UTC");
//                        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'"); // Quoted "Z" to indicate UTC, no timezone offset
                        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
                        df.setTimeZone(tz);
                        String nowAsISO = df.format(new Date());
                        File touch = new File(directory + "touch");
                        FileUtils.writeStringToFile(touch, nowAsISO, Charset.forName("UTF-8"));
                    } catch (Exception e) {
                        e.printStackTrace(System.err);
                    }
                }
            }

            while (i > lowerBound) {
                try {
                    if (board.getSideToMove().equals(sideForWhichYouAreGenerating)) {
                        implementation.get(database).check(moveList, directory, i, " (" + i + ")" + progress, false);
                    } else {
                        List<Move> nextLegalMoves = board.legalMoves();
//                        if(!nextLegalMoves.isEmpty()) {
//                            nextLegalMoves = nextLegalMoves.subList(0, 1);
//                        }
                        for (Move nextMove : nextLegalMoves) {
                            MoveList responseWithPath = new MoveList(moveList);
                            responseWithPath.add(nextMove);
                            implementation.get(database).check(responseWithPath, directory, i, " (" + i + ")" + progress +
                                    " (" + (nextLegalMoves.indexOf(nextMove) + 1) + "/" + nextLegalMoves.size() + ")", true);
                        }
                    }
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                } finally {
                    i = (int) Math.min(i * 0.98, i - 1.0d);
                }
            }
        };
    }

}
