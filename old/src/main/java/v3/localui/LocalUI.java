package v3.localui;

import io.javalin.Javalin;

public class LocalUI {

    static void main() throws Exception {

        Javalin.create(
                javalinConfig -> {
                    javalinConfig.routes.get("/cdb", new GetHandler());
                    javalinConfig.routes.get("/pgn", new PgnHandler(PgnHandler.GameType.BULLET_JEDEN_PLUS_ZERO));
                    javalinConfig.routes.get("/chesscom", new ChessComHandler());
                }).start(7070);
    }


}
