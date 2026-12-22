package v3;

import com.fasterxml.jackson.databind.node.IntNode;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.Database;
import database.MoveNode;
import database.Position;
import database.Utils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static database.Utils.getFromDB;

public class Battleship {

    private static final Logger logger = LoggerFactory.getLogger(Battleship.class);

    public static Battleship INSTANCE = new Battleship();

    private static long lastLog = System.currentTimeMillis();

    private static String sanLogCache = "";

    private void logSan(String log) {
        if (log.length() > sanLogCache.length()) {
            sanLogCache = log;
        }

        if (System.currentTimeMillis() > lastLog + 1000) {
            logger.info(sanLogCache);
            sanLogCache = "";
            lastLog = System.currentTimeMillis();
        }
    }

    public void run(String dbFenFromUI, int depth, boolean queryMyself, MoveList moveList) {
        if (depth <= 0) {
            return;
        }

        logSan(moveList.toSanWithMoveNumbers());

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
            if (queryMyself) {
                logger.info(dbFenFromUI);
                try {
                    getFromDB(dbFenFromUI, true, false, false);

                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        currNode = Database.INSTANCE.getByFen(dbFenFromUI);
        if (currNode == null || currNode.getChessDBNode() == null || (currNode.getChessDBNode().status.equals("ok") && currNode.getChessDBNode().moves.stream().filter(move -> move.score.canConvertToInt()).toList().isEmpty())) {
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
                            worthSaving.set(true);
                        }
                        String newNote = board.getSideToMove() == Side.BLACK ? "D <= 29999. D >= -29999." : "D >= -29999. D <= 29999.";
                        if (!moveNode.note.equals(newNote)) {
//                            logger.info("Candidate for new note: {}", newNote);
//                            logger.info("Previous: {}", moveNode.note);
//                            moveNode.note = newNote;
//                            worthSaving.set(true);
                        }
                    }
                }
            } finally {
                board.undoMove();
            }
        }

        List<MoveNode> eventual = injectedStrategy(currNode.getChessDBNode().moves.stream().filter(it -> it.score.canConvertToInt()).toList(), moveList);

        if (eventual.isEmpty()) {
            return;
        }

        currNode.getChessDBNode().moves.forEach(moveNode -> {
            Move move = legalMoves.stream().filter(it -> it.toString().equals(moveNode.uci)).findFirst().get();
            try {
                board.doMove(move, true);
                String childFen = board.getHalfMoveCounter() > 0 ? dbFenFromUI + (dbFenFromUI.contains(" moves ") ? " " : " moves ") + move : board.getFen(false, true);

                try {
                    moveList.add(move);
                    if (eventual.stream().map(it -> it.uci).toList().contains(move.toString())) {
                        run(childFen, depth - 1, true, moveList);
                    }
                } finally {
                    moveList.removeLast();
                }
                Position afterMyMove = Database.INSTANCE.getByFen(childFen);
                if (afterMyMove.getChessDBNode() != null && !board.isMated() && !board.isDraw() && afterMyMove.getChessDBNode().moves.stream().anyMatch(moveNodeAfter -> moveNodeAfter.score.canConvertToInt())) {

                    int worstThingMyOpponentCanDo = switch (afterMyMove.getChessDBNode().status) {
                        default ->
                                Collections.max(afterMyMove.getChessDBNode().moves.stream().filter(moveNodeAfter -> moveNodeAfter.score.canConvertToInt()).map(moveNodeAfter -> moveNodeAfter.score.asInt()).toList());
                    };

                    if (worstThingMyOpponentCanDo > 20000) {
                        worstThingMyOpponentCanDo--;
                    }
                    if (worstThingMyOpponentCanDo < -20000) {
                        worstThingMyOpponentCanDo++;
                    }
                    if (!moveNode.score.canConvertToInt() || moveNode.score.asInt() != -worstThingMyOpponentCanDo) {
                        logger.info("Candidate for new score: {}", -worstThingMyOpponentCanDo);
                        logger.info("Previous: {}", moveNode.score.toString());
                        moveNode.score = new IntNode(-worstThingMyOpponentCanDo);
                        worthSaving.set(true);
                    }
                    List<MoveNode> draws = afterMyMove.getChessDBNode().moves.stream().filter(moveNodeAfter -> moveNodeAfter.score.canConvertToInt()).filter(moveNodeAfter -> moveNodeAfter.score.asInt() == 0).filter(moveNodeAfter -> moveNodeAfter.note.split("[ .]").length > 6).filter(moveNodeAfter -> NumberUtils.isCreatable(moveNodeAfter.note.split("[ .]")[6])).toList();
                    String newNote;
                    if (draws.isEmpty() || worstThingMyOpponentCanDo != 0) {
                        newNote = "Cached";
                    } else {
                        int minInt = -Collections.max(draws.stream().map(it -> Integer.parseInt(it.note.split("[ .]")[2])).toList());
                        if (minInt > 20000) {
                            minInt--;
                        }
                        if (minInt < -20000) {
                            minInt++;
                        }

                        if (Math.abs(minInt) <= 20000) {
                            throw new RuntimeException("catch me if you  can");
                        }
                        String minGamePlay = String.valueOf(minInt);

                        int maxTmp = -Collections.max(draws.stream().map(it -> Integer.parseInt(it.note.split("[ .]")[6])).toList());

                        if (maxTmp > 20000) {
                            maxTmp--;
                        }
                        if (maxTmp < -20000) {
                            maxTmp++;
                        }

                        if (Math.abs(maxTmp) <= 20000) {
                            throw new RuntimeException("catch me if you  can");
                        }

                        String maxGamePlay = String.valueOf(maxTmp);
                        newNote = (minInt > 0 ? "D <= " : "D >= ") + minGamePlay + (maxTmp > 0 ? ". D <= " : ". D >= ") + maxGamePlay + ".";
                    }
                    if (moveNode.score.asInt() == 0 && !newNote.equals(moveNode.note)) {
//                        logger.info("Candidate for new note: {}", newNote);
//                        logger.info("Previous: {}", moveNode.note);
//                        moveNode.note = newNote;
//                        worthSaving.set(true);
                    }
                }
            } finally {
                board.undoMove();
            }
        });


        if (worthSaving.get()) {
            Database.INSTANCE.saveByFen(dbFenFromUI, currNode);
        }

    }

    private static int workarround = -1;

    static void main(String[] args) {

        int depth = 1;

        while (true) {

            for (String san : List.of("")) {
                MoveList moveList = new MoveList();
                moveList.loadFromSan(san);

                String dbKey = Utils.getDbKeyBySan(moveList);


                workarround = Math.abs(Collections.max(Database.INSTANCE.getByFen(dbKey).getChessDBNode().moves.stream().filter(it -> it.score.canConvertToInt()).map(it -> it.score.asInt()).toList()));

                Battleship.INSTANCE.run(dbKey, depth++, false, moveList);
            }
        }


    }

    private static List<MoveNode> injectedStrategy(List<MoveNode> input, MoveList moveList) {

        ArrayList<MoveNode> eventual = new ArrayList<>(input.stream().filter(it -> Math.abs(it.score.asInt()) == Math.abs(workarround)).toList());
//        if (eventual.isEmpty()) {

        if (eventual.size() <= (workarround == 0 ? 2 : 1)) {
            return eventual;

        }

        eventual.sort((o1, o2) -> o2.score.asInt() - o1.score.asInt());
        return eventual.subList(0, workarround == 0 ? 2 : 1);
//        }


//        return Collections.singletonList(Collections.max(input, new Comparator<JavalinTest.MoveNode>() {
//            @Override
//            public int compare(JavalinTest.MoveNode o1, JavalinTest.MoveNode o2) {
//                if (o1.score.asInt() == 0 && o2.score.asInt() == 0) {
//                    if (o1.note.split("[ .]").length > 6) {
//                        if (o2.note.split("[ .]").length > 6) {
//                            return Integer.parseInt(o2.note.split("[ .]")[2]) - Integer.parseInt(o1.note.split("[ .]")[2]);
//                        } else {
//                            return -1;
//                        }
//                    } else {
//                        if (o2.note.split("[ .]").length > 6) {
//                            return 1;
//                        } else {
//                            return 0;
//                        }
//                    }
//                }
//                return o1.score.asInt() - o2.score.asInt();
//            }
//        }));
    }

}
