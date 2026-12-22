package v3.proxyingui;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PostHandler implements Handler {

    private static final Logger logger = LoggerFactory.getLogger(PostHandler.class);

    @Override
    public void handle(@NotNull Context context) throws Exception {

        try (CloseableHttpClient client = HttpClientBuilder.create().build()) {
            URIBuilder builder = new URIBuilder("https://www.chessdb.cn/cdb.php");


            context.formParamMap().forEach(
                    (param, value) -> {
                        builder.addParameter(param, value.getFirst());
                    }
            );

            HttpPost request = new HttpPost(builder.build());

            HttpResponse response = client.execute(request);

            String string = EntityUtils.toString(response.getEntity());

            logger.info("Response :[{}]", string);
            context.result(string);

        }

    }
}
