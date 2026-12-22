package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ZeroLimitStrategy implements IMoveDispatchingStrategy {


    private final int limit;
    private final long killSwitch;

    public ZeroLimitStrategy(int limit, long killSwitch) {
        this.limit = limit;
        this.killSwitch = killSwitch;
    }

    @Override
    public List<MoveNode> injectedStrategy(List<MoveNode> input, MoveList moveList) {
        if (System.currentTimeMillis() > killSwitch) {
            throw new RuntimeException("takes too long");
        }

        ArrayList<MoveNode> eventual = new ArrayList<>(input.stream().
                filter(it -> it.score.canConvertToInt()).
                filter(it -> it.score.asInt() == 0).toList());


        if (eventual.size() <= limit) {
            return eventual;
        }
        Collections.shuffle(eventual);
        return eventual.subList(0, limit);
    }

    public static ZeroLimitStrategy forAbsLimit(int limit, long killSwitch) {
        return new ZeroLimitStrategy(limit, killSwitch);
    }
}
