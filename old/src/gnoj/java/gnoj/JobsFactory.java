package chess.gnoj;

import chess.ChessMain;
import chess.gnoj.gnoj.OpeningsFactory;
import v2.PlebsLichessService;
import v2.LichessService;
import v2.MastersLichessService;
import v2.PlayerLichessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JobsFactory {

    private static Logger logger = LoggerFactory.getLogger(JobsFactory.class);

    private final LichessService playerLichessService = PlayerLichessService.INSTANCE;

    private final LichessService mastersLichessService = MastersLichessService.INSTANCE;

    private final LichessService lichessLichessService = PlebsLichessService.INSTANCE;

    private final ChessMain playerChessMain = new ChessMain(playerLichessService);

    private final ChessMain mastersChessMain = new ChessMain(mastersLichessService);

    private final ChessMain lichessChessMain = new ChessMain(lichessLichessService);

    public final static JobsFactory INSTANCE = new JobsFactory();

    public final Runnable getCaroKannMasters() {
        return () -> {
            int i = 1;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.getC6AgainstE4(mastersChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable getSicilianMasters() {
        return () -> {
            int i = 1;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.sicilian(mastersChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable allBlack() {
        return () -> {
            int i = 14_322;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.getC6AgainstE4(lichessChessMain, i);
                    OpeningsFactory.Black.sicilian(lichessChessMain, i);
                    OpeningsFactory.Black.modernSicilian(lichessChessMain, i);
                    OpeningsFactory.Black.acceleratedDragon(lichessChessMain, i);
                    OpeningsFactory.Black.hyperAcceleratedDragon(lichessChessMain, i);
                    OpeningsFactory.Black.french(lichessChessMain, i);
                    OpeningsFactory.Black.slav(lichessChessMain, i);


                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable mostPopular_getC6againstE4Lichess() {
        return () -> {
            int i = 1839;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.getC6AgainstE4(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    for(StackTraceElement ste : e.getStackTrace()){
                        logger.error(ste.toString());
                    }
                }
            }
        };
    }

    public final Runnable mostPopular_getBlackStartingPosLichess(boolean withoutE4) {
        return () -> {
            int i = 6634;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.startingPos(lichessChessMain, i, withoutE4);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    logger.error(e.getMessage(), e);
                    for(StackTraceElement ste : e.getStackTrace()){
                        logger.error(ste.toString());
                    }
                }
            }
        };
    }

    public final Runnable getE6AgainstEverything() {
        return () -> {
            int i = 7_491;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.e6AgainstEverything(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable getC6AgainstEverything() {
        return () -> {
            int i = 3_327;

            while (i > 0) {
                try {
                    OpeningsFactory.Black.c6AgainstEverything(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }


    public final Runnable getWhiteFixedPosLichess() {
        return () -> {
            int i = 17_892;

            while (i > 0) {
                try {
                    OpeningsFactory.White.fixedPos(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable getFixedPosLichess() {
        return () -> {
            int i = 20_000;

            while (i > 0) {
                try {
                    OpeningsFactory.FixedPos.fixedPos(lichessChessMain, i);

                    i = (int) Math.min(i * 0.98, i - 1.0d);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
    }

    public final Runnable getPlayer() {
        return () -> {
            try {
                OpeningsFactory.Black.startingPos(playerChessMain, 1, true);
                OpeningsFactory.Black.getC6AgainstE4(playerChessMain, 1);

            } catch (Exception e) {
                e.printStackTrace();
            }
        };
    }

}
