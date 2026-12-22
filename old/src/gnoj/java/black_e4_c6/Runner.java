package chess.black_e4_c6;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Runner {

    public static String DIRECTORY = "/tmp/black-e4-c6/";

    static void main(String... arg) {

        File test = new File(DIRECTORY + ".git");
        if(!test.exists()){
            System.exit(-1);
        }
        try (ExecutorService stage1 = Executors.newFixedThreadPool(2)) {

            stage1.submit(JobsFactory.INSTANCE.fixedPos());
            stage1.submit(JobsFactory.INSTANCE.mostPopular_getC6againstE4Lichess());
//            stage1.submit(JobsFactory.INSTANCE.mostPopular_getC6againstE4Masters());
//            stage1.submit(JobsFactory.INSTANCE.mostPopular_getC6againstE4Lichess());

            stage1.shutdown();
        }

    }
}