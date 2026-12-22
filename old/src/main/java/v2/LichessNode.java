package v2;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class LichessNode {
    @JsonProperty("white")
    public long white;

    @JsonProperty("black")
    public long black;

    @JsonProperty("draws")
    public long draws;

    @JsonProperty("moves")
    public List<LichessSubnode> moves;

    @JsonProperty("opening")
    public Opening opening;

    public static class LichessSubnode {
        @JsonProperty("white")
        public long white;

        @JsonProperty("black")
        public long black;

        @JsonProperty("draws")
        public long draws;

        @JsonProperty("uci")
        public String uci;

        @JsonProperty("san")
        public String san;
    }

    public static class Opening {

        @JsonProperty("eco")
        public String eco;

        @JsonProperty("name")
        public String name;

    }

}


