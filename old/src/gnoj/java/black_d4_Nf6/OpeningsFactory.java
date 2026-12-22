package chess.black_d4_Nf6;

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

    public static class Black {

        public static void getNf6againstD4(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            Move d4 = new Move(Square.D2, Square.D4);
            Move nf6 = new Move(Square.G8, Square.F6);
            board.doMove(d4, true);
            board.doMove(nf6, true);

            List<Move> moves = new ArrayList<>(board.legalMoves());
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(d4);
                moveList.add(nf6);
                moveList.add(move);
            }
        }

        public static void getAcceleratedLondonSystem(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            Move d4 = new Move(Square.D2, Square.D4);
            Move nf6 = new Move(Square.G8, Square.F6);
            Move bf4 = new Move(Square.C1, Square.F4);
            board.doMove(d4, true);
            board.doMove(nf6, true);
            board.doMove(bf4, true);

            MoveList moveList = new MoveList();
            moveList.add(d4);
            moveList.add(nf6);
            moveList.add(bf4);
        }

        public static void getQueensPawnGameLondonSystem(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            Move d4 = new Move(Square.D2, Square.D4);
            Move nf6 = new Move(Square.G8, Square.F6);
            Move nf3 = new Move(Square.G1, Square.F3);

            MoveList moveList = new MoveList();
            moveList.add(d4);
            moveList.add(nf6);
            moveList.add(nf3);

            for(Move move: moveList) {
                board.doMove(move, true);
            }

        }

    }

    public static class FixedPos {

        public static void fixedPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            List<String> fixedPoss = List.of(
                    "1. d4 Nf6 2. Bf4 g6 3. e3 Bg7 4. c3 O-O 5. Nf3 d6 6. h4 Qe8 7. h5",
                    "1. d4 Nf6 2. Nc3 d5 3. Nf3 e6 4. Bf4 Bb4 5. a3 Bxc3+ 6. bxc3 O-O 7. e3 c5 8. Be2",
                    "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. Bg5 c5 5. d5 d6 6. Nf3 h6 7. Bh4 g5 8. Bg3",
                    "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. a3 Bxc3+ 5. bxc3 c5 6. Bg5 Nc6 7. Nf3",
                    "1. d4 Nf6 2. c4 e6 3. d5 Bb4+ 4. Bd2 a5 5. Bxb4",
                    "1. d4 Nf6 2. e3 b6 3. Bd3 Bb7 4. Nf3 d5 5. O-O e6 6. b3 Bd6 7. Bb2 O-O 8. c4"
            );

            for (String fixedPos : fixedPoss) {

                MoveList list = new MoveList();
                list.loadFromSan(fixedPos);
                Board board = new Board();
                for (Move move : list) {
                    board.doMove(move, true);
                }

            }
        }

    }


}
