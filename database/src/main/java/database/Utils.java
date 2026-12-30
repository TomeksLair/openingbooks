package database;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.*;

public class Utils {

    private static final Logger logger = LoggerFactory.getLogger(Utils.class);

    private static final Random RANDOM = new Random();

    public static final Comparator<MoveNode> SCORE_THEN_UCI_MOVE_NODE_COMPARATOR = (o1, o2) ->

    {
        if (o1.score.canConvertToInt()) {
            if (o2.score.canConvertToInt()) {
                if (o2.score.asInt() != o1.score.asInt()) {
                    return o2.score.asInt() - o1.score.asInt();
                }
                int o1Stockfish = o1.stockfishCp == null ? -30000 : o1.stockfishCp;
                int o2Stockfish = o2.stockfishCp == null ? -30000 : o2.stockfishCp;
                int retVal = o2Stockfish - o1Stockfish;
                if (retVal != 0) {
                    return retVal;
                }
                return o2.uci.compareTo(o1.uci);
            } else {
                return -1;
            }
        } else {
            if (o2.score.canConvertToInt()) {
                return 1;
            } else {
                return 0;
            }
        }

    };

    public static void sleep(long a, long b) {
        try {
            Thread.sleep(a + RANDOM.nextLong(b - a));
        } catch (InterruptedException _) {
        }
    }

    public static void sleepUntil(long a, long b) {
        //1798410901048
        long now = System.currentTimeMillis();
        long until = a + RANDOM.nextLong(b - a);
        if (now < until) {
            try {
                Thread.sleep(until - now);
                logger.info("slept: " + (-now + until));
            } catch (InterruptedException _) {
            }
        } else {
            logger.info("underslept: " + (now - until));
        }
    }

    public static String getNote(MoveNode moveNode) {
        List<String> parts = new ArrayList<>();
        if (moveNode.stockfishCp != null) {
            parts.add("SF: " + moveNode.stockfishCp);
        }
        if (moveNode.whiteDrawIn != null) {
            parts.add("WDI: " + moveNode.whiteDrawIn);
        }
        if (moveNode.blackDrawIn != null) {
            parts.add("BDI: " + moveNode.blackDrawIn);
        }
        return String.join("<br />", parts);
    }

    private static void getFromDatabaseAndCreateDummyIfNotPresent(String dbFenByUI) {
        Position byFen = Database.INSTANCE.getByFen(dbFenByUI);

        if (byFen.getChessDBNode() == null) {
            ChessDBNode chessDBNodeCandidate = new ChessDBNode();
            Board board = getBoard(dbFenByUI);
            if (board.isMated()) {
                chessDBNodeCandidate.status = "checkmate";
            } else if (board.isStaleMate()) {
                chessDBNodeCandidate.status = "stalemate";
            } else {
                chessDBNodeCandidate.status = "ok";
                chessDBNodeCandidate.moves = new ArrayList<>();
                for (Move move : board.legalMoves()) {
                    MoveNode moveNode = new MoveNode();
                    moveNode.uci = move.toString();
                    moveNode.rank = 0;
                    moveNode.winrate = "50.00";
                    moveNode.note = "Utils:76";
                    moveNode.score = new TextNode("??");
                    chessDBNodeCandidate.moves.add(moveNode);
                }
            }
            byFen.setChessDBNode(chessDBNodeCandidate);
            Database.INSTANCE.saveByFen(dbFenByUI, byFen);
        }
    }

    public static boolean useEndGameTableBase(MoveList moveList) {
        return useEndGameTableBase(getBoard(getDbKeyBySan(moveList)));
    }

    public static boolean useEndGameTableBase(String dbFen) {
        return useEndGameTableBase(getBoard(dbFen));
    }

    private static boolean useEndGameTableBase(Board board) {

        int blackRooks = board.getPieceLocation(Piece.BLACK_ROOK).size();
        int blackKnights = board.getPieceLocation(Piece.BLACK_KNIGHT).size();
        int blackBishops = board.getPieceLocation(Piece.BLACK_BISHOP).size();
        int blackQueens = board.getPieceLocation(Piece.BLACK_QUEEN).size();
        int blackPawns = board.getPieceLocation(Piece.BLACK_PAWN).size();

        int whiteRooks = board.getPieceLocation(Piece.WHITE_ROOK).size();
        int whiteKnights = board.getPieceLocation(Piece.WHITE_KNIGHT).size();
        int whiteBishops = board.getPieceLocation(Piece.WHITE_BISHOP).size();
        int whiteQueens = board.getPieceLocation(Piece.WHITE_QUEEN).size();
        int whitePawns = board.getPieceLocation(Piece.WHITE_PAWN).size();

        return blackBishops + blackKnights + blackPawns + blackQueens + blackRooks +
                whiteBishops + whitePawns + whiteQueens + whiteRooks + whiteKnights <= 5;

    }

    public static String getDbKeyBySan(MoveList moveList) {
        Board board = new Board();
        String dbKey = board.getFen(false, true);

        for (Move move : moveList) {
            board.doMove(move, true);
            if (board.getHalfMoveCounter() > 0) {
                if (!dbKey.contains(" moves ")) {
                    dbKey += " moves";
                }
                dbKey += " " + move.toString();
            } else {
                dbKey = board.getFen(false, true);
            }
        }
        return dbKey;
    }

