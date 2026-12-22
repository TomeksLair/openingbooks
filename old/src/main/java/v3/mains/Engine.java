package v3.mains;

import com.fasterxml.jackson.databind.node.IntNode;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Database;
import database.MoveNode;
import database.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static database.Utils.getFromDB;
import static database.Utils.getNote;

public class Engine {

    private static final Logger logger = LoggerFactory.getLogger(Engine.class);

    private final IMoveDispatchingStrategy moveDispatchingStrategy;

    public Engine(IMoveDispatchingStrategy moveDispatchingStrategy) {
        this.moveDispatchingStrategy = moveDispatchingStrategy;
    }

    private static long lastLog = System.currentTimeMillis();

    private static String sanLogCache = "";

    private void logSan(String log, boolean enforced) {
        if (enforced || log.length() > sanLogCache.length()) {
            sanLogCache = log;
        }

        if (enforced || System.currentTimeMillis() > lastLog + 1000) {
            logger.info(sanLogCache);
            sanLogCache = "";
            lastLog = System.currentTimeMillis();
        }
    }


    public void run(String dbFenFromUI, int depth, MoveList moveList) {
        if (depth <= 0) {
            return;
        }


        String[] fenParts = dbFenFromUI.split(" moves ");

        Board board = new Board();
        board.loadFromFen(fenParts[0]);

        if (fenParts.length > 1) {
            String[] moves = fenParts[1].split(" ");

            for (String move : moves) {
                Move foundLegalMove = board.legalMoves().stream().filter(it -> it.toString().equals(move)).findFirst().get();
                board.doMove(foundLegalMove, true);
            }
        }

        if (board.isDraw() || board.isMated()) {
            return;
        }
        Position currNode = Database.INSTANCE.getByFen(dbFenFromUI);
        if (currNode == null || currNode.getChessDBNode() == null || (currNode.getChessDBNode().status.equals("ok") && currNode.getChessDBNode().moves.stream().filter(move -> move.score.canConvertToInt()).toList().isEmpty())) {

            logSan(moveList.toSanWithMoveNumbers(), true);
            logger.info(dbFenFromUI);

            try {
                getFromDB(dbFenFromUI, true, false, false);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        } else {
            logSan(moveList.toSanWithMoveNumbers(), false);
        }
        currNode = Database.INSTANCE.getByFen(dbFenFromUI);
        if (currNode == null || currNode.getChessDBNode() == null) {
            return;
        }

        List<Move> legalMoves = board.legalMoves();
        AtomicBoolean worthSaving = new AtomicBoolean(false);

        for (Move move : legalMoves) {
            try {
                board.doMove(move, true);
                if (board.isMated()) {
                    for (MoveNode moveNode : currNode.getChessDBNode().moves) {
                        if (!moveNode.uci.equals(move.toString())) {
                            continue;
                        }
                        if (!moveNode.score.canConvertToInt() || moveNode.score.asInt() != 29999) {
                            logger.info("Candidate for new score: {}", 29999);
                            logger.info("Previous: {}", moveNode.score.toString());
                            moveNode.score = new IntNode(29999);
                            if (board.getSideToMove() == Side.BLACK) {
                                moveNode.whiteDrawIn = 29999;
                                moveNode.blackDrawIn = -29999;
                            } else {
                                moveNode.whiteDrawIn = -29999;
                                moveNode.blackDrawIn = 29999;
                            }
                            moveNode.note = getNote(moveNode);
                            worthSaving.set(true);
                        }
                    }
                }
                if (board.isDraw()) {
                    for (MoveNode moveNode : currNode.getChessDBNode().moves) {
                        if (!moveNode.uci.equals(move.toString())) {
                            continue;
                        }
                        if (!moveNode.score.canConvertToInt() || moveNode.score.asInt() != 0) {
                            logger.info("Candidate for new score: {}", 0);
                            logger.info("Previous: {}", moveNode.score.toString());
                            moveNode.score = new IntNode(0);
                            if (board.getSideToMove() == Side.BLACK) {
                                moveNode.whiteDrawIn = 29999;
                                moveNode.blackDrawIn = -29999;
                            } else {
                                moveNode.whiteDrawIn = -29999;
                                moveNode.blackDrawIn = 29999;
                            }
                            moveNode.note = getNote(moveNode);
                            worthSaving.set(true);
                        }
                    }
                }
            } finally {
                board.undoMove();
            }
        }
        List<MoveNode> eventual = moveDispatchingStrategy.injectedStrategy(
                currNode.getChessDBNode().moves, moveList);

        currNode.getChessDBNode().moves.forEach(moveNode -> {
                    Move move = legalMoves.stream().filter(it -> it.toString().equals(moveNode.uci)).findFirst().get();
                    try {
                        board.doMove(move, true);
                        String childFen = board.getHalfMoveCounter() > 0 ?
                                dbFenFromUI + (dbFenFromUI.contains(" moves ") ? " " : " moves ") + move :
                                board.getFen(false, true);

                        try {
                            moveList.add(move);
                            if (eventual.stream().map(it -> it.uci).toList().contains(move.toString())) {
                                run(
                                        childFen,
                                        depth - 1, moveList
                                );
                            }
                        } finally {
                            moveList.removeLast();
                        }
                        Position afterMyMove = Database.INSTANCE.getByFen(childFen);
                        if (afterMyMove.getChessDBNode() != null && !board.isMated() && !board.isDraw()
                                && afterMyMove.getChessDBNode().moves.stream().anyMatch(moveNodeAfter -> moveNodeAfter.score.canConvertToInt())) {

                            int worstThingMyOpponentCanDo = switch (afterMyMove.getChessDBNode().status) {
                                default -> Collections.max(
                                        afterMyMove.getChessDBNode().moves.stream().filter(moveNodeAfter -> moveNodeAfter.score.canConvertToInt()).map(
                                                moveNodeAfter ->
                                                        moveNodeAfter.score.asInt()
                                        ).toList());
                            };

                            if (worstThingMyOpponentCanDo > 20000) {
                                worstThingMyOpponentCanDo--;
                            }
                            if (worstThingMyOpponentCanDo < -20000) {
                                worstThingMyOpponentCanDo++;
                            }
                            if (!moveNode.score.canConvertToInt() || moveNode.score.asInt() != -worstThingMyOpponentCanDo) {
                                logSan(moveList.toSanWithMoveNumbers() + " [" + moveNode.score.toString() + "] => ["
                                        + (-worstThingMyOpponentCanDo) + "]", true);
                                moveNode.score = new IntNode(-worstThingMyOpponentCanDo);
                                worthSaving.set(true);
                            }

                            List<MoveNode> draws = afterMyMove.getChessDBNode().moves.stream()
                                    .filter(moveNodeAfter -> moveNodeAfter.score.canConvertToInt())
                                    .filter(moveNodeAfter -> moveNodeAfter.score.asInt() == 0)
                                    .filter(moveNodeAfter -> moveNodeAfter.whiteDrawIn != null)
                                    .filter(moveNodeAfter -> moveNodeAfter.blackDrawIn != null)
                                    .toList();

                            if (!draws.isEmpty()) {
                                int minWhiteDrawIn = -Collections.max(
                                        draws.stream().map(it -> it.whiteDrawIn).toList());
                                if (minWhiteDrawIn > 20000) {
                                    minWhiteDrawIn--;
                                }
                                if (minWhiteDrawIn < -20000) {
                                    minWhiteDrawIn++;
                                }
                                if (Math.abs(minWhiteDrawIn) <= 20000) {
                                    throw new RuntimeException("catch me if you  can");
                                }

                                int minBlackDrawIn = -Collections.max(
                                        draws.stream().map(it -> it.blackDrawIn).toList());

                                if (minBlackDrawIn > 20000) {
                                    minBlackDrawIn--;
                                }
                                if (minBlackDrawIn < -20000) {
                                    minBlackDrawIn++;
                                }
                                if (Math.abs(minBlackDrawIn) <= 20000) {
                                    throw new RuntimeException("catch me if you  can");
                                }

                                if (moveNode.whiteDrawIn != minWhiteDrawIn || moveNode.blackDrawIn != minBlackDrawIn) {
                                    moveNode.whiteDrawIn = minWhiteDrawIn;
                                    moveNode.blackDrawIn = minBlackDrawIn;
                                    moveNode.note = getNote(moveNode);
                                }
                            }

                        }
                    } finally {
                        board.undoMove();
                    }
                }
        );


        if (worthSaving.get()) {
            Database.INSTANCE.saveByFen(dbFenFromUI, currNode);
        }

    }

}
