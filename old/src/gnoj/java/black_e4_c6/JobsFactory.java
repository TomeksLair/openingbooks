package chess.black_e4_c6;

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

    public final Runnable mostPopular_getC6againstE4Lichess() {
        return () -> {
            int i = 1593;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.getC6AgainstE4(lichessChessMain, i);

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

    public final Runnable mostPopular_getC6againstE4Masters() {
        return () -> {
            try {
                OpeningsFactory.Black.getC6AgainstE4(mastersChessMain, 1);

            } catch (Exception e) {
                logger.error(e.getMessage(), e);
                for (StackTraceElement ste : e.getStackTrace()) {
                    logger.error(ste.toString());
                }
            }
        };
    }

    public final Runnable fixedPos() {
        return () -> {
            int i = 8;

            while (i > 0) {
                try {
                    OpeningsFactory.FixedPos.fixedPos(lichessChessMain, i);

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
