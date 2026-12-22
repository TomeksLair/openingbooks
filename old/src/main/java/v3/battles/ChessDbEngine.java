package v3.battles;

import com.fasterxml.jackson.databind.node.IntNode;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static database.Utils.getDbKeyBySan;
import static database.Utils.getNote;

public class ChessDbEngine implements IUCIEngine {

    private static final Logger logger = LoggerFactory.getLogger(ChessDbEngine.class);

    @Override
    public EngineNode getBestMove(MoveList moveList, int tolerance, boolean random) throws Exception {
        String dbKey = Utils.getDbKeyBySan(moveList);
        Position byFen = Database.INSTANCE.getByFen(dbKey);
        ChessDBNode chessDBNode = byFen.getChessDBNode();

        if (chessDBNode == null) {
            System.err.println("Engine called in situation when it shouldn't (chessDBnode == null) ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        if (chessDBNode.moves == null) {
            System.err.println("Damaged entry in DB (moves == null): ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        List<MoveNode> eventual = new ArrayList<>(chessDBNode.moves.stream().filter(it -> it.score.canConvertToInt()).toList());
        if (eventual.isEmpty()) {
            EngineNode engineNode = StockfishEngine.getChessifyStockfishEngine().getBestMove(moveList, 0, true);
            try {
                Collection<EngineNode.Move> bestMoves = engineNode.getMultiPv().values();
                for (EngineNode.Move bestMove : bestMoves) {
                    Optional<MoveNode> moveNode = chessDBNode.
                            moves.stream().filter(it -> it.uci.equals(bestMove.getUci())).
                            findFirst();
                    if (moveNode.isPresent()) {
                        moveNode.get().score = new IntNode(bestMove.getCp());
                        moveNode.get().stockfishCp = bestMove.getCp();
                        moveNode.get().note = getNote(moveNode.get());
                        Database.INSTANCE.saveByFen(getDbKeyBySan(moveList), byFen);
                    } else {
                        System.err.println("Damaged entry in DB (moveNode not present): ");
                        System.err.println(dbKey);
                        System.err.println(bestMove.getUci());
                        System.exit(-1);
                    }
                }
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
            return engineNode;
        }
        eventual = new ArrayList<>(chessDBNode.moves.stream().filter(it -> it.score.canConvertToInt()).toList());

        int maxScore = Math.min(Collections.max(eventual.stream().map(it -> it.score.asInt()).toList()), 0);
//        int maxScore = Collections.max(eventual.stream().map(it -> it.score.asInt()).toList());

        eventual = new ArrayList<>(eventual.stream().filter(it -> it.score.asInt() >= maxScore).toList());

        if (random) {
            Collections.shuffle(eventual);
        }

        MoveNode max = eventual.getFirst();

        logger.info("{} => {}", moveList.toSanWithMoveNumbers(), max.score.asInt());

        EngineNode engineNode = new EngineNode();
        engineNode.setBestMove(new EngineNode.BestMove(max.score.asInt(), max.uci));
        return engineNode;
    }

}
