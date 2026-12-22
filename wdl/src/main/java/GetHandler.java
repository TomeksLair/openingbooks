import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Comparator;

public class GetHandler implements Handler {

    public static final Comparator<MoveNode> MOVE_NODE_COMPARATOR = (o1, o2) ->

    {
        if (o1.score.canConvertToInt()) {
            if (o2.score.canConvertToInt()) {
                if (Math.abs(o2.score.asInt()) > 20000 && Math.abs(o1.score.asInt()) > 20000 &&
                        Math.abs(o2.score.asInt()) < 25000 && Math.abs(o1.score.asInt()) < 25000
                ) {
                    if (o1.rank.intValue() != o2.rank.intValue()) {
                        return o2.rank - o1.rank;
                    }
                }
                return o2.score.asInt() - o1.score.asInt();
            } else {
                return -1;
            }
        } else {
            if (o2.score.canConvertToInt()) {
                return 1;
            } else {
                return 0;
            }
        }

    };

    public void handle(@NotNull Context context) throws IOException {

        String fenFromUI = context.queryParam("board");

        String dbFenByUI = Utils.getDbFenByUI(fenFromUI);

        Utils.createDummyIfNotPresent(dbFenByUI);

        MaiaEngine.getMaia().getBestMove(dbFenByUI);

        Position byFen = Database.INSTANCE.getByFen(dbFenByUI);

        switch (byFen.getChessDBNode().status) {
            case "checkmate":
                context.result("checkmate");
                return;
            case "stalemate":
                context.result("stalemate");
                return;
            case "invalid board":
                context.result("invalid board");
                return;
            case "ok":
                ManualCpUpdater.INSTANCE.run(dbFenByUI);
                byFen = Database.INSTANCE.getByFen(dbFenByUI);
                byFen.getChessDBNode().moves.sort(MOVE_NODE_COMPARATOR);
                context.result(String.join(
                        "|", byFen.getChessDBNode().moves.stream().

                                map(it ->

                                        "move:" + it.uci + ",score:"

                                                + (it.score.canConvertToInt() ? it.score.asInt() : it.score.asText()) +

                                                ",rank:" +

                                                it.rank +

                                                " ,note:" + it.note + ",winrate:" + it.winrate).

                                toList()
                ));
                return;
            default:
                throw new RuntimeException("Catch me if you can!");
        }


    }
}
