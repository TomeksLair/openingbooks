import com.fasterxml.jackson.databind.node.TextNode;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

import java.util.ArrayList;
import java.util.List;

public class Utils {

    public static String getNote(MoveNode moveNode) {
        List<String> parts = new ArrayList<>();
        if (moveNode.stockfishCp != null) {
            parts.add("SF: " + moveNode.stockfishCp);
        }
        if (moveNode.maiaCp != null) {
            parts.add("MAIA: " + moveNode.maiaCp);
        }
        if (moveNode.whiteDrawIn != null) {
            parts.add("WDI: " + moveNode.whiteDrawIn);
        }
        if (moveNode.blackDrawIn != null) {
            parts.add("BDI: " + moveNode.blackDrawIn);
        }
        return String.join("<br />", parts);
    }

    public static void createDummyIfNotPresent(String dbFenByUI) {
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

    public static void createDummyIfNotPresent(MoveList moveList) {
        String dbFen = Utils.getDbKeyBySan(moveList);
        createDummyIfNotPresent(dbFen);
    }

}
