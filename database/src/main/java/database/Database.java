package database;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.sql.DriverManager;

public class Database {

    private static final Logger logger = LoggerFactory.getLogger(Database.class);

    private final String databaseDirectory;

    public static Database INSTANCE = new Database(switch (System.getenv("COMPUTERNAME")) {
        case "DESKTOP-7EO4934" -> "c:\\Users\\User\\IdeaProjects\\database\\";
        case "DESKTOP-34MSTI6" -> "c:\\Users\\Pro\\IdeaProjects\\database\\";
        case "DESKTOP-VJ2NA43" -> "c:\\Users\\User\\IdeaProjects\\database\\";
        default -> throw new IllegalStateException("Unexpected value: " + System.getenv("COMPUTERNAME"));
    });

    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    private Database(String databaseDirectory) {
        this.databaseDirectory = databaseDirectory;
    }

    public Position getByFen(String fen) {
        String filename = getSQLiteFileByFen(fen);
        File file = new File(filename);
        if (!file.exists()) {
            return new Position();
        }
        var sql = "SELECT cachedValue FROM positions WHERE stockfishFen = '" + fen + "';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + filename);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return mapper.readValue(rs.getString("cachedValue"), new TypeReference<>() {
                });
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);

        }
        return new Position();
    }

    public void saveByFen(String fen, Position position) {
        String returnCandidate = getSQLiteFileByFen(fen);
        File file = new File(returnCandidate);
        if (!file.exists()) {
            var ddl = "CREATE TABLE IF NOT EXISTS positions ("
                    + "	stockfishFen VARCHAR PRIMARY KEY,"
                    + "	cachedValue text NOT NULL);";

            try (var conn = DriverManager.getConnection("jdbc:sqlite:" + returnCandidate);
                 var stmt = conn.createStatement()) {
                stmt.execute(ddl);
                logger.info(ddl);
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }

        var sql = "INSERT INTO positions(stockfishFen,cachedValue) VALUES(':stockfishFen',':cachedValue') ON CONFLICT (stockfishFen) DO UPDATE SET cachedValue = ':cachedValue';";
        try (var conn = DriverManager.getConnection("jdbc:sqlite:" + getSQLiteFileByFen(fen));
             var pstmt = conn.createStatement()) {


            String replaced = sql.replaceAll(":stockfishFen", fen).replaceAll(":cachedValue", mapper.writeValueAsString(position));
            pstmt.execute(replaced);

            logger.debug(replaced);
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }


    }

    private String getSQLiteFileByFen(String fen) {
        String depth0 = databaseDirectory + fen.split("[/ ]")[0];
        if (new File(depth0).exists() && new File(depth0).isDirectory()) {
            String depth1 = databaseDirectory +
                    fen.split("[/ ]")[0] + File.separator +
                    fen.split("[/ ]")[1];
            if (new File(depth1).exists() && new File(depth1).isDirectory()) {
                return (databaseDirectory +
                        fen.split("[/ ]")[0] + File.separator +
                        fen.split("[/ ]")[1] + File.separator +
                        fen.split("[/ ]")[2] + ".sqlite").toLowerCase();
            }
            return (databaseDirectory + fen.split("[/ ]")[0] + File.separator +
                    fen.split("[/ ]")[1] + ".sqlite").toLowerCase();
        }
        return (depth0 + ".sqlite").toLowerCase();
    }

}
