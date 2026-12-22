package chess.black_e4_c6;

import chess.ChessMain;
import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OpeningsFactory {

    public static class FixedPos {

        public static void fixedPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            List<String> fixedPoss = List.of(
                    "1. e4 c6 2. Bc4 d5 3. Bb3 dxe4 4. Nc3 Nf6 5. h3",
                    "1. e4 c6 2. Bc4 d5 3. exd5 cxd5 4. Bb5+ Bd7 5. Qe2 e6 6. Nf3 Nc6 7. O-O a6 8. Bxc6",
                    "1. e4 c6 2. Bc4 d5 3. exd5 cxd5 4. Bb5+ Bd7 5. a4 Nc6 6. d4",
                    "1. e4 c6 2. Nc3 d5 3. d4 dxe4 4. Bc4 Nf6 5. Nge2 Bf5 6. O-O e6 7. Ng3 Bg6 8. f3",
                    "1. e4 c6 2. Nf3 d5 3. Nc3 Bg4 4. h3 Bxf3 5. Qxf3 e6 6. d4 Nf6 7. Bg5 h6 8. Bxf6 Qxf6 9. Qxf6 gxf6 10. Bd3",
                    "1. e4 c6 2. Nf3 d5 3. e5 Bg4 4. Be2 e6 5. O-O Ne7 6. h3 Bxf3 7. Bxf3",
                    "1. e4 c6 2. Nf3 d5 3. exd5 cxd5 4. c3 Nf6 5. Qb3 Qc7 6. Bb5+",
                    "1. e4 c6 2. Nf3 d5 3. exd5 cxd5 4. d4 Nc6 5. Bb5 Qa5+ 6. Nc3 Bg4 7. Bxc6+ bxc6 8. h3 Bxf3 9. Qxf3",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Bd3 Qxd4 6. f3 Nd7 7. Qe2",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Ng5 e6 6. N1f3 h6 7. Nh3 Nd7 8. Bd3",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. f3 Nf6 6. Nxf6+ exf6 7. c3 Bd6 8. Bd3 Bxd3 9. Qxd3 O-O 10. Ne2",
                    "1. e4 c6 2. d4 d5 3. Nd2 dxe4 4. Nxe4 Bf5 5. Ng5 e6 6. N1f3 h6 7. Nxf7 Kxf7 8. Ne5+ Ke8 9. g4",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. Nc3 Nc6 5. Nf3 Bg4 6. Be3 cxd4 7. Bxd4 a6 8. Be2",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. Nf3 cxd4 5. Nxd4 Nc6 6. Nc3 e6 7. Bb5 Qc7 8. O-O",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. c3 Nc6 5. Bb5 Qa5 6. Bxc6+ bxc6 7. dxc5 Qxc5 8. Be3 Qb5 9. b4",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. c3 Nc6 5. Bb5 Qa5 6. Qd3",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. dxc5 e6 5. c4 Bxc5 6. cxd5 exd5 7. Nc3 Ne7 8. Bg5"
            );

            for (String fixedPos : fixedPoss) {

                MoveList list = new MoveList();
                list.loadFromSan(fixedPos);
                Board board = new Board();
                for (Move move : list) {
                    board.doMove(move, true);
                }

//                chessMain.check(list, Runner.DIRECTORY, submovesThreshold, " (" + submovesThreshold + ")");
            }
        }

    }

    public static class Black {

        public static void getC6AgainstE4(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            board.doMove(new Move(Square.E2, Square.E4));
            board.doMove(new Move(Square.C7, Square.C6));

            List<Move> moves = new ArrayList<>(board.legalMoves());
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(new Move(Square.E2, Square.E4));
                moveList.add(new Move(Square.C7, Square.C6));
                moveList.add(move);
//                chessMain.check(moveList, Runner.DIRECTORY, submovesThreshold, " (" + submovesThreshold + ") (" + (moves.indexOf(move) + 1) + "/" + moves.size() + ")");
            }
        }

    }

}
