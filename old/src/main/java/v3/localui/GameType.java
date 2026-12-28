package v3.localui;

public enum GameType {

    ULTRA_BULLET_JEDNA_CZWARTA(30, 100),
    BLITZ_TRZY_PLUS_ZERO(30, 100),
    BULLET_JEDEN_PLUS_JEDEN(30, 100),
    BULLET_JEDEN_PLUS_ZERO(30, 75);


    private final int takeDelay;
    private final int nonTakeDelay;


    GameType(int takeDelay, int nonTakeDelay) {
        this.takeDelay = takeDelay;
        this.nonTakeDelay = nonTakeDelay;
    }

    public int getNonTakeDelay() {
        return nonTakeDelay;
    }

    public int getTakeDelay() {
        return takeDelay;
    }
}