    public static String getChessDbChinaFenByUI(String fen) {
        if (!fen.contains("moves")) {
            Board board = new Board();
            board.loadFromFen(fen);
            return board.getFen(false, true);
        }
        String[] fenParts = fen.split(" moves ");
        Board board = new Board();
        board.loadFromFen(fenParts[0]);

        String[] moves = fenParts[1].split(" ");

        for (String move : moves) {
            Move foundLegalMove = board.legalMoves().stream().filter(it -> it.toString().equals(move)).findFirst().get();
            board.doMove(foundLegalMove, true);
        }

        return board.getFen(false, true);
    }


    private static void queryMyself(String universalFen) {
        logger.info(universalFen);
        try (CloseableHttpClient client = HttpClientBuilder.create().build()) {
            URIBuilder builder = new URIBuilder("https://www.chessdb.cn/cdb.php");

            builder.addParameter("action", "queryall");
            builder.addParameter("learn", "1");
            builder.addParameter("showall", "1");
            builder.addParameter("board", getChessDbChinaFenByUI(universalFen));
            builder.addParameter("json", "1");

            HttpGet request = new HttpGet(builder.build());

            HttpResponse response = client.execute(request);

            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            String backupResponse = EntityUtils.toString(response.getEntity());
            ChessDBNode chessDBNode = mapper.readValue(backupResponse, ChessDBNode.class);

            Position byFen = Database.INSTANCE.getByFen(universalFen);
            byFen.setChessDBNode(chessDBNode);
            Database.INSTANCE.saveByFen(universalFen, byFen);

        } catch (IOException | URISyntaxException e) {
            logger.error(e.getMessage(), e);
        }
    }

    public static Board getBoard(String uiFenOrDbFen) {
        if (!uiFenOrDbFen.contains("moves")) {
            Board board = new Board();
            board.loadFromFen(uiFenOrDbFen);
            return board;
        }
        String[] fenParts = uiFenOrDbFen.split(" moves ");
        Board board = new Board();
        board.loadFromFen(fenParts[0]);

        String[] moves = fenParts[1].split(" ");

        for (String move : moves) {
            Move foundLegalMove = board.legalMoves().stream().filter(it -> it.toString().equals(move)).findFirst().get();
            board.doMove(foundLegalMove, true);
        }

        return board;
    }

    public static String getDbFenByUI(String fen) {
        if (!fen.contains("moves")) {
            Board board = new Board();
            board.loadFromFen(fen);
            return board.getFen(false, true);
        }
        String[] fenParts = fen.split(" moves ");
        Board board = new Board();
        board.loadFromFen(fenParts[0]);

        return board.getFen(false, true) + " moves " + fenParts[1];
    }

    public static Position getFromDB(MoveList moveList,
                                     boolean getFromChessDbCnIfEmpty,
                                     boolean retryGetFromChessDbCnIfEmpty,
                                     boolean createDummyIfNotExist) {
        String dbFen = Utils.getDbKeyBySan(moveList);
        Position byFen = Database.INSTANCE.getByFen(dbFen);
        if (byFen.getChessDBNode() == null && getFromChessDbCnIfEmpty) {
            queryMyself(dbFen);
            ManualCpUpdater.INSTANCE.run(dbFen);
            MoveList backup = new MoveList(moveList);
            while (!backup.isEmpty()) {
                backup.removeLast();
                dbFen = Utils.getDbKeyBySan(backup);
                ManualCpUpdater.INSTANCE.run(dbFen);
            }
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        if (byFen.getChessDBNode() != null && retryGetFromChessDbCnIfEmpty &&
                byFen.getChessDBNode().status.equals("ok") && byFen.getChessDBNode().moves.stream().filter(move -> move.score.canConvertToInt()).toList().isEmpty()) {
            queryMyself(dbFen);
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        if (byFen.getChessDBNode() == null && createDummyIfNotExist) {
            getFromDatabaseAndCreateDummyIfNotPresent(dbFen);
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        return byFen;
    }

    public static Position getFromDB(String dbFen,
                                     boolean getFromChessDbCnIfEmpty,
                                     boolean retryGetFromChessDbCnIfEmpty,
                                     boolean createDummyIfNotExist) {
        Position byFen = Database.INSTANCE.getByFen(dbFen);
        if (byFen.getChessDBNode() == null && getFromChessDbCnIfEmpty) {
            queryMyself(dbFen);
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        if (byFen.getChessDBNode() != null && retryGetFromChessDbCnIfEmpty &&
                byFen.getChessDBNode().status.equals("ok") && byFen.getChessDBNode().moves.stream().filter(move -> move.score.canConvertToInt()).toList().isEmpty()) {
            queryMyself(dbFen);
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        if (byFen.getChessDBNode() == null && createDummyIfNotExist) {
            getFromDatabaseAndCreateDummyIfNotPresent(dbFen);
            byFen = Database.INSTANCE.getByFen(dbFen);
        }
        return byFen;
    }


    public static List<String> hardcodes(String san) {
        return switch (san.trim()) {
            case "" -> Collections.singletonList("d2d4");
            case "1. d4" -> Collections.singletonList("g8f6");
            case "1. d4 d5", "1. d4 Nf6" -> Collections.singletonList("c2c4");
            case "1. d4 Nf6 2. c4 e6" -> List.of("b1c3", "g2g3", "g1f3");
            case "1. e4" -> List.of("c7c6", "c7c5");
            case "1. d4 d5 2. c4 dxc4" -> Collections.singletonList("e2e4");
            case "1. e4 c6 2. d4 d5 3. e5" -> Collections.singletonList("c6c5");
            case "1. d4 d5 2. c4 e6" -> Collections.singletonList("b1c3");
            case "1. d4 g6 2. e4 Bg7" -> List.of("g1f3");
            default -> Collections.emptyList();
        };
    }
}
