package openingsbookgenerator;


import java.util.Map;
import java.util.TreeMap;

public class EngineNode {

    private BestMove bestMove;

    private Map<Integer, Move> multiPv = new TreeMap<>();

    public BestMove getBestMove() {
        return bestMove;
    }

    public void setBestMove(BestMove bestMove) {
        this.bestMove = bestMove;
    }

    public Map<Integer, Move> getMultiPv() {
        return multiPv;
    }

    public void setMultiPv(Map<Integer, Move> multiPv) {
        this.multiPv = multiPv;
    }

    public static class Move {
        private final int cp;
        private final String uci;

        public int getCp() {
            return cp;
        }

        public String getUci() {
            return uci;
        }

        public Move(int cp, String uci) {
            this.cp = cp;
            this.uci = uci;
        }
    }

    public static class BestMove {
        private final Integer cp;
        private final String uci;

        public int getCp() {
            return cp;
        }

        public String getUci() {
            return uci;
        }

        BestMove(Integer cp, String uci) {
            this.cp = cp;
            this.uci = uci;
        }
    }

}
