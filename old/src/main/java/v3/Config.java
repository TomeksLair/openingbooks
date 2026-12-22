package v3;

public class Config {

    //          "timeout 31 ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'",

    public static final String STOCKFISH_COMMAND = "ssh orange@162.19.126.13  '/home/orange/stockfish/stockfish-ubuntu-x86-64-avx512'";

    public static final String STOCKFISH_UCI_COMMAND = "go depth 30 movetime 30000";

    public static final String STARTPOS_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";


//    public static final Approach APPROACH = Approach.NOT_TO_LOOSE;

    public final static String DATABASE_DIRECTORY = "c:\\Users\\Pro\\IdeaProjects\\database\\";


}
