package v3.autoclicker;

import com.github.bhlangonijr.chesslib.*;
import database.Utils;
import v3.battles.EngineNode;
import v3.battles.StockfishEngine;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

public class Autoclick {

    public final static int SQUARE_SIZE = 63;

    public static long compareImages(BufferedImage i1, BufferedImage i2) {
        java.util.List<Long> retValList = new ArrayList<>();

        for (int offsetI = -1; offsetI <= 1; offsetI++) {
            for (int offsetJ = -1; offsetJ <= 1; offsetJ++) {

                long retVal = 0;
                for (int i = 1; i < SQUARE_SIZE - 1; i++) {
                    for (int j = 1; j < SQUARE_SIZE - 1; j++) {
                        long grb1 = i1.getRGB(i, j);
                        long grb2 = i2.getRGB(i + offsetI, j + offsetJ);

                        retVal += Math.abs((grb1 % 256) - (grb2 % 256));

                        grb1 /= 256;
                        grb2 /= 256;

                        retVal += Math.abs((grb1 % 256) - (grb2 % 256));

                        grb1 /= 256;
                        grb2 /= 256;

                        retVal += Math.abs((grb1 % 256) - (grb2 % 256));

                        grb1 /= 256;
                        grb2 /= 256;

                        retVal += Math.abs((grb1 % 256) - (grb2 % 256));
                    }
                }
                retValList.add(retVal);
            }
        }
        return Collections.min(retValList);

    }

    private static final long TOLERANCE = 46133;

    static RecognitionResult getPieceByImage(BufferedImage screenshot) throws IOException {
        Long min = Long.MAX_VALUE;

        // black rook

        BufferedImage pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/br.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_ROOK, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/brd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_ROOK, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/brdt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_ROOK, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/brlt2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_ROOK, Side.BLACK);
        }

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/brlt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_ROOK, Side.BLACK);
        }

        // black knight

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bn.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KNIGHT, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bndt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KNIGHT, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bnlt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KNIGHT, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bnl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KNIGHT, null);
        }

        // black bishop

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bb.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_BISHOP, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bblt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_BISHOP, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bbdt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_BISHOP, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bbd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_BISHOP, null);
        }

        //white rook
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wrl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_ROOK, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wrl2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_ROOK, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wrd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_ROOK, null);
        }

        //black queen

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bq.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_QUEEN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bqdt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_QUEEN, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bqlt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_QUEEN, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bqlt2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_QUEEN, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bql.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_QUEEN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bk.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bkl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/dklt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bklt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bkdt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bkd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_KING, Side.BLACK);
        }


        //black _ pawn

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bpd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_PAWN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bpdt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_PAWN, Side.BLACK);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bpl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_PAWN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/bplt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.BLACK_PAWN, Side.BLACK);
        }

        // white pawn

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wpl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_PAWN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wpl3.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_PAWN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wpd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_PAWN, null);
        }

        // white knight

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wnd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KNIGHT, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wndt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KNIGHT, Side.WHITE);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wnl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KNIGHT, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wnlt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KNIGHT, Side.WHITE);
        }

        // white bishop

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wbl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_BISHOP, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wbl2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_BISHOP, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wbd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_BISHOP, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wblt.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_BISHOP, Side.WHITE);
        }

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wql.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_QUEEN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wql2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_QUEEN, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wqd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_QUEEN, null);
        }
        //white king

        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wkl.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wkl2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wkd.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wkc.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KING, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/wklc2.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.WHITE_KING, null);
        }
        //        pattern = ImageIO.read(
