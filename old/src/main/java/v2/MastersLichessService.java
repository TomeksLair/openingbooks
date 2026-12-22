package v2;

import java.io.IOException;

public class MastersLichessService extends LichessService {

    public final static MastersLichessService INSTANCE = new MastersLichessService();

    private MastersLichessService() {

    }

    @Override
    public LichessNode getFromLichessByFen(String fen) throws IOException {

        return getFromLichess("https://explorer.lichess.org/masters?variant=standard&fen=" + fen.replace("/", "%2F").replace(" ", "+") +
                "&play=&source=analysis");

    }

}
