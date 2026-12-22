package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BfsAbsStrategy implements IMoveDispatchingStrategy {


    private final int abs;
    private final long killSwitch;

    public BfsAbsStrategy(int abs, long killSwitch) {
        this.abs = abs;
        this.killSwitch = killSwitch;
    }

    @Override
    public List<MoveNode> injectedStrategy(List<MoveNode> input, MoveList moveList) {
        if (System.currentTimeMillis() > killSwitch) {
            throw new RuntimeException("takes too long");
        }

        ArrayList<MoveNode> eventual = new ArrayList<>(input.stream().
                filter(it -> it.score.canConvertToInt()).
                filter(it -> it.score.asInt() == abs * (moveList.size() % 2 == 0 ? 1 : -1)).toList());

        if (eventual.size() <= 1) {
            return eventual;
        }

        Collections.shuffle(eventual);
//        if (moveList.size() % 4 == 0) {
        return eventual;
//        } else {
//            return eventual.subList(0, 1);
//        }
    }

    public static BfsAbsStrategy forAbs(int abs, long killSwitch) {
        return new BfsAbsStrategy(abs, killSwitch);
    }
}
