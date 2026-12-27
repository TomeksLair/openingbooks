package v3.localui;

import io.javalin.Javalin;
import v3.battles.LocalTexel;

public class LocalUI {

    static void main() throws Exception {

        var localTexel = new LocalTexel("C:\\Users\\Pro\\szachy\\engines\\texel112\\bin\\texel64-avx2");
        localTexel.startEngine();

        Javalin.create(
                javalinConfig -> {
                    javalinConfig.routes.get("/cdb", new GetHandler());
                    javalinConfig.routes.get("/pgn", new PgnHandler(PgnHandler.GameType.BULLET_JEDEN_PLUS_ZERO, localTexel));
                    javalinConfig.routes.get("/chesscom", new ChessComHandler(localTexel));
                }).start(7070);
    }


}
