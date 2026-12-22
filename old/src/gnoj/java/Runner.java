package chess;


import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.MoveList;
import v2.Openings;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Runner {

    static void main(String... arg) {

        Runtime.getRuntime().addShutdownHook(
                new Thread(() ->
                {
                    try {
                        Thread.sleep(15000);
                    } catch (InterruptedException ignored) {

                    }
                    ChessMain.missing.values().forEach(
                            System.err::println
                    );
                    ChessMain.missingDirectories.values().forEach(
                            System.err::println
                    );
                })
        );

//        try (ExecutorService stage1 = Executors.newFixedThreadPool(2)) {
//
//            List<Openings> openings = new ArrayList<>(Openings.white());
//            Collections.shuffle(openings);
//
//            openings.forEach(opening -> {
//                stage1.submit(
//                        JobsFactory.INSTANCE.getAny(
//                                "MASTERS",
//                                new MoveList(opening.getMoveList()),
//                                "/opt/IdeaProjects/OpeningBooks/" + opening.getRepoPath() + "/",
//                                2,
//                                1,
//
//                                Side.valueOf(opening.name().substring(0, 5)),
//                                " " + opening.name() +
//                                        " (" + openings.indexOf(opening) + "/" +
//                                        openings.size() + ")"
//                        )
//                );
//            });
//
//            stage1.shutdown();
//        }

        List.of("PLEBS"/*, "MASTERS"*/).forEach(
                database -> {
//                    try (ExecutorService stage1 = Executors.newFixedThreadPool(2)) {
//
//                        Set<Openings> openings = Openings.valuesOverride();
//                        openings.forEach(opening -> {
//                            stage1.submit(
//                                    JobsFactory.INSTANCE.getAny(
//                                            database,
//                                            new MoveList(opening.getMoveList()),
//                                            "/opt/IdeaProjects/OpeningBooks/" + opening.getRepoPath() + "/",
//                                            1_000_000_000,
//                                            1_000_000_000,
//
//                                            // I'm glad both BLACK and WHITE has 5 letters ;)
//
//                                            Side.valueOf(opening.name().substring(0, 5)),
//                                            " " + opening.name() +
//                                                    " (" + Openings.valuesOverride().stream().toList().indexOf(opening) + "/" +
//                                                    Openings.valuesOverride().size() + ")"
//                                    )
//                            );
//                        });
//
//                        stage1.shutdown();
//                    }

                    // 1748
                    // 1859
                    for (int i = 1580; i > 0; i -= 10) {
                        try (ExecutorService stage1 = Executors.newFixedThreadPool(2)) {

                            List<Openings> openings = new ArrayList<>(Openings.valuesOverride());
                            Collections.shuffle(openings);

                            int finalI = i;
                            openings.forEach(opening -> {
                                stage1.submit(
                                        JobsFactory.INSTANCE.getAny(
                                                database,
                                                new MoveList(opening.getMoveList()),
                                                "/opt/IdeaProjects/OpeningBooks/" + opening.getRepoPath() + "/",
                                                finalI,
                                                finalI - 1,

                                                // I'm glad both BLACK and WHITE has 5 letters ;)

                                                Side.valueOf(opening.name().substring(0, 5)),
                                                " " + opening.name() +
                                                        " (" + openings.indexOf(opening) + "/" +
                                                        openings.size() + ")"
                                        )
                                );
                            });

                            stage1.shutdown();
                        }
                    }
                });
    }

}