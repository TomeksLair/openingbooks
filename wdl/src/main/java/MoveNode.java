import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

public class MoveNode {

    @JsonProperty("uci")
    public String uci;

    @JsonProperty("san")
    String san;

    @JsonProperty("score")
    public JsonNode score;

    @JsonProperty("rank")
    public Integer rank;

    @JsonProperty("note")
    public String note;

    @JsonProperty("winrate")
    public String winrate;

    @JsonProperty("stockfishCp")
    public Integer stockfishCp;

    @JsonProperty("maiaCp")
    public Integer maiaCp;

    @JsonProperty("whiteDrawIn")
    public Integer whiteDrawIn;

    @JsonProperty("blackDrawIn")
    public Integer blackDrawIn;


}