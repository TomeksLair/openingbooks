package chess.gnoj.gnoj;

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


    public static class White {



        public static void fixedPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

// Load a game sequence from a string
            MoveList list = new MoveList();
            list.loadFromSan("1. d4 d5 2. c4 dxc4 3. e4 b5 4. a4 c6 5. Nc3 a6 6. axb5 cxb5 7. Nxb5 Bb7 8. Nc3 Qc8");


// Apply all moves to a board
            Board board = new Board();
            for (Move move : list) {
                board.doMove(move, true);
            }

        }

        public static void queenPawnOpening(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            Board board = new Board();
            Move d4 = new Move(Square.D2, Square.D4);
            board.doMove(d4);

            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            moves.add(0, new Move(Square.G8, Square.F6));
            moves.add(1, new Move(Square.D7, Square.D5));
            moves.add(2, new Move(Square.E7, Square.E6));
            moves.add(3, new Move(Square.F7, Square.F5));
            moves.add(4, new Move(Square.D7, Square.D6));
            moves.add(5, new Move(Square.G7, Square.G6));
            moves.add(6, new Move(Square.C7, Square.C5));
            moves.add(7, new Move(Square.B8, Square.C6));
            moves.add(8, new Move(Square.C7, Square.C6));
            moves.add(9, new Move(Square.B7, Square.B6));
            moves.add(10, new Move(Square.B7, Square.B5));
            moves.add(11, new Move(Square.A7, Square.A6));

            moves = moves.stream().distinct().toList();

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(d4);
                moveList.add(move);
//                chessMain.check(moveList, Config.SRC_MAIN_RESOURCES_QUEENS_PAWN_OPENING, submovesThreshold, " ");
            }

        }

        static void albinCountergambit(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();
            moveList.add(new Move(Square.D2, Square.D4));
            moveList.add(new Move(Square.D7, Square.D5));
            moveList.add(new Move(Square.C2, Square.C4));
            moveList.add(new Move(Square.E7, Square.E5));
//            chessMain.check(moveList, Config.SRC_MAIN_RESOURCES_QUEENS_PAWN_OPENING, submovesThreshold, " ");
        }

        static void englundCountergambit(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();
            moveList.add(new Move(Square.D2, Square.D4));
            moveList.add(new Move(Square.E7, Square.E5));
        }

        static void traxler(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();

            moveList.add(new Move(Square.E2, Square.E4));
            moveList.add(new Move(Square.E7, Square.E5));

            moveList.add(new Move(Square.G1, Square.F3));
            moveList.add(new Move(Square.B8, Square.C6));

            moveList.add(new Move(Square.F1, Square.C4));
            moveList.add(new Move(Square.G8, Square.F6));

            moveList.add(new Move(Square.F3, Square.G5));
            moveList.add(new Move(Square.F8, Square.C5));

        }

        static void traxlerKnightSacrifice(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();

            moveList.add(new Move(Square.E2, Square.E4));
            moveList.add(new Move(Square.E7, Square.E5));

            moveList.add(new Move(Square.G1, Square.F3));
            moveList.add(new Move(Square.B8, Square.C6));

            moveList.add(new Move(Square.F1, Square.C4));
            moveList.add(new Move(Square.G8, Square.F6));

            moveList.add(new Move(Square.F3, Square.G5));
            moveList.add(new Move(Square.F8, Square.C5));

            moveList.add(new Move(Square.G5, Square.F7));

            Board board = new Board();
            for (Move move : moveList) {
                board.doMove(move);
            }

            List<Move> nextBlackMoves = board.legalMoves();
            Collections.shuffle(nextBlackMoves);

            for (Move move : nextBlackMoves) {
                moveList.add(move);
                moveList.removeLast();
            }
        }
    }

    public static class FixedPos {

        public static void fixedPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            fixedPosC6againstEverything(chessMain, submovesThreshold);
            fixedBlackPosStartingPos(chessMain, submovesThreshold);
        }

        private static void fixedPosC6againstEverything(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            List<String> fixedPoss = List.of(
                    "1. e4 c6 2. Nf3 d5 3. Nc3 Bg4 4. h3 Bxf3 5. Qxf3 e6 6. d4 Nf6 7. Bg5 h6 8. Bxf6 Qxf6 9. Qxf6 gxf6 10. Bd3",
                    "1. e4 c6 2. Nc3 d5 3. d4 dxe4 4. Bc4 Nf6 5. Nge2 Bf5 6. O-O e6 7. Ng3 Bg6 8. f3",
                    "1. e4 c6 2. Nf3 d5 3. exd5 cxd5 4. d4 Nc6 5. Bb5 Qa5+ 6. Nc3 Bg4 7. Bxc6+ bxc6 8. h3 Bxf3 9. Qxf3",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. f3 Nf6 6. Nxf6+ exf6 7. c3 Bd6 8. Bd3 Bxd3 9. Qxd3 O-O 10. Ne2",
                    "1. e4 c6 2. Bc4 d5 3. exd5 cxd5 4. Bb5+ Bd7 5. a4 Nc6 6. d4",
                    "1. e4 c6 2. Bc4 d5 3. exd5 cxd5 4. Bb5+ Bd7 5. Qe2 e6 6. Nf3 Nc6 7. O-O a6 8. Bxc6",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Bd3 Qxd4 6. f3 Nd7 7. Qe2",
                    "1. e4 c6 2. Bc4 d5 3. Bb3 dxe4 4. Nc3 Nf6 5. h3",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. dxc5 e6 5. c4 Bxc5 6. cxd5 exd5 7. Nc3 Ne7 8. Bg5",
                    "1. e4 c6 2. d4 d5 3. Nd2 dxe4 4. Nxe4 Bf5 5. Ng5 e6 6. N1f3 h6 7. Nxf7 Kxf7 8. Ne5+ Ke8 9. g4",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. Nc3 Nc6 5. Nf3 Bg4 6. Be3 cxd4 7. Bxd4 a6 8. Be2",
                    "1. e4 c6 2. d4 d5 3. e5 c5 4. Nf3 cxd4 5. Nxd4 Nc6 6. Nc3 e6 7. Bb5 Qc7 8. O-O",
                    "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Bf5 5. Ng5 e6 6. N1f3 h6 7. Nh3 Nd7 8. Bd3",
                    "1. e4 c6 2. Nf3 d5 3. e5 Bg4 4. Be2 e6 5. O-O Ne7 6. h3 Bxf3 7. Bxf3"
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

        private static void fixedBlackPosStartingPos(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            List<String> fixedPoss = List.of(
                    "1. d4 Nf6 2. e3 b6 3. Bd3 Bb7 4. Nf3 d5 5. O-O e6 6. b3 Bd6 7. Bb2 O-O 8. c4",
                    "1. d4 Nf6 2. c4 e6 3. d5 Bb4+ 4. Bd2 a5 5. Bxb4",
                    "1. d4 Nf6 2. Nc3 d5 3. Nf3 e6 4. Bf4 Bb4 5. a3 Bxc3+ 6. bxc3 O-O 7. e3 c5 8. Be2",
                    "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. a3 Bxc3+ 5. bxc3 c5 6. Bg5 Nc6 7. Nf3",
                    "1. d4 Nf6 2. c4 e6 3. Nc3 Bb4 4. Bg5 c5 5. d5 d6 6. Nf3 h6 7. Bh4 g5 8. Bg3"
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

    public static class Black {


        public static void startingPos(ChessMain chessMain, long submovesThreshold, boolean withoutE4) throws IOException, InterruptedException {

            Board board = new Board();
            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            moves.add(0, new Move(Square.E2, Square.E4));
            moves.add(1, new Move(Square.D2, Square.D4));
            moves.add(2, new Move(Square.G1, Square.F3));
            moves.add(3, new Move(Square.C2, Square.C4));
            moves.add(4, new Move(Square.G2, Square.G3));
            moves.add(5, new Move(Square.B2, Square.B3));
            moves.add(6, new Move(Square.F2, Square.F4));
            moves.add(7, new Move(Square.B1, Square.C3));
            moves.add(8, new Move(Square.B2, Square.B4));
            moves.add(9, new Move(Square.B2, Square.B3));
            moves.add(10, new Move(Square.A2, Square.A3));
            moves.add(11, new Move(Square.D2, Square.D3));

            moves = moves.stream().distinct().toList();

            if (withoutE4) {
                moves = moves.subList(1, moves.size());
            }
            for (Move move : moves) {
                if (!board.isMoveLegal(move, true)) {
                    System.exit(100);
                }
            }

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(move);
            }
        }

        public static void getC6AgainstE4(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            board.doMove(new Move(Square.E2, Square.E4));
            board.doMove(new Move(Square.C7, Square.C6));

            List<Move> moves = new ArrayList<>(board.legalMoves());
            Collections.shuffle(moves);

            moves.add(0, new Move(Square.D2, Square.D4));
            moves.add(1, new Move(Square.B1, Square.C3));
            moves.add(2, new Move(Square.G1, Square.F3));
            moves.add(3, new Move(Square.C2, Square.C4));
            moves.add(4, new Move(Square.D2, Square.D3));
            moves.add(5, new Move(Square.G1, Square.E2));
            moves.add(6, new Move(Square.F2, Square.F4));
            moves.add(7, new Move(Square.B2, Square.B3));
            moves.add(8, new Move(Square.C2, Square.C3));
            moves.add(9, new Move(Square.B2, Square.B3));
            moves.add(10, new Move(Square.F1, Square.C4));
            moves.add(11, new Move(Square.G2, Square.G3));

            moves = moves.stream().distinct().toList();

            for (Move move : moves) {
                if (!board.isMoveLegal(move, true)) {
                    System.exit(110);
                }
            }

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(new Move(Square.E2, Square.E4));
                moveList.add(new Move(Square.C7, Square.C6));
                moveList.add(move);
            }
        }

        public static void acceleratedDragon(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();

            Move e4 = new Move(Square.E2, Square.E4);
            Move c5 = new Move(Square.C7, Square.C5);

            Move nf3 = new Move(Square.G1, Square.F3);
            Move nc6 = new Move(Square.B8, Square.C6);

            Move d4 = new Move(Square.D2, Square.D4);
            Move cxd4 = new Move(Square.C5, Square.D4);

            Move nxd4 = new Move(Square.F3, Square.D4);
            Move g6 = new Move(Square.G7, Square.G6);

            board.doMove(e4);
            board.doMove(c5);

            board.doMove(nf3);
            board.doMove(nc6);

            board.doMove(d4);
            board.doMove(cxd4);

            board.doMove(nxd4);
            board.doMove(g6);

            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(e4);
                moveList.add(c5);

                moveList.add(nf3);
                moveList.add(nc6);

                moveList.add(d4);
                moveList.add(cxd4);

                moveList.add(nxd4);
                moveList.add(g6);

                moveList.add(move);
            }
        }

        public static void sicilian(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            board.doMove(new Move(Square.E2, Square.E4));
            board.doMove(new Move(Square.C7, Square.C5));

            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(new Move(Square.E2, Square.E4));
                moveList.add(new Move(Square.C7, Square.C5));
                moveList.add(move);
            }
        }

        public static void modernSicilian(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            board.doMove(new Move(Square.E2, Square.E4));
            board.doMove(new Move(Square.C7, Square.C5));
            Move nf3 = new Move(Square.G1, Square.F3);
            Move d6 = new Move(Square.D7, Square.D6);

            board.doMove(nf3);
            board.doMove(d6);
            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(new Move(Square.E2, Square.E4));
                moveList.add(new Move(Square.C7, Square.C5));
                moveList.add(nf3);
                moveList.add(d6);
                moveList.add(move);
            }
        }

        public static void hyperAcceleratedDragon(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {

            Board board = new Board();
            Move e4 = new Move(Square.E2, Square.E4);
            Move c5 = new Move(Square.C7, Square.C5);
            Move nf3 = new Move(Square.G1, Square.F3);
            Move g6 = new Move(Square.G7, Square.G6);

            board.doMove(e4);
            board.doMove(c5);
            board.doMove(nf3);
            board.doMove(g6);

            List<Move> moves = board.legalMoves();
            Collections.shuffle(moves);

            for (Move move : moves) {
                MoveList moveList = new MoveList();
                moveList.add(e4);
                moveList.add(c5);
                moveList.add(nf3);
                moveList.add(g6);
                moveList.add(move);
            }
        }

        static void traxlerKnightSacrifice(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();

            moveList.add(new Move(Square.E2, Square.E4));
            moveList.add(new Move(Square.E7, Square.E5));

            moveList.add(new Move(Square.G1, Square.F3));
            moveList.add(new Move(Square.B8, Square.C6));

            moveList.add(new Move(Square.F1, Square.C4));
            moveList.add(new Move(Square.G8, Square.F6));

            moveList.add(new Move(Square.F3, Square.G5));
            moveList.add(new Move(Square.F8, Square.C5));

            moveList.add(new Move(Square.G5, Square.F7));


        }

        static void traxlerBishopSacrifice(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();

            moveList.add(new Move(Square.E2, Square.E4));
            moveList.add(new Move(Square.E7, Square.E5));

            moveList.add(new Move(Square.G1, Square.F3));
            moveList.add(new Move(Square.B8, Square.C6));

            moveList.add(new Move(Square.F1, Square.C4));
            moveList.add(new Move(Square.G8, Square.F6));

            moveList.add(new Move(Square.F3, Square.G5));
            moveList.add(new Move(Square.F8, Square.C5));

            moveList.add(new Move(Square.G5, Square.F7));

        }

        public static void slav(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();
            moveList.add(new Move(Square.D2, Square.D4));
            moveList.add(new Move(Square.D7, Square.D5));
            moveList.add(new Move(Square.C2, Square.C4));
            moveList.add(new Move(Square.C7, Square.C6));

            Board board = new Board();
            for (Move move : moveList) {
                board.doMove(move);
            }

            List<Move> nextWhiteMoves = board.legalMoves();
            Collections.shuffle(nextWhiteMoves);

            for (Move move : nextWhiteMoves) {
                moveList.add(move);
                moveList.removeLast();
            }
        }

        public static void french(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            MoveList moveList = new MoveList();
            moveList.add(new Move(Square.D2, Square.D4));
            moveList.add(new Move(Square.E7, Square.E6));

            Board board = new Board();
            for (Move move : moveList) {
                board.doMove(move);
            }

            List<Move> nextWhiteMoves = board.legalMoves();
            Collections.shuffle(nextWhiteMoves);

            for (Move move : nextWhiteMoves) {
                moveList.add(move);
                moveList.removeLast();
            }
        }

        public static void e6AgainstEverything(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            Board board = new Board();
            List<Move> firstWhiteMoves = board.legalMoves();
            for (Move firstWhiteMove : firstWhiteMoves) {
                board.doMove(firstWhiteMove);

                Move e6 = new Move(Square.E7, Square.E6);
                board.doMove(e6, true);

                List<Move> secondWhiteMoves = board.legalMoves();

                for (Move secondWhiteMove : secondWhiteMoves) {
                    MoveList moveList = new MoveList();
                    moveList.add(firstWhiteMove);
                    moveList.add(e6);
                    moveList.add(secondWhiteMove);



                }

                board.undoMove();
                board.undoMove();
            }


        }

        public static void c6AgainstEverything(ChessMain chessMain, long submovesThreshold) throws IOException, InterruptedException {
            Board board = new Board();
            List<Move> firstWhiteMoves = board.legalMoves();
            for (Move firstWhiteMove : firstWhiteMoves) {
                board.doMove(firstWhiteMove);

                Move c6 = new Move(Square.C7, Square.C6);
                board.doMove(c6, true);

                List<Move> secondWhiteMoves = board.legalMoves();

                for (Move secondWhiteMove : secondWhiteMoves) {
                    MoveList moveList = new MoveList();
                    moveList.add(firstWhiteMove);
                    moveList.add(c6);
                    moveList.add(secondWhiteMove);



                }

                board.undoMove();
                board.undoMove();
            }


        }
    }

}
