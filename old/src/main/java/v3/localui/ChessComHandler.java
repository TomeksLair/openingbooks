package v3.localui;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;
import database.Position;
import database.Utils;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v3.battles.LocalTexel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

public class ChessComHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(ChessComHandler.class);

    private final static Random random = new Random();

    private final LocalTexel localTexel;

    ChessComHandler() {
        localTexel = new LocalTexel("C:\\Users\\Pro\\szachy\\engines\\texel112\\bin\\texel64-avx2");
        localTexel.startEngine();

    }

    public static final Comparator<MoveNode> MOVE_NODE_COMPARATOR = (o1, o2) ->

    {
        if (o1.score.canConvertToInt()) {
            if (o2.score.canConvertToInt()) {
                if (o2.score.asInt() != o1.score.asInt()) {
                    return o2.score.asInt() - o1.score.asInt();
                }
                return o2.uci.compareTo(o1.uci);
            } else {
                return -1;
            }
        } else {
            if (o2.score.canConvertToInt()) {
                return 1;
            } else {
                return 0;
            }
        }

    };

    public void handle(@NotNull Context context) throws Exception {

        String pgnFromUi = context.queryParam("pgn");

        MoveList moveList = new MoveList();
        Board board = new Board();

        moveList.loadFromSan(pgnFromUi);
        for (Move move : moveList) {
            board.doMove(move, true);
        }

        if (board.isMated()) {
            context.result("checkmate");
            return;
        }
        if (board.isDraw()) {
            context.result("stalemate");
            return;
        }

        Position byFen = Utils.getFromDB(moveList, false, false, false);


        Robot robot = new Robot();
        Point backup = MouseInfo.getPointerInfo().getLocation();

        int x1 = moveList.size() % 2 == 0 ? 259 : 259 + 568;
        int y1 = moveList.size() % 2 == 0 ? 154 + 568 : 154;

        int x2 = moveList.size() % 2 == 0 ? 259 + 568 : 259;
        int y2 = moveList.size() % 2 == 0 ? 154 : 154 + 568;

        Rectangle screenRect = new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) - Math.min(x1, x2), Math.max(y1, y2) - Math.min(y1, y2));
        BufferedImage capture = new Robot().createScreenCapture(screenRect);
        ImageIO.write(capture, "bmp", new File("C:\\Users\\Pro\\Desktop\\tmp.bmp"));

        String uci = switch (pgnFromUi) {
            case "" -> "d2d4";
            case "1. e4" -> "c7c6";
            case "1. e4 c6 2. d4 d5 3. e5" -> "c6c5";
            case "1. d4" -> "g8f6";
            case "1. d4 d5", "1. d4 Nf6" -> "c2c4";
            case "1. d4 d5 2. c4 e6" -> "b1c3";
            case "1. d4 d5 2. c4 dxc4" -> "e2e4";
            default ->
                    byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).score.canConvertToInt() ?
                            Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).uci
                            : getTexelBestMove(moveList);
        };

        board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst().ifPresent(move -> {
            if ((board.getPiece(move.getFrom()) == Piece.WHITE_KING || board.getPiece(move.getFrom()) == Piece.BLACK_KING)
                    && !board.isKingAttacked()
                    && board.getPiece(move.getTo()) == Piece.NONE
                    && (!List.of("e1g1", "e1c1", "e8g8", "e8c8").contains(move.toString()))) {
                context.result(move.toString());
//                return;
            }
            int i = move.getFrom().getFile().ordinal();
            int j = move.getFrom().getRank().ordinal();
            robot.mouseMove(x1 + (2 * i + 1) * (x2 - x1) / 16, y1 + (2 * j + 1) * (y2 - y1) / 16);
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            i = move.getTo().getFile().ordinal();
            j = move.getTo().getRank().ordinal();
            Utils.sleep(100, 200);
            robot.mouseMove(x1 + (2 * i + 1) * (x2 - x1) / 16, y1 + (2 * j + 1) * (y2 - y1) / 16);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseMove(backup.x, backup.y);
            context.result(move.toString());
        });


    }

    private String getTexelBestMove(MoveList moveList) throws IOException {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        long x = random.nextInt(5) + 1;

        String firstTry = localTexel.getBestMove(moveList, 3, 3000, 1000).getBestMove().getUci();

        Optional<Move> first = board.legalMoves().stream().filter(it -> it.toString().equals(firstTry)).findFirst();
        if (first.isPresent()) {
            if (board.getPiece(first.get().getTo()) != Piece.NONE ||
                    board.getPiece(first.get().getFrom()) == Piece.WHITE_KING &&
                            board.getPiece(first.get().getFrom()) == Piece.BLACK_KING || board.isKingAttacked()) {
                Utils.sleep(1, (4L * x + 1) * 30);
                return firstTry;
            }
        }

        long enginePower = ChronoUnit.DAYS.between(LocalDate.of(
                2026, 9, 12), LocalDate.now());

        String uci = localTexel.getBestMove(moveList, 2, 3000, (int) enginePower).getBestMove().getUci();

        Optional<Move> first1 = board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst();
        if (first1.isPresent()) {
            if (board.getPiece(first1.get().getTo()) == Piece.NONE &&
                    board.getPiece(first1.get().getFrom()) != Piece.WHITE_KING &&
                    board.getPiece(first1.get().getFrom()) != Piece.BLACK_KING && !board.isKingAttacked()) {
                Utils.sleep(x * x * 100, (x + 1) * (x + 1) * 100);
            } else {
                Utils.sleep(1, (4 * x + 1) * 30);
            }
        }
        return uci;
    }

    enum GameType {
        ULTRA_BULLET_JEDNA_CZWARTA, BLITZ_TRZY_PLUS_ZERO, BULLET_JEDEN_PLUS_ZERO
    }
}
