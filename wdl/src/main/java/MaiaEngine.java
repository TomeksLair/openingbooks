import com.fasterxml.jackson.databind.node.IntNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Optional;

public class MaiaEngine {

    private static final Logger logger = LoggerFactory.getLogger(MaiaEngine.class);

    private final Maia maia;

    private static MaiaEngine maiaEngine;

    private MaiaEngine(String path) {
        this.maia = new Maia(path);
        this.maia.startEngine();

        Runtime.getRuntime().addShutdownHook(new Thread(maia::stopEngine));
    }

    public static synchronized MaiaEngine getMaia() {
        if (maiaEngine == null) {
            maiaEngine = new MaiaEngine("C:\\Users\\Pro\\szachy\\engines\\lc0-v0.32.1-windows-cpu-dnnl\\lc0.exe");
        }
        return maiaEngine;
    }

    public void warmup() throws IOException {
        maia.getBestMove("position startpos");
    }

    public void getBestMove(String dbKey) throws IOException {
        Position byFen = Database.INSTANCE.getByFen(dbKey);
        ChessDBNode chessDBNode = byFen.getChessDBNode();

        if (chessDBNode == null) {
            System.err.println("Engine called in situation when it shouldn't (chessDBnode == null) ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        if (chessDBNode.moves == null) {
            System.err.println("Damaged entry in DB (moves == null): ");
            System.err.println(dbKey);
            System.exit(-1);
        }

        EngineNode bestMove = maia.getBestMove("position fen " + dbKey);
        Optional<MoveNode> moveNode = chessDBNode.
                moves.stream().filter(it -> it.uci.equals(bestMove.getBestMove().getUci())).
                findFirst();
        if (moveNode.isPresent()) {
            moveNode.get().maiaCp = bestMove.getBestMove().getCp();
            moveNode.get().score = new IntNode(0);
            moveNode.get().note = Utils.getNote(moveNode.get());
            Database.INSTANCE.saveByFen(dbKey, byFen);
        }
    }

}