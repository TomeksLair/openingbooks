import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class GameAnalyzer {

    private static final Logger logger = LoggerFactory.getLogger(GameAnalyzer.class);


    static void main() throws Exception {
        List<String> carlsenVersusCaruana =
                List.of(
                        "1. e4 c6 2. d4 d5 3. Nc3 dxe4 4. Nxe4 Nd7 5. Ng5 Ngf6 6. Bd3 e6 7. N1f3 h6 8. Nxe6 Qe7 9. O-O fxe6 10. Bg6+ Kd8 11. Bf4 b5 12. a4 Bb7 13. Re1 Nd5 14. Bg3 Kc8 15. axb5 cxb5 16. Qd3 Bc6 17. Bf5 exf5 18. Rxe7 Bxe7 19. c4 ",
                        "1. d4 Nf6 2. Nf3 d5 3. Bf4 c5 4. e3 e6 5. c3 Bd6 6. Bb5+ Nc6 7. Bxc6+ bxc6 8. Bxd6 Qxd6 9. Qa4 O-O 10. O-O cxd4 11. cxd4 c5 12. Rc1 c4 13. b3 Bd7 14. Qa5 cxb3 15. axb3 Rfb8 16. Nbd2 Rb5 17. Qc7 Ne8 18. Qxd6 Nxd6 19. Ne5 Be8 20. Nd3 a5 21. f3 Rb7 22. Ra2 Rba7 23. Kf2 a4 24. Rca1 Nc8 25. h4 Kf8 26. g4 axb3 27. Rxa7 Rxa7 28. Rxa7 Nxa7 29. Nxb3 Nb5 30. Nbc5 Ke7 31. Nf4 h6 32. g5 hxg5 33. hxg5 Nc7 34. Nh5 Kf8 35. Nf4 Ke7 36. Nh5 Kf8 37. Nf4",
                        "1. e4 c6 2. Bc4 d5 3. exd5 cxd5 4. Bb3 Nf6 5. d3 Nc6 6. Bg5 h6 7. Bh4 g5 8. Bg3 Bg7 9. Nf3 O-O 10. Nc3 g4 11. Nh4 a6 12. h3 gxh3 13. Rxh3 Bxh3 14. gxh3 b5 15. Qf3 Nd4 16. Qe3 Nxb3 17. axb3 d4 18. Qf3 dxc3 19. bxc3 a5 20. b4 axb4 21. Rxa8 Qxa8 22. Qxa8 Rxa8 23. cxb4 Nh5 24. Bc7 Bc3+ 25. Kd1 Bxb4 26. Nf5 Kh7 27. Nd4 Bc5 28. Nxb5 Bxf2 29. h4 Bxh4 30. Nd4 Ra1+ 31. Kd2 Be1+ 32. Ke2 Ng3+ 33. Kf3 Ra4 34. Bxg3 Bxg3 35. Nf5 Bd6 36. Nxd6 exd6 37. c4 Ra3 38. Ke4 Kg6 39. d4 Kf6 40. Kd5 Ke7 41. c5 dxc5 42. dxc5 Kd8 43. c6 Kc8 44. Kd6 Re3 ",
                        "1. d4 Nf6 2. c4 g6 3. Nc3 Bg7 4. e4 d6 5. Nf3 Nbd7 6. Be2 O-O 7. Qc2 b6 8. Be3 c5 9. d5 Re8 10. Rd1 Bb7 11. O-O Nf8 12. a4 e6 13. e5 dxe5 14. Nxe5 Qb8 15. Bf4 exd5 16. cxd5 N6d7 17. Nc6 Qxf4 18. g3 Qf6 19. Nb5 Bxc6 20. dxc6 Qxc6 21. Qd3 Ne5 22. Qb3 Ne6 23. f4 Nd7 24. Bf3 Qc7",
                        "1. d4 d5 2. c4 dxc4 3. e4 e6 4. Nc3 b6 5. Bxc4 Bb7 6. Nf3 h6 7. Be3 Nf6 8. Qc2 Be7 9. O-O-O O-O 10. e5 Nd5 11. Bxd5 Bxd5 12. Nxd5 Qxd5 13. Qb3 Qxb3 14. axb3 Nc6 15. d5 exd5 16. Rxd5 Na5 17. Rd7 Nxb3+ 18. Kc2 Bc5 19. Kxb3 Bxe3 20. fxe3 c5 21. Rhd1 a5 22. R7d6 a4+ 23. Ka3 Ra6 24. R1d5 Rb8 25. Rxc5 bxc5 26. Rxa6 Rb3+ 27. Kxa4 Rxe3 28. Ra8+ Kh7 29. Kb5 Re2 30. Kxc5 Rxb2 31. g3 Rb3 32. Nd4 Rc3+ 33. Kd5 Rd3 34. Ra7 f5 35. exf6");

        Utils.createDummyIfNotPresent(new MoveList());
        StockfishEngine.getChessifyStockfishEngine().warmup();

        for (String san : carlsenVersusCaruana.reversed()) {
            MoveList tmp = new MoveList();
            tmp.loadFromSan(san);
            do {
                analyzeAndContinue(new MoveList(tmp), StockfishEngine.getChessifyStockfishEngine());
                tmp.removeLast();
            } while (!tmp.isEmpty());

        }
    }

    public static void analyzeAndContinue(MoveList moveList, StockfishEngine iuciEngine) throws Exception {
        MoveList game = new MoveList();
        Board board = new Board();

        while (!board.isDraw() && !board.isMated()) {

            logger.info("{} moves {}", (new Board()).getFen(false, true), String.join(" ", game.stream().map(Move::toString).toList()));

            Utils.createDummyIfNotPresent(game);
            EngineNode bestMove = iuciEngine.getBestMove(game, true);
            Move move;
            if (moveList.isEmpty()) {
                move = board.legalMoves().stream().filter(it -> it.toString().equals(bestMove.getBestMove().getUci())).findFirst().get();
            } else {
                move = moveList.removeFirst();
            }
            board.doMove(move, true);
            game.add(move);
        }

        ManualCpUpdater.INSTANCE.run(Utils.getDbKeyBySan(game));
        while (!game.isEmpty()) {
            game.removeLast();
            ManualCpUpdater.INSTANCE.run(Utils.getDbKeyBySan(game));
        }

    }

}
