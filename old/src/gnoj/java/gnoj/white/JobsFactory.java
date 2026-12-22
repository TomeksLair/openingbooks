package chess.gnoj.white;

import chess.ChessMain;
import v2.PlebsLichessService;
import v2.LichessService;
import v2.MastersLichessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JobsFactory {

    private static final Logger logger = LoggerFactory.getLogger(JobsFactory.class);

    private final LichessService lichessLichessService = PlebsLichessService.INSTANCE;

    private final LichessService mastersLichessService = MastersLichessService.INSTANCE;

    private final ChessMain lichessChessMain = new ChessMain(lichessLichessService);

    private final ChessMain mastersChessMain = new ChessMain(mastersLichessService);

    public final static JobsFactory INSTANCE = new JobsFactory();

    public final Runnable getStartingPosLichess() {
        return () -> {
            int i = 6117;

            while (i > 0) {
                try {
                    OpeningsFactory.White.startingPos(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    for (StackTraceElement ste : e.getStackTrace()) {
                        logger.error(ste.toString());
                    }
                }
            }
        };
    }

    public final Runnable getFrenchDefenceLichess() {
        return () -> {
            int i = 4161;

            while (i > 0) {
                try {
                    OpeningsFactory.White.frenchDefence(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    for (StackTraceElement ste : e.getStackTrace()) {
                        logger.error(ste.toString());
                    }
                }
            }
        };
    }

    public final Runnable getStartingPosMaster() {
        return () -> {
            try {
                OpeningsFactory.White.startingPos(mastersChessMain, 1);

            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                for (StackTraceElement ste : e.getStackTrace()) {
                    logger.error(ste.toString());
                }
            }

        };
    }

    public final Runnable geFrenchDefenceMaster() {
        return () -> {
            int i = 1;

            while (i > 0) {
                try {
                    OpeningsFactory.White.frenchDefence(mastersChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    for (StackTraceElement ste : e.getStackTrace()) {
                        logger.error(ste.toString());
                    }
                }
            }
        };
    }


}
