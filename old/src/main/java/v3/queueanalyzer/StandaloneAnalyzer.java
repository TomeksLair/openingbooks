package v3.queueanalyzer;

import io.javalin.Javalin;
import v3.battles.StockfishEngine;

public class StandaloneAnalyzer {

    static void main() throws Exception {

        StockfishEngine.getChessifyStockfishEngine().warmup();

        Javalin.create(
                javalinConfig -> {
                    javalinConfig.routes.get("/pgn", new PgnHandler());
                }).start(7072);
    }


}
