package v3.mains;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import v3.battles.ChessDbEngine;
import v3.battles.GameAnalyzer;
import v3.battles.IUCIEngine;

import java.util.Collections;
import java.util.List;

public class AllOpeningsProber {

    static void main(String[] args) throws Exception {

        IUCIEngine engine = new ChessDbEngine();

        Board board = new Board();
        MoveList moveList = new MoveList();

        List<Move> legalMoves1 = board.legalMoves();
        Collections.shuffle(legalMoves1);
        for (Move move1 : legalMoves1) {
            try {
                board.doMove(move1, true);
                try {
                    moveList.add(move1);
                    for (Move move2 : board.legalMoves()) {
                        try {
                            board.doMove(move2, true);
                            try {
                                moveList.add(move2);
                                for (Move move3 : board.legalMoves()) {
                                    try {
                                        board.doMove(move3, true);
                                        try {
                                            moveList.add(move3);
                                            for (Move move4 : board.legalMoves()) {
                                                try {
                                                    board.doMove(move4, true);
                                                    try {
                                                        moveList.add(move4);
                                                        for (Move move5 : board.legalMoves()) {
                                                            try {
                                                                board.doMove(move5, true);
                                                                try {
                                                                    moveList.add(move5);
                                                                    for (Move move6 : board.legalMoves()) {
                                                                        try {
                                                                            board.doMove(move6, true);
                                                                            try {
                                                                                moveList.add(move6);
                                                                                GameAnalyzer.analyzeAndContinue(new MoveList(moveList), engine, 6, false);

                                                                            } finally {
                                                                                moveList.removeLast();
                                                                            }
                                                                        } finally {
                                                                            board.undoMove();
                                                                        }
                                                                    }
                                                                } finally {
                                                                    moveList.removeLast();
                                                                }
                                                            } finally {
                                                                board.undoMove();
                                                            }
                                                        }

                                                    } finally {
                                                        moveList.removeLast();
                                                    }
                                                } finally {
                                                    board.undoMove();
                                                }
                                            }
                                        } finally {
                                            moveList.removeLast();
                                        }
                                    } finally {
                                        board.undoMove();
                                    }
                                }
                            } finally {
                                moveList.removeLast();
                            }
                        } finally {
                            board.undoMove();
                        }
                    }
                } finally {
                    moveList.removeLast();
                }
            } finally {
                board.undoMove();
            }
        }


    }
}
