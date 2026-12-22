package v3.mains;

import com.github.bhlangonijr.chesslib.move.MoveList;
import database.MoveNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AbsBestSingleton implements IMoveDispatchingStrategy {


    private final int abs;
    private final long killSwitch;

    public AbsBestSingleton(int abs, long killSwitch) {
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
                filter(it -> Math.abs(it.score.asInt()) == abs).toList());
        if (eventual.size() <= 1) {
            return eventual;
        }
        Collections.shuffle(eventual);
        return Collections.singletonList(
                Collections.max(eventual, Comparator.comparingInt(o -> o.score.asInt())));

    }

    public static AbsBestSingleton forAbsLimit(int abs, long killSwitch) {
        return new AbsBestSingleton(abs, killSwitch);
    }
}
