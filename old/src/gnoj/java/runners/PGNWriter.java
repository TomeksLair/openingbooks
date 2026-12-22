package chess.runners;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import static chess.Config.SRC_MAIN_RESOURCES_C6_AGAINST_EVERYTHING;

public class PGNWriter {
    static void printPNG(StringBuilder appender, String path, int depth) {
        File file = new File(path);

        List<File> directories = Arrays.stream(file.listFiles()).filter(File::isDirectory).toList();
        if(directories.isEmpty()){
            return;
        }
        File mainline = directories.get(0);

        {
            if (depth % 2 == 1) {
                appender.append(" " + (depth + 1) / 2 + ". ");
            } else {
                appender.append(" " + (depth + 1) / 2 + "... ");
            }
            String name = mainline.getName();
            String[] s = name.split(" ");
            appender.append(s[s.length - 1]);
        }

        for (int i = 1; i < directories.size(); i++) {
            File children = directories.get(i);
            if (children.isDirectory()) {
                appender.append(" (");
                if(depth < 10) {
                    System.out.println();
                } else {
                    System.out.print(" ");
                }
                String name = children.getName();
                String[] s = name.split(" ");
                if (depth % 2 == 1) {
                    appender.append((depth + 1) / 2 + ". ");
                    System.out.print((depth + 1) / 2 + ". ");
                } else {
                    appender.append( (depth + 1) / 2 + "... ");
                    System.out.print( (depth + 1) / 2 + "... ");
                }
                appender.append(s[s.length - 1]);
                System.out.print(s[s.length - 1]);
                printPNG(appender, children.getAbsolutePath(), depth + 1);
                    appender.append(")");
            }
        }

        {
            File children = directories.get(0);
            if (children.isDirectory()) {
                    System.out.print(" ");
                String name = children.getName();
                String[] s = name.split(" ");
                if (depth % 2 == 1) {
                    System.out.print((depth + 1) / 2 + ". ");
                } else {
                    System.out.print( (depth + 1) / 2 + "... ");
                }
                System.out.print(s[s.length - 1]);
            }
        }
        printPNG(appender, mainline.getAbsolutePath(), depth + 1);

    }


    static void main(String... args) throws IOException {
        StringBuilder stringBuilder = new StringBuilder();
        printPNG(stringBuilder, SRC_MAIN_RESOURCES_C6_AGAINST_EVERYTHING, 1);
        String string = stringBuilder.toString();

        Files.write(
                Paths.get("/home/orange/IdeaProjects/openingbooks/src/main/resources/generatedOpeningBooks/Black-Caro-Kann.pgn"),
                string.getBytes()
        );
    }
}
