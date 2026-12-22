package v2;

import java.io.IOException;

public class PlebsLichessService extends LichessService {

    public static PlebsLichessService INSTANCE = new PlebsLichessService();

    @Override
    public LichessNode getFromLichessByFen(String fen) throws IOException {

        //https://explorer.lichess.org/lichess?variant=standard&fen=
        // rnbqkbnr%2Fpppppppp%2F8%2F8%2F8%2F8%2FPPPPPPPP%2FRNBQKBNR+w+KQkq+-+0+1
        // &play=e2e4&speeds=bullet%2Cblitz%2Crapid%2Cclassical%2Ccorrespondence%2CultraBullet&ratings=1000%2C1200%2C1400%2C1600%2C1800%2C2000%2C2200%2C2500%2C400&source=analysis

        return getFromLichess(
                "https://explorer.lichess.org/lichess?variant=standard&fen=" +
                        fen.replace("/", "%2F").replace(" ", "+") +
                        "&play=&speeds=bullet%2Cblitz%2Crapid%2Cclassical%2Ccorrespondence%2CultraBullet&ratings=1000%2C1200%2C1400%2C1600%2C1800%2C2000%2C2200%2C2500%2C400&source=analysis");

    }

}