//                Autoclick.class.getResourceAsStream("/pieces/wkd.png"));
//        min = Math.min(min, compareImages(pattern, screenshot));
//        if (min <= TOLERANCE) {
//            return Piece.WHITE_KING;
//        }
//
//
//
//        pattern = ImageIO.read(
//                Autoclick.class.getResourceAsStream("/pieces/wqc.png"));
//        min = Math.min(min, compareImages(pattern, screenshot));
//        if (min <= TOLERANCE) {
//            return Piece.WHITE_KING;
//        }


        //none


        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/light.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.NONE, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/dark.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.NONE, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/light_from.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.NONE, null);
        }
        pattern = ImageIO.read(
                Autoclick.class.getResourceAsStream("/pieces/darkfrom.png"));
        min = Math.min(min, compareImages(pattern, screenshot));
        if (min <= TOLERANCE) {
            return new RecognitionResult(Piece.NONE, null);
        }
        ClipboardUtil.copy(screenshot);
        System.err.println(min);
        System.err.println("unrecognized image in clipboard");
        System.exit(0);
        throw new RuntimeException("catch me if you can");
    }

    static void main(String[] args) throws Exception {
        StockfishEngine.getChessifyStockfishEngine().warmup();

        while (
                true
        ) {
            extracted();
        }


    }

    private static void extracted() throws Exception {
        Robot robot = new Robot();


        Board board = new Board();
        board.clear();

        Side candidate = null;

        for (int j = 0; j < 8; j++) {
            System.out.println();
            for (int i = 0; i < 8; i++) {

                Rectangle area = new Rectangle(i * SQUARE_SIZE + 7, j * SQUARE_SIZE + 151, SQUARE_SIZE, SQUARE_SIZE);
                BufferedImage screenshot = robot.createScreenCapture(area);
                RecognitionResult pieceByImage = getPieceByImage(screenshot);
                System.out.println("recognized: " + pieceByImage.piece);

                Square square = Square.encode(Rank.fromValue(
                        "RANK_" + (8 - j)), File.valueOf("FILE_" + "ABCDEFGH".substring(i, i + 1)));
                if (pieceByImage.piece != Piece.NONE) {
                    board.setPiece(pieceByImage.piece, square);
                }
                if (pieceByImage.side != null) {
                    if (candidate == null) {
                        candidate = pieceByImage.side;
                        System.err.println("setting candidate: " + candidate);

                    } else {
                        if (candidate != pieceByImage.side) {
                            System.err.println("candidate: " + candidate);
                            System.exit(0);
                        }
                    }
                }

            }
        }


        if (candidate == null) {
            System.err.println("candidate is null");
            System.exit(0);
        }
        board.setSideToMove(candidate.flip());
        String fen = board.getFen(false, true);
        if (board.getKingSquare(Side.WHITE) != Square.E1) {
            fen = fen.replace("KQkq", "kq");
        }
        if (board.getKingSquare(Side.BLACK) != Square.E8) {
            fen = fen.replace("KQkq", "KQ");
        }
        System.out.println(fen);

        StockfishEngine stockfishEngine = StockfishEngine.getChessifyStockfishEngine();
        Utils.getFromDB(fen, false, false, true);

        EngineNode bestMove = stockfishEngine.getBestMove(fen);

        String uci = bestMove.getBestMove().getUci();

        int columnFrom = uci.charAt(0) - 'a';
        int rowFrom = uci.charAt(1) - '1';

        int columnTo = uci.charAt(2) - 'a';
        int rowTo = uci.charAt(3) - '1';

        int delayMs = 200; // odstęp między kliknięciami w milisekundach

        Thread.sleep(300); // 3 sekundy na ustawienie okna

        int x = 10 + (columnFrom * SQUARE_SIZE + 32);
        int y = 152 + (7 - rowFrom) * SQUARE_SIZE + 32;

        robot.mouseMove(x, y);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);

        x = 10 + (columnTo * SQUARE_SIZE + 32);
        y = 152 + (7 - rowTo) * SQUARE_SIZE + 32;

        robot.mouseMove(x, y);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        Thread.sleep(5000);
    }

    static class RecognitionResult {
        private final Piece piece;
        private final Side side;

        RecognitionResult(Piece piece, Side side) {
            this.piece = piece;
            this.side = side;
        }
    }

}
