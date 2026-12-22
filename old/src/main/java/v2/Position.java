package v2;

public class Position {

    private LichessNode masters;
    private LichessNode plebs;
    private LichessNode player;
    private StockfishNode stockfishNode;
    private Integer manualCp;

    public Integer getManualCp() {
        return manualCp;
    }

    public void setManualCp(Integer manualCp) {
        this.manualCp = manualCp;
    }

    public StockfishNode getStockfishNode() {
        return stockfishNode;
    }

    public void setStockfishNode(StockfishNode stockfishNode) {
        this.stockfishNode = stockfishNode;
    }

    public LichessNode getMasters() {
        return masters;
    }

    public void setMasters(LichessNode masters) {
        this.masters = masters;
    }

    public LichessNode getPlebs() {
        return plebs;
    }

    public void setPlebs(LichessNode plebs) {
        this.plebs = plebs;
    }

    public LichessNode getPlayer() {
        return player;
    }

    public void setPlayer(LichessNode player) {
        this.player = player;
    }

}
