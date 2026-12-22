package v3.proxyingui;

import io.javalin.Javalin;

public class ProxyingUI {

    static void main() throws ClassNotFoundException {

        Javalin.create(
                javalinConfig -> {
                    javalinConfig.staticFiles.add("/static");//add() accepts path to directory with static files
                    javalinConfig.routes.get("/cdb", new GetHandler());
                    javalinConfig.routes.post("/cdb", new PostHandler());
                }).start(7070);
    }


}
