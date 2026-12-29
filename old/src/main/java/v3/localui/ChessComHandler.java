package v3.localui;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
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
import java.util.Collections;
import java.util.Optional;

import static database.Utils.SCORE_THEN_UCI_MOVE_NODE_COMPARATOR;

public class ChessComHandler extends AbstractHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(ChessComHandler.class);

    ChessComHandler(LocalTexel localTexel, GameType gameType) {
        super(localTexel, gameType);
    }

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

        int x = 227;
        int y = 154;

        int h = 600;

        int x1 = moveList.size() % 2 == 0 ? x : x + h;
        int y1 = moveList.size() % 2 == 0 ? y + h : y;

        int x2 = moveList.size() % 2 == 0 ? x + h : x;
        int y2 = moveList.size() % 2 == 0 ? y : y + h;

        Rectangle screenRect = new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) - Math.min(x1, x2), Math.max(y1, y2) - Math.min(y1, y2));
//        Rectangle screenRect = new Rectangle(Math.min(x1, x2), Math.min(y1, y2), 800, 800);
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
                    byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).score.canConvertToInt() ?
                            Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).uci
                            : getTexelBestMove(moveList);
        };

        Optional<Move> first = board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst();
        if (first.isPresent()) {
            Move move = first.get();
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
        } else {
            context.result(uci);
        }



    }



}
