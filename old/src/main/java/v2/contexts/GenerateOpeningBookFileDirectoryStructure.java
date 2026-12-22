package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v2.*;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import static v2.Utils.pathify;

public class GenerateOpeningBookFileDirectoryStructure extends SideAwareAbstractContext {

    public static final GenerateOpeningBookFileDirectoryStructure INSTANCE = new GenerateOpeningBookFileDirectoryStructure();

    private static final Logger logger = LoggerFactory.getLogger(GenerateOpeningBookFileDirectoryStructure.class);

    public static Map<String, String> missing = new TreeMap<>();
    public static Map<String, String> missingDirectories = new TreeMap<>();

    @Override
    public void constructors() {

    }

    @Override
    public void loads() {
    }

    @Override
    public void saves() {

    }

    @Override
    protected void calculateBestMove(Openings opening, Board board, MoveList moveList,
                                     boolean calculateCpEvenItsNotNeeded,
                                     RunConfig runConfig,
                                     Long frequency) throws IOException {
        String fen = board.getFen();

        if (board.isRepetition() || board.isInsufficientMaterial()) {
            return;
        }

        Position byFen = Database.INSTANCE.getByFen(fen);

        if (byFen.getStockfishNode() == null) {
            return;
        }

        Optional<Move> moves = board.legalMoves().stream().filter(
                it -> it.toString().equals(byFen.getStockfishNode().getBestMove())
        ).findFirst();

        for (Move myOpponentsMove : moves.stream().toList()) {
            try {
                board.doMove(myOpponentsMove, true);
                moveList.add(myOpponentsMove);

                File directory = new File(
                        getOpeningAndMoveListPath(opening, moveList));
                FileUtils.deleteDirectory(directory);
                directory.mkdirs();
                File file = new File(directory.getAbsolutePath() + "/sf");
                file.createNewFile();
                File oldfile = new File(directory.getParentFile().getParentFile().getAbsolutePath() + "/sf");
                if (oldfile.exists()) {
                    oldfile.delete();
                }

                logger.info(pathify(moveList.toSanWithMoveNumbers()));
                dispatchEnemyMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);
            } finally {
                moveList.removeLast();
                board.undoMove();
            }
        }
    }

    private static String getOpeningAndMoveListPath(Openings opening, MoveList moveList) {
        return "/opt/IdeaProjects/OpeningBooks/" + opening.getRepoPath() +
                "/" + pathify(moveList.toSanWithMoveNumbers());
    }

    private boolean checkForAnotherOpening(Board board, MoveList moveList, Openings opening) throws IOException {
        if (board.isRepetition() || board.isInsufficientMaterial()) {
            File directory = new File(getOpeningAndMoveListPath(opening, moveList));
            FileUtils.deleteDirectory(directory);
            directory.mkdirs();
            return true;
        }
        if (moveList.size() > opening.getMoveList().size() && Openings.OPENINGS_MAP.get(
                board.getSideToMove().flip()).containsKey(
                board.getFen(false, true))) {
            File directory = new File(getOpeningAndMoveListPath(opening, moveList));
            FileUtils.deleteDirectory(directory);
            directory.mkdirs();

            FileUtils.writeStringToFile(
                    new File(directory.getAbsolutePath() + "/readme.MD"),
                    Openings.OPENINGS_MAP.get(
                            board.getSideToMove().flip()).get(
                            board.getFen(false, true)),
                    Charset.forName("UTF-8"));
            return true;
        }
        if (moveList.size() > opening.getMoveList().size() && Openings.OPENINGS_FENS.contains(board.getFen(false, true))) {
            if (!missing.containsKey(board.getFen(false, true))) {
                System.err.println("Should have separate repo: " + board.getFen(false, true));
                System.err.println("Should have separate repo: " + moveList.toSanWithMoveNumbers());
                LichessNode tmp = MastersLichessService.INSTANCE.workarroundGetFromLichessByFen(board.getFen());
                if (tmp.opening != null) {
                    String openingName = tmp.opening.name;
                    String enumName = openingName.toUpperCase().replace(".", "").replace("-", "").replace("'", "").replace(":", "").replace(",", "").replace(" ", "_");
                    String san = moveList.toSanWithMoveNumbers();
                    String upperBounds = "Map.of(\"PLEBS\", PLEBS_UPPER_BOUND, \"MASTERS\", MASTERS_UPPER_BOUND)";
                    String lowerBounds = " Map.of(\"PLEBS\", PLEBS_LOWER_BOUND, \"MASTERS\", MASTERS_LOWER_BOUND)";
                    Side sideToMove = board.getSideToMove();
                    Side flip = sideToMove.flip();
                    missing.putIfAbsent(board.getFen(false, true),
                            flip + "_" + enumName + "(\"" + openingName + "\",\"" + san + "\"," + upperBounds +
                                    "," + lowerBounds + "),");
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void dispatchEnemyMove(Openings opening, Board board, MoveList moveList,
                                  boolean calculateCpEvenItsNotNeeded,
                                  RunConfig runConfig,
                                  Long frequency) throws IOException {

        if (checkForAnotherOpening(board, moveList, opening)) {
            return;
        }

        List<Move> moves = board.legalMoves();

        for (Move myOpponentsMove : moves) {
            try {
                board.doMove(myOpponentsMove, true);
                moveList.add(myOpponentsMove);
                calculateBestMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);
            } finally {
                moveList.removeLast();
                board.undoMove();
            }
        }
    }

    @Override
    public void run(Openings opening, Side bookForWhom, boolean calculateCpEvenItsNotNeeded,
                    RunConfig runConfig,
                    Long frequency) throws IOException {
        File testFile = new File(getOpeningAndMoveListPath(opening, new MoveList()) + ".git");
        if (!testFile.exists()) {
            Board board = new Board();
            opening.getMoveList().forEach(
                    move -> board.doMove(move, true)
            );
            if (!missingDirectories.containsKey(board.getFen(false, true))) {
                System.err.println("Missing directory: " + testFile.getAbsolutePath());
                missingDirectories.putIfAbsent(board.getFen(false, true), opening.getMoveList().toSanWithMoveNumbers() + " - Missing directory: " + testFile.getAbsolutePath());
            }
            return;
        }
        try {
            TimeZone tz = TimeZone.getTimeZone("UTC");
            // DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm'Z'"); // Quoted "Z" to indicate UTC, no timezone offset
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
            df.setTimeZone(tz);
            String nowAsISO = df.format(new Date());
            File touch = new File(getOpeningAndMoveListPath(opening, new MoveList()) + "touch");
            FileUtils.writeStringToFile(touch, nowAsISO, Charset.forName("UTF-8"));
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }
        super.run(opening, bookForWhom, calculateCpEvenItsNotNeeded, runConfig, frequency);
    }

    static void main() throws IOException {
        INSTANCE.constructors();
        INSTANCE.loads();
        INSTANCE.run(Openings.WHITE_STARTING_POSITION, Side.WHITE, true, null, null);
        INSTANCE.run(Openings.BLACK_CAROKANN_DEFENSE, Side.BLACK, true, null, null);
        INSTANCE.saves();

        missing.values().forEach(
                System.err::println
        );
        missingDirectories.values().forEach(
                System.err::println
        );
    }

}
