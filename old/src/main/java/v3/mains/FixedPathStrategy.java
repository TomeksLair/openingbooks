package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;

import java.util.Collections;
import java.util.List;

public class FixedPathStrategy implements IMoveDispatchingStrategy {

    private final String pgn;

    public FixedPathStrategy(String pgn) {
        this.pgn = pgn;
    }


    @Override
    public List<MoveNode> injectedStrategy(List<MoveNode> input, MoveList moveList) {
        MoveList forImport = new MoveList();
        forImport.loadFromSan(pgn.replace("\n", " "));

        int move = moveList.size();
        if (move >= forImport.size()) {
            return Collections.emptyList();
        }
        return input.stream().filter(it -> forImport.get(move).toString().equals(it.uci)).toList();
    }

    public static FixedPathStrategy forPath(String pgn) {
        return new FixedPathStrategy(pgn);
    }
}
