package v3.proxyingui;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import database.*;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;

import static database.Utils.getChessDbChinaFenByUI;
import static database.Utils.getDbFenByUI;

public class GetHandler implements Handler {

    public static final java.util.Comparator<MoveNode> MOVE_NODE_COMPARATOR = (o1, o2) ->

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

    @Override
    public void handle(@NotNull Context context) throws Exception {

        String fenFromUI = context.queryParam("board");

        String dbFenByUI = getDbFenByUI(fenFromUI);
        Position byFen = Database.INSTANCE.getByFen(dbFenByUI);


        if (byFen.getChessDBNode() == null ||
                (byFen.getChessDBNode().status.equals("ok") && byFen.getChessDBNode().moves.stream().filter(move -> move.score.canConvertToInt()).toList().isEmpty())) {
            try (CloseableHttpClient client = HttpClientBuilder.create().build()) {
                URIBuilder builder = new URIBuilder("https://www.chessdb.cn/cdb.php");


                context.req().getParameterMap().forEach(
                        (param, value) -> {
                            if ("board".equals(param)) {
                                builder.addParameter(param, getChessDbChinaFenByUI(value[0]));
                            } else {
                                builder.addParameter(param, value[0]);
                            }
                        }
                );

                builder.addParameter("json", "1");

                HttpGet request = new HttpGet(builder.build());

                HttpResponse response = client.execute(request);

                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

                String backupResponse = EntityUtils.toString(response.getEntity());
                ChessDBNode chessDBNode = mapper.readValue(backupResponse, ChessDBNode.class);
                byFen.setChessDBNode(chessDBNode);
                Database.INSTANCE.saveByFen(dbFenByUI, byFen);
            }

        }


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
