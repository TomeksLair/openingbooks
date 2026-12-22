package v2;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public abstract class LichessService {

    public LichessNode workarroundGetFromLichessByFen(String fen) throws IOException {
        LichessNode lichessNode = getFromLichessByFen(fen);
        lichessNode.moves.sort((o1, o2) ->
                -Long.compare(o1.black + o1.draws + o1.white,
                        o2.black + o2.white + o2.draws));
        lichessNode.moves.forEach(
                it -> it.uci = mapMoveToCorrectUci(it)
        );
        return lichessNode;
    }

    protected abstract LichessNode getFromLichessByFen(String fen) throws IOException;

    protected static synchronized LichessNode getFromLichess(String url) throws IOException {
        try (CloseableHttpClient client = HttpClientBuilder.create().build()) {

            // https://explorer.lichess.org/li/masters?variant=standard&fen=rnbq1rk1%2Fppp2ppp%2F4pn2%2Fb2p4%2F3P1B2%2F2N1P3%2FPPP1NPPP%2FR2QKBR1+w+Q+-+5+7&play=&source=analysis
            // https://explorer.lichess.org/masters?variant=standard&fen=rnbq1rk1%2Fppp2ppp%2F4pn2%2Fb2p4%2F3P1B2%2F2N1P3%2FPPP1NPPP%2FR2QKBR1+w+Q+-+5+7&play=&speeds=bullet%2Cblitz%2Crapid%2Cclassical%2Ccorrespondence&ratings=1000%2C1200%2C1400%2C1600%2C1800%2C2000%2C2200%2C2500&source=analysis

            HttpGet request = new HttpGet(url);

//            request.addHeader("Authorization", ConfidentialConfig.LICHESS_TOKEN);

            HttpResponse response = client.execute(request);
            String result = new BufferedReader(new InputStreamReader(response.getEntity().getContent())).readLine();

            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            LichessNode jsonNode = mapper.readValue(result, LichessNode.class);

            return jsonNode;
        }
    }


    protected static String mapMoveToCorrectUci(LichessNode.LichessSubnode lichessSubnode) {
        if ("O-O".equals(lichessSubnode.san) && "e1h1".equals(lichessSubnode.uci)) {
            return "e1g1";
        }
        if ("O-O".equals(lichessSubnode.san) && "e8h8".equals(lichessSubnode.uci)) {
            return "e8g8";
        }
        if ("O-O-O".equals(lichessSubnode.san) && "e1a1".equals(lichessSubnode.uci)) {
            return "e1c1";
        }
        if ("O-O-O".equals(lichessSubnode.san) && "e8a8".equals(lichessSubnode.uci)) {
            return "e8c8";
        }
        return lichessSubnode.uci;
    }
}
