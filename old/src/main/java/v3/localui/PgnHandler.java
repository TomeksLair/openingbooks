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
import java.util.Collections;
import java.util.Optional;
import java.util.Random;

public class PgnHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(PgnHandler.class);

    private final static Random random = new Random();

    private final LocalTexel localTexel;

    private final GameType gameType;

    PgnHandler(GameType gameType) {
        this.gameType = gameType;

        localTexel = new LocalTexel("C:\\Users\\Pro\\szachy\\engines\\texel112\\bin\\texel64-avx2");
        localTexel.startEngine();

    }

    public static final java.util.Comparator<MoveNode> MOVE_NODE_COMPARATOR = (o1, o2) ->

    {
        if (o1.score.canConvertToInt()) {
            if (o2.score.canConvertToInt()) {
                if (Math.abs(o2.score.asInt()) > 20000 && Math.abs(o1.score.asInt()) > 20000 && Math.abs(o2.score.asInt()) < 25000 && Math.abs(o1.score.asInt()) < 25000) {
                    if (o1.rank.intValue() != o2.rank.intValue()) {
                        return o2.rank - o1.rank;
                    }
                }
                return o2.score.asInt() - o1.score.asInt();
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

        int x1 = moveList.size() % 2 == 0 ? 465 : 465 + 562;
        int y1 = moveList.size() % 2 == 0 ? 705 : 150;

        int x2 = moveList.size() % 2 == 0 ? 465 + 562 : 465;
        int y2 = moveList.size() % 2 == 0 ? 150 : 705;

        Rectangle screenRect = new Rectangle(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) - Math.min(x1, x2), Math.max(y1, y2) - Math.min(y1, y2));
        BufferedImage capture = new Robot().createScreenCapture(screenRect);
        ImageIO.write(capture, "bmp", new File("C:\\Users\\Pro\\Desktop\\tmp.bmp"));

        String uciCand;

        if (byFen.getChessDBNode() != null && byFen.getChessDBNode().moves != null && !byFen.getChessDBNode().moves.isEmpty() && Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).score.canConvertToInt()) {
            uciCand = Collections.min(byFen.getChessDBNode().moves, MOVE_NODE_COMPARATOR).uci;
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

    private String getTexelBestMove(MoveList moveList) throws IOException {
        Board board = new Board();
        for (Move move : moveList) {
            board.doMove(move, true);
        }
        long x = random.nextInt(5) + 1;

        String firstTry = localTexel.getBestMove(moveList, 2, 3000, 1000).getBestMove().getUci();

        Optional<Move> first = board.legalMoves().stream().filter(it -> it.toString().equals(firstTry)).findFirst();
        if (first.isPresent()) {
            if (board.getPiece(first.get().getTo()) != Piece.NONE ||
                    board.getPiece(first.get().getFrom()) == Piece.WHITE_KING &&
                            board.getPiece(first.get().getFrom()) == Piece.BLACK_KING || !board.isKingAttacked()) {
                Utils.sleep(1, (2L * x + 1) * 30);
            }
        }

        String uci = localTexel.getBestMove(moveList, 2, 3000, 152).getBestMove().getUci();
        Optional<Move> first1 = board.legalMoves().stream().filter(it -> it.toString().equals(uci)).findFirst();
        if (first1.isPresent()) {
            if (board.getPiece(first1.get().getTo()) == Piece.NONE &&
                    board.getPiece(first1.get().getFrom()) != Piece.WHITE_KING &&
                    board.getPiece(first1.get().getFrom()) != Piece.BLACK_KING && !board.isKingAttacked()) {
                Utils.sleep(x * x * 65, (x + 1) * (x + 1) * 65);
            } else {
                Utils.sleep(1, (2 * x + 1) * 30);
            }
        }
        return uci;
    }

    enum GameType {
        ULTRA_BULLET_JEDNA_CZWARTA, BLITZ_TRZY_PLUS_ZERO, BULLET_JEDEN_PLUS_ZERO
    }
}
