package v2;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Database {

    private static final Logger logger = LoggerFactory.getLogger(Database.class);

    public static final String DATABASE_DIRECTORY = "C:\\Users\\Pro\\IdeaProjects\\database\\";

    public static Database INSTANCE = new Database();

    public static long SAVE_COUNT = 0;

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public Position getByFen(String fen) {
        File file = new File(
                getFileByFen(fen));
        try {
            Map<String, Position> map = mapper.readValue(file, new TypeReference<>() {
            });
            return map.getOrDefault(fen, new Position());
        } catch (Exception ignored) {
            return new Position();
        }
    }

    public void saveByFen(String fen, Position position) {
        SAVE_COUNT++;
        try {
            File subdir = new File(getPathByFen(fen));
            if (!subdir.exists()) {
                subdir.mkdirs();
            }
            File file = new File(
                    getFileByFen(fen));

            Map<String, Position> newFile = file.exists() ?
                    mapper.readValue(file, new TypeReference<>() {
                    })
                    :
                    new HashMap<>();

            newFile.put(fen, position);


            mapper.writeValue(file, new TreeMap<>(newFile));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String getFileByFen(String fen) {
        return (DATABASE_DIRECTORY +
                fen.split("[/ ]")[0] + File.separator +
                fen.split("[/ ]")[1] + File.separator +
                fen.split("[/ ]")[2] + File.separator +
                fen.split("[/ ]")[3] + File.separator +
                fen.split("[/ ]")[4] + File.separator +
                fen.split("[/ ]")[5] + File.separator +
                fen.split("[/ ]")[6] + File.separator +
                fen.split("[/ ]")[7] + File.separator +
                fen.substring(fen.indexOf(' ') + 1) + ".json").toLowerCase();
    }

    private static String getPathByFen(String fen) {
        return (DATABASE_DIRECTORY +
                fen.split("[/ ]")[0] + File.separator +
                fen.split("[/ ]")[1] + File.separator +
                fen.split("[/ ]")[2] + File.separator +
                fen.split("[/ ]")[3] + File.separator +
                fen.split("[/ ]")[4] + File.separator +
                fen.split("[/ ]")[5] + File.separator +
                fen.split("[/ ]")[6] + File.separator +
                fen.split("[/ ]")[7] + File.separator).toLowerCase();
    }

}
