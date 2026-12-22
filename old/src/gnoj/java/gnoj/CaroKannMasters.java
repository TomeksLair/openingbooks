package chess.gnoj;

import java.io.IOException;

public class CaroKannMasters {

    public static void main(String... arg) throws IOException, InterruptedException {

        System.setProperty("dbkind", "masters");
        int i = 74;

        while (i > 0) {
//            Openings.Black.caroKannForBlack((i + 19) / 20, i);

            i = (int) Math.min(i * 0.98, i - 1.0d);
        }
    }

}
