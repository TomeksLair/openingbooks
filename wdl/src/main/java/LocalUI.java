import io.javalin.Javalin;

void main() throws Exception {

    MaiaEngine.getMaia().warmup();

    Javalin.create(
            javalinConfig -> {
                javalinConfig.staticFiles.add("/static");
                javalinConfig.routes.get("/cdb", new GetHandler());
            }).start(7071);
}
