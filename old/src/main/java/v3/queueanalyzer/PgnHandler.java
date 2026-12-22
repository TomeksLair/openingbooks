package v3.queueanalyzer;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.ManualCpUpdater;
import database.Position;
import database.Utils;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import v3.battles.StockfishEngine;

import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;

import static database.Utils.getDbKeyBySan;

public class PgnHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(PgnHandler.class);

    ExecutorService executor = Executors.newFixedThreadPool(1);

    PriorityBlockingQueue<QueueItem> queue = new PriorityBlockingQueue<>(10, new Comparator<QueueItem>() {
        @Override
        public int compare(QueueItem o1, QueueItem o2) {
            if (o1.priority != o2.priority) {
                return o1.priority - o2.priority;
            }
            return o1.moveList.size() - o2.moveList.size();
        }
    });

    PgnHandler() {
        executor.submit(() -> {
            while (true) {
                try {
                    MoveList moveList = new MoveList(queue.take().moveList);
                    while (!moveList.isEmpty()) {

                        logger.info("Anazyzing in backgrond: " + moveList.toSanWithMoveNumbers());

                        Utils.getFromDB(moveList, true, true, true);
                        StockfishEngine.getChessifyStockfishEngine().getBestMove(getDbKeyBySan(moveList));
                        moveList.removeLast();
                        ManualCpUpdater.INSTANCE.run(getDbKeyBySan(moveList));
                    }
                } catch (InterruptedException _) {
                }
            }
        });
    }

    public void handle(@NotNull Context context) throws Exception {

        String pgnFromUi = context.queryParam("pgn");

        int priority = Integer.MAX_VALUE;
        try {
            priority = Integer.valueOf(context.queryParam("priority"));
        } catch (Exception _) {

        }


        MoveList moveList = new MoveList();

        moveList.loadFromSan(pgnFromUi);

        Board board = new Board();

        moveList.forEach(board::doMove);

        if (board.isMated() || board.isDraw()) {
            return;
        }

        Position fromDB = Utils.getFromDB(moveList, false, false, false);

        Utils.getDbKeyBySan(moveList);

        if (fromDB.getChessDBNode() == null) {
            queue.put(new QueueItem(moveList, priority));
        }

    }

    static class QueueItem {
        private final MoveList moveList;
        private final int priority;


        QueueItem(MoveList moveList, int priority) {
            this.moveList = moveList;
            this.priority = priority;
        }


    }
}
