package v2;

import java.io.IOException;

public class PlayerLichessService extends LichessService {

    public final static PlayerLichessService INSTANCE = new PlayerLichessService();

    private PlayerLichessService() {

    }

    @Override
    public LichessNode getFromLichessByFen(String fen) throws IOException {

        String color = null;
        if (fen.contains(" w ")) {
            color = "black";
        }
        if (fen.contains(" b ")) {
            color = "white";
        }
        if (color == null) {
            System.exit(120);
        }
        return getFromLichess("https://explorer.lichess.org/player?variant=standard&fen=" +
                fen
                        .replace("/", "%2F").replace(" ", "+") +
                "&play=&speeds=bullet%2Cblitz%2Crapid%2Cclassical%2Ccorrespondence%2CultraBullet&player=GambitNiepolomicki&color=" + color + "&modes=casual%2Crated&source=analysis");


    }

}
