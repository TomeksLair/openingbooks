package v3.localui;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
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

import static database.Utils.SCORE_THEN_UCI_MOVE_NODE_COMPARATOR;

public class PgnHandler extends AbstractHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(PgnHandler.class);

    private final GameType gameType;

    PgnHandler(GameType gameType, LocalTexel localTexel) {
        super(localTexel);
        this.gameType = gameType;

    }

    public void handle(@NotNull Context context) throws Exception {

        String pgnFromUi = context.queryParam("pgn");

        MoveList moveList = new MoveList();
        Board board = new Board();

        moveList.loadFromSan(pgnFromUi);
        for (Move move : moveList) {
            board.doMove(move, true);
        }

        Position byFen = Utils.getFromDB(moveList, false, false, false);

        if (board.isMated()) {
            context.result("checkmate");
            return;
        }
        if (board.isDraw()) {
            context.result("stalemate");
            return;
        }

        Robot robot = new Robot();
        Point backup = MouseInfo.getPointerInfo().getLocation();

        int x1 = moveList.size() % 2 == 0 ? 465 : 465 + 555;
        int y1 = moveList.size() % 2 == 0 ? 705 : 150;

        int x2 = moveList.size() % 2 == 0 ? 465 + 555 : 465;
        int y2 = moveList.size() % 2 == 0 ? 150 : 705;

        Rectangle screenRect = new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) - Math.min(x1, x2), Math.max(y1, y2) - Math.min(y1, y2));
        BufferedImage capture = new Robot().createScreenCapture(screenRect);
        ImageIO.write(capture, "bmp", new File("C:\\Users\\Pro\\Desktop\\tmp.bmp"));

        String uciCand;

        if (byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).score.canConvertToInt()) {
            uciCand = Collections.min(byFen.getChessDBNode().moves, SCORE_THEN_UCI_MOVE_NODE_COMPARATOR).uci;
        } else {
            uciCand = getTexelBestMove(moveList);
        }
        String uci = uciCand;

        board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst().ifPresent(move -> {
            if (board.getPiece(move.getFrom()) == Piece.WHITE_KING || board.getPiece(move.getFrom()) == Piece.BLACK_KING) {
                context.result(move.toString());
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

}
