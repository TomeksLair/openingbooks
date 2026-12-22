package v2.contexts;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import v2.Database;
import v2.Openings;
import v2.Position;

import java.io.*;
import java.util.List;
import java.util.Optional;

public class GenerateWhiteOpeningBookPGNFile extends SideAwareAbstractContext {

    public static final GenerateWhiteOpeningBookPGNFile INSTANCE = new GenerateWhiteOpeningBookPGNFile();

    public static final String BOOK_FOR_WHITE_OUTPUT = "/tmp/WHITE.pgn";

    private static String SUBGAME_PROTECTOR = "";

    private Writer writer;

    @Override
    public void constructors() {

    }

    @Override
    public void loads() {

        try {
            File file = new File(BOOK_FOR_WHITE_OUTPUT);
            file.delete();
            file.createNewFile();
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream(BOOK_FOR_WHITE_OUTPUT, true), "UTF-8"));
        } catch (Exception e) {
            e.printStackTrace(System.err);
        }
    }

    @Override
    public void saves() {
        try {
            writer.close();
        } catch (IOException e) {
            e.printStackTrace(System.err);
        }
    }

    @Override
    protected void calculateBestMove(Openings opening, Board board, MoveList moveList,
                                     boolean calculateCpEvenItsNotNeeded,
                                     RunConfig runConfig,
                                     Long frequency) throws IOException {
        String fen = board.getFen();

        if (board.isRepetition() || board.isInsufficientMaterial() || board.isStaleMate() || board.isMated()) {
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

                dispatchEnemyMove(opening, board, moveList, calculateCpEvenItsNotNeeded, runConfig, frequency);

                String sanWithMoveNumbers = moveList.toSanWithMoveNumbers();

                if (!SUBGAME_PROTECTOR.startsWith(sanWithMoveNumbers)) {
                    writer.write("[White \"stockfish\"]\n");
                    writer.write("[Black \"" + board.getFen(false, true) + "\"]\n");
                    if (board.isMated()) {
                        writer.write("[Result \"0-1\"]\n\n");
                    }
                    writer.write(sanWithMoveNumbers);
                    if (board.isMated()) {
                        writer.write(" 0-1\n");
                    } else {
                        writer.write(" *\n");
                    }
                    writer.write("\n");


                    SUBGAME_PROTECTOR = sanWithMoveNumbers;
                }

            } finally {
                moveList.removeLast();
                board.undoMove();
            }
        }
    }

    @Override
    public void dispatchEnemyMove(Openings opening, Board board, MoveList moveList,
                                  boolean calculateCpEvenItsNotNeeded,
                                  RunConfig runConfig,
                                  Long frequency) throws IOException {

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
        super.run(opening, bookForWhom, calculateCpEvenItsNotNeeded, runConfig, frequency);
    }

    static void main() throws IOException {
        INSTANCE.constructors();
        INSTANCE.loads();
        INSTANCE.run(Openings.WHITE_STARTING_POSITION, Side.WHITE, true, null, null);
        INSTANCE.saves();

    }

}
