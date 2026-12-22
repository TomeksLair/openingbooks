import io.javalin.Javalin;

void main() throws Exception {

    StockfishEngine.getChessifyStockfishEngine().warmup();

    Javalin.create(
            javalinConfig -> {
                javalinConfig.routes.get("/pgn", new PgnHandler());
            }).start(7072);
}
