package chess;


import v2.LichessService;
import chess.stockfish.IStockfishService;
import chess.stockfish.StockfishFactory;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.commons.io.FileUtils;
import v2.LichessNode;
import v2.Openings;
import v2.StockfishNode;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;

import static v2.Utils.pathify;


public class ChessMain {

    private final LichessService lichessService;

    static IStockfishService stockfishService = StockfishFactory.getFacade();

    public ChessMain(LichessService lichessService) {
        this.lichessService = lichessService;
    }

    public static Map<String, String> missing = new TreeMap<>();
    public static Map<String, String> missingDirectories = new TreeMap<>();

    public void check(MoveList moveList, String basePath, long submovesThreshold, String progress, boolean checkForOpening) throws IOException, InterruptedException {

        System.out.println("Progress:" + progress);

        Board board = new Board();

        for (Move move : moveList) {
            board.doMove(move);
        }

        if (checkForOpening && Openings.OPENINGS_MAP.get(board.getSideToMove()).containsKey(board.getFen(false, true))) {
            File directory = new File(basePath + pathify(moveList.toSanWithMoveNumbers()));
            FileUtils.deleteDirectory(directory);
            directory.mkdirs();

            FileUtils.writeStringToFile(
                    new File(directory.getAbsolutePath() + "/readme.MD"),
                    Openings.OPENINGS_MAP.get(board.getSideToMove()).get(board.getFen(false, true)),
                    Charset.forName("UTF-8"));
            return;
        }
        if (checkForOpening && Openings.OPENINGS_FENS.contains(board.getFen(false, true))) {
            if (!missing.containsKey(board.getFen(false, true))) {
                System.err.println("Should have separate repo: " + board.getFen(false, true));
                System.err.println("Should have separate repo: " + moveList.toSanWithMoveNumbers());
                LichessNode tmp = lichessService.workarroundGetFromLichessByFen(board.getFen());
                long count = tmp.black + tmp.draws + tmp.white;
                if (tmp.opening != null) {
                    String openingName = tmp.opening.name;
                    String enumName = openingName.toUpperCase().replace(".", "").replace("-", "").replace("'", "").replace(":", "").replace(",", "").replace(" ", "_");
                    String san = moveList.toSanWithMoveNumbers();
                    String upperBounds = "Map.of(\"PLEBS\", PLEBS_UPPER_BOUND, \"MASTERS\", MASTERS_UPPER_BOUND)";
                    String lowerBounds = " Map.of(\"PLEBS\", PLEBS_LOWER_BOUND, \"MASTERS\", MASTERS_LOWER_BOUND)";
                    missing.putIfAbsent(board.getFen(false, true),
                            board.getSideToMove() + "_" + enumName + "(\"" + openingName + "\",\"" + san + "\"," + upperBounds +
                                    "," + lowerBounds + "),");
                }
            }
            return;
        }
        if (board.isRepetition()) {
            return;
        }
        // FIRSTLY CHECK IF i'm PREpared fot this situation

        List<Move> myAvailableMoves = board.legalMoves();

        // randomness to avoid LIchess HTTP 429

        Collections.shuffle(myAvailableMoves);

        List<Move> myPreparedMoves = new ArrayList<>(1);

        for (Move myMove : myAvailableMoves) {
            moveList.add(myMove);
            board.doMove(myMove);

            File file = new File(basePath + pathify(moveList.toSanWithMoveNumbers()));
            if (file.exists()) {
                myPreparedMoves.add(myMove);
            }
            board.undoMove();
            moveList.removeLast();

        }


        if (myPreparedMoves.isEmpty()) {


            try {
                StockfishNode bestMove = stockfishService.getBestMove(board.getFen(), new MoveList(moveList), board.getSideToMove());

                moveList.add(new Move(bestMove.getBestMove(), board.getSideToMove()));

                File directory = new File(basePath + pathify(moveList.toSanWithMoveNumbers()));
                directory.mkdirs();
                File file = new File(directory.getAbsolutePath() + "/sf");
                file.createNewFile();
                File oldfile = new File(directory.getParentFile().getParentFile().getAbsolutePath() + "/sf");
                if (oldfile.exists()) {
                    oldfile.delete();
                }
                moveList.removeLast();

                myPreparedMoves.add(new Move(bestMove.getBestMove(), board.getSideToMove()));
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }
        } else {
            System.out.println("Already prepared FEN is:  " + board.getFen());
            System.out.println("Already prepared PGN is:  " + moveList.toSanWithMoveNumbers());
            System.out.println("Already prepared move is: " + myPreparedMoves.stream().map(
                    move -> {
                        moveList.add(move);
                        String last = Arrays.asList(moveList.toSanArray()).getLast();
                        moveList.removeLast();
                        return last;
                    }
            ).collect(Collectors.toSet()));
        }

        for (Move myMove : myPreparedMoves) {
            try {
                moveList.add(myMove);
                board.doMove(myMove);

                if (Openings.OPENINGS_MAP.get(board.getSideToMove().flip()).containsKey(board.getFen(false, true))) {
                    File directory = new File(basePath + pathify(moveList.toSanWithMoveNumbers()));
                    FileUtils.deleteDirectory(directory);
                    directory.mkdirs();

                    FileUtils.writeStringToFile(
                            new File(directory.getAbsolutePath() + "/readme.MD"),
                            Openings.OPENINGS_MAP.get(board.getSideToMove().flip()).get(board.getFen(false, true)),
                            Charset.forName("UTF-8"));
                    return;
                }
                if (Openings.OPENINGS_FENS.contains(board.getFen(false, true))) {
                    if (!missing.containsKey(board.getFen(false, true))) {
                        System.err.println("Should have separate repo: " + board.getFen(false, true));
                        System.err.println("Should have separate repo: " + moveList.toSanWithMoveNumbers());
                        LichessNode tmp = lichessService.workarroundGetFromLichessByFen(board.getFen());
                        long count = tmp.black + tmp.draws + tmp.white;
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
                    return;
                }

                List<String> movesFromLichess = Collections.emptyList();
                //lichessService.checkIfWasPlayed(board.getFen(), submovesThreshold);

                List<Move> myOpponentsMoves = board.legalMoves();
                Collections.shuffle(myOpponentsMoves);

                myOpponentsMoves.sort((o1, o2) -> {

                            int i1 = movesFromLichess.indexOf(o1.toString());
                            int i2 = movesFromLichess.indexOf(o2.toString());
                            if (i1 < 0) {
                                if (i2 < 0) {
                                    return 0;
                                }
                                return 1;
                            }
                            if (i2 < 0) {
                                return -1;
                            }
                            return i1 - i2;
                        }
                );

                System.out.println("FEN is:  " + board.getFen());
                System.out.println("Moves from Lichess: " + movesFromLichess.toString());
                System.out.println("Legal moves: " + myOpponentsMoves);
                List<Move> intersect = myOpponentsMoves.stream().filter(myOpponentsMove -> (movesFromLichess.contains(myOpponentsMove.toString()) || movesFromLichess.size() >= 12)
                        || ((moveList.size() <= 20) && (Set.of(0, 1, 2, 3, 4, 5, 6, 7, 8).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 22) && (Set.of(0, 1, 2, 3, 4, 5, 6, 7).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 24) && (Set.of(0, 1, 2, 3, 4, 5, 6).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 26) && (Set.of(0, 1, 2, 3, 4, 5).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 28) && (Set.of(0, 1, 2, 3, 4).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 30) && (Set.of(0, 1, 2, 3).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 32) && (Set.of(0, 1, 2).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                        || ((moveList.size() <= 100) && (Set.of(0, 1).contains(movesFromLichess.indexOf(myOpponentsMove.toString()))))
                ).toList();
                System.out.println("Intersecion: " + intersect);


                for (Move myOpponentsMove : intersect) {
                    MoveList nextPosisionToCheck = new MoveList(moveList);
                    nextPosisionToCheck.add(myOpponentsMove);
                    check(nextPosisionToCheck, basePath, submovesThreshold, progress + " (" + (myOpponentsMoves.indexOf(myOpponentsMove) + 1) + "/" + intersect.size() + ")", true);
                }
            } finally {
                board.undoMove();
                moveList.removeLast();
            }

        }
    }

    public void main() throws IOException, InterruptedException {

//        PGNWriter.printCaroKannPGN();

//        {
//            int i = 309313;
//
//            while (i > 0) {
//                Openings.White.englundCountergambit((i + 19) / 20, i);
//                i = (int) Math.min(i * 0.98, i - 1.0d);
//            }
//        }


//        int i = 238241;


//        {
//            int i = 1_000_000_000;
//
//            while (i > 0) {
//                Openings.Black.french((i + 19) / 20, i);
//                Openings.Black.slav((i + 19) / 20, i);
//
//                i = (int) Math.min(i * 0.98, i - 1.0d);
//            }
//        }
    }


}
