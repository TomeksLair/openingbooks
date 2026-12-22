package v3.battles;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import database.ManualCpUpdater;
import database.Position;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static database.Utils.*;

public class GameAnalyzer {

    private static final Logger logger = LoggerFactory.getLogger(GameAnalyzer.class);


    static void main() throws Exception {
        List<String> carlsenVersusCaruana =
                List.of(
                        "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Nd7 5. Ng5 Ngf6 6. Bd3 e6 7. N1f3 h6 8. Nxe6 Qe7 9. O-O fxe6 10. Bg6+ Kd8 11. Bf4 b5 12. a4 Bb7 13. Re1 Nd5 14. Bg3 Kc8 15. axb5 cxb5 16. Qd3 Bc6 17. Bf5 exf5 18. Rxe7 Bxe7 19. c4 "
                );

        IUCIEngine stockfishEngine = StockfishEngine.getChessifyStockfishEngine();

        for (String san : carlsenVersusCaruana.reversed()) {
            MoveList tmp = new MoveList();
            tmp.loadFromSan(san);
            analyzeAndContinue(tmp, stockfishEngine, Integer.MAX_VALUE, true);
        }
    }

    public static void analyzeAndContinue(MoveList moveList, IUCIEngine iuciEngine, int maxDepth, boolean _continue) throws Exception {
        MoveList game = new MoveList();
        Board board = new Board();

        boolean queryChessDbCn = true;
        boolean _break = false;

        while (!board.isDraw() && !board.isMated() && game.size() <= maxDepth && !_break) {

            logger.info("{} moves {}", (new Board()).getFen(false, true), String.join(" ", game.stream().map(Move::toString).toList()));

            Position fromDB = getFromDB(getDbKeyBySan(game), queryChessDbCn || useEndGameTableBase(game), false, true);
            if (fromDB.getChessDBNode() != null && fromDB.getChessDBNode().status.equals("ok") &&
                    fromDB.getChessDBNode().moves.stream().noneMatch(it -> it.score.canConvertToInt())
            ) {
                queryChessDbCn = false;
            }

            EngineNode bestMove = iuciEngine.getBestMove(game, 0, true);
            Move move;
            if (moveList.isEmpty()) {
                move = board.legalMoves().stream().filter(it -> it.toString().equals(bestMove.getBestMove().getUci())).findFirst().get();
                if (!_continue) {
                    _break = true;
                }
            } else {
                move = moveList.removeFirst();
            }
            board.doMove(move, true);
            game.add(move);
        }

        ManualCpUpdater.INSTANCE.run(getDbKeyBySan(game));
        while (!game.isEmpty()) {
            game.removeLast();
            ManualCpUpdater.INSTANCE.run(getDbKeyBySan(game));
        }

    }

}
