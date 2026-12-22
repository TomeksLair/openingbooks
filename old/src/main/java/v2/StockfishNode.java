package v2;

public class StockfishNode {

    private int cp;
    private String bestMove;
    private int depth;

    public StockfishNode() {
    }

    public void setCp(int cp) {
        this.cp = cp;
    }

    public void setBestMove(String bestMove) {
        this.bestMove = bestMove;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public StockfishNode(int cp, String bestMove, int depth) {
        this.cp = cp;
        this.bestMove = bestMove;
        this.depth = depth;
    }

    public String getBestMove() {
        return bestMove;
    }

    public int getDepth() {
        return depth;
    }

    public int getCp() {
        return cp;
    }

    @Override
    public String toString() {
        return "StockfishNode{" +
                "cp=" + cp +
                ", bestMove='" + bestMove + '\'' +
                ", depth=" + depth +
                '}';
    }
}
