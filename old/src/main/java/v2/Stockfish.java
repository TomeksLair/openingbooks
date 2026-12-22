package v2;

import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;

/**
 * A simple and efficient client to run Stockfish from Java
 *
 * @author Rahul A R
 *
 */
public class Stockfish {

    private static final Logger logger = LoggerFactory.getLogger(Stockfish.class);

    private Process engineProcess;
    private BufferedReader processReader;
    private OutputStreamWriter processWriter;

    private final String processCommand;
    private final String uciCommand;

    public Stockfish(String processCommand, String uciCommand) {
        this.processCommand = processCommand;
        this.uciCommand = uciCommand;

    }

    /**
     * Starts Stockfish engine as a process and initializes it
     *
     * @return True on success. False otherwise
     */
    public boolean startEngine() {
        try {
            engineProcess = Runtime.getRuntime().exec(processCommand);
            processReader = new BufferedReader(new InputStreamReader(
                    engineProcess.getInputStream()));
            processWriter = new OutputStreamWriter(
                    engineProcess.getOutputStream());
            sendCommand("setoption name Threads value 32");
            sendCommand("setoption name Hash value 32768");
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * Takes in any valid UCI command and executes it
     *
     * @param command
     */
    public void sendCommand(String command) {
        try {
            processWriter.write(command + "\n");
            processWriter.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * This is generally called right after 'sendCommand' for getting the raw
     * output from Stockfish
     *
     * @param waitTime Time in milliseconds for which the function waits before
     *                 reading the output. Useful when a long running command is
     *                 executed
     * @return Raw output from Stockfish
     */
    public String getOutput(int waitTime) {
        StringBuffer buffer = new StringBuffer();
        try {
            Thread.sleep(waitTime);
            sendCommand("isready");
            while (true) {
                String text = processReader.readLine();
                if (text.equals("readyok"))
                    break;
                else
                    buffer.append(text + "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return buffer.toString();
    }

    /**
     * This function returns the best move for a given position after
     * calculating for 'waitTime' ms
     *
     * @param fen      Position string
     * @param waitTime in milliseconds
     * @return Best Move in PGN format
     */
    public StockfishNode getBestMove(String fen, int waitTime) throws IOException {
        sendCommand("position fen " + fen);
        //go depth x movetime y
        sendCommand(uciCommand);
        int depth = Integer.MIN_VALUE;
        int cp = Integer.MIN_VALUE;

        //info depth 22 seldepth 52 multipv 1 score cp 410 nodes 61240851 nps 29800900 hashfull 12 tbhits 0 time 2055 pv d4c5 d7c5 g5h4 h7h6 f3d4 c5d3 d1d3 e8g8 e1g1 f8e8 f2f3 c8d7 a1d1 a8c8 d4b3 d8b6 h4f6 e8e3 d3d4 g7f6 b3c5 b6a5

        while (true) {
            String text = processReader.readLine();
            logger.debug(text);
            if (text.contains("info depth") & text.contains("score cp")) {
                depth = Integer.parseInt(text.split("info depth")[1].split(" ")[1]);
                cp = Integer.parseInt(text.split("score cp")[1].split(" ")[1]);
            }
            if (text.startsWith("bestmove")) {
                return new StockfishNode(cp, text.split(" ")[1], depth);
            }
        }
    }

    public StockfishNode getBestMove(MoveList moveList) throws IOException {
        if (moveList.isEmpty()) {
            sendCommand("position startpos");
        } else {
            sendCommand("position startpos moves " + StringUtils.join(moveList, " "));
        }
        //go depth x movetime y
        sendCommand(uciCommand);
        int depth = Integer.MIN_VALUE;
        int cp = Integer.MIN_VALUE;

        //info depth 22 seldepth 52 multipv 1 score cp 410 nodes 61240851 nps 29800900 hashfull 12 tbhits 0 time 2055 pv d4c5 d7c5 g5h4 h7h6 f3d4 c5d3 d1d3 e8g8 e1g1 f8e8 f2f3 c8d7 a1d1 a8c8 d4b3 d8b6 h4f6 e8e3 d3d4 g7f6 b3c5 b6a5

        while (true) {
            String text = processReader.readLine();
            logger.debug(text);
            if (text.contains("info depth") & text.contains("score cp")) {
                depth = Integer.parseInt(text.split("info depth")[1].split(" ")[1]);
                cp = Integer.parseInt(text.split("score cp")[1].split(" ")[1]);
            }
            if (text.contains("info depth") & text.contains("score mate")) {
                depth = Integer.parseInt(text.split("info depth")[1].split(" ")[1]);
                cp = Integer.parseInt(text.split("score mate")[1].split(" ")[1]);
                if (cp > 0) {
                    cp = Integer.MAX_VALUE - cp - moveList.size();
                } else {
                    cp = -Integer.MAX_VALUE - cp + moveList.size();
                }
            }
            if (text.startsWith("bestmove")) {
                return new StockfishNode(cp, text.split(" ")[1], depth);
            }
        }
    }

    /**
     * Stops Stockfish and cleans up before closing it
     */
    public void stopEngine() {
        try {
            sendCommand("quit");
            processReader.close();
            processWriter.close();
        } catch (IOException e) {
        }
    }

    /**
     * Get a list of all legal moves from the given position
     *
     * @param fen Position string
     * @return String of moves
     */
    public String getLegalMoves(String fen) {
        sendCommand("position fen " + fen);
        sendCommand("d");
        return getOutput(0).split("Legal moves: ")[1];
    }

    /**
     * Draws the current state of the chess board
     *
     * @param fen Position string
     */
    public void drawBoard(String fen) {
        sendCommand("position fen " + fen);
        sendCommand("d");

        String[] rows = getOutput(0).split("\n");

        for (int i = 1; i < 18; i++) {
            System.out.println(rows[i]);
        }
    }

    /**
     * Get the evaluation score of a given board position
     *
     * @param fen      Position string
     * @param waitTime in milliseconds
     * @return evalScore
     */
    public float getEvalScore(String fen, int waitTime) {
        sendCommand("position fen " + fen);
        sendCommand("go movetime " + waitTime);

        float evalScore = 0.0f;
        String[] dump = getOutput(waitTime + 20).split("\n");
        for (int i = dump.length - 1; i >= 0; i--) {
            if (dump[i].startsWith("info depth ")) {
                try {
                    evalScore = Float.parseFloat(dump[i].split("score cp ")[1]
                            .split(" nodes")[0]);
                } catch (Exception e) {
                    evalScore = Float.parseFloat(dump[i].split("score cp ")[1]
                            .split(" upperbound nodes")[0]);
                }
            }
        }
        return evalScore / 100;
    }
}