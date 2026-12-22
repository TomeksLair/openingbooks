package database;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ChessDBNode {
    @JsonProperty("status")
    public String status;

    @JsonProperty("moves")
    public List<MoveNode> moves;
}
