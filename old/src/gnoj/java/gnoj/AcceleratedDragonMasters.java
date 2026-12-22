package chess.gnoj;

import java.io.IOException;

public class AcceleratedDragonMasters {

    public static void main(String arg[]) throws IOException, InterruptedException {

        System.setProperty("dbkind", "masters");
        int i = 5;

        while (i > 0) {
//            Openings.Black.acceleratedDragon((i + 19) / 20, i);

            i = (int) Math.min(i * 0.98, i - 1.0d);
        }
    }

}
