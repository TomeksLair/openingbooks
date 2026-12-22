package openingsbookgenerator;


import com.github.bhlangonijr.chesslib.move.MoveList;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A simple and efficient client to run Stockfish from Java
 *
 * @author Rahul A R
 *
 */
public class Stockfish {

    private static final Logger logger = LoggerFactory.getLogger(Stockfish.class);

    private static final String BEST_MOVE_REGEX = "bestmove\\s([\\d\\w]*)(\\sponder\\s([\\d\\w]*))?";
    //info depth 1 seldepth 9 multipv 1 score mate -4 nodes 889 nps 889000 hashfull 0 tbhits 0 time 1 pv g8h8 f7h5 h8g8 h5h7 g8f8 h7h8 f8e7 h8g
    private static final String INFO_DEPTH_REGEX = "info depth ([\\w]*) seldepth [\\w]* multipv ([\\w]*) score (cp ([\\-\\w]*)|mate ([\\-\\w]*)) [\\s\\w]*pv ([\\w]*)\\s*([\\s\\w]*)";

    private final static Pattern bestMovePattern = Pattern.compile(BEST_MOVE_REGEX);

    private final static Pattern infoDepthPattern = Pattern.compile(INFO_DEPTH_REGEX);

    private Process engineProcess;
    private BufferedReader processReader;
    private OutputStreamWriter processWriter;

    private final String processCommand;

    private final ExecutorService executorService = Executors.newFixedThreadPool(2);

    public Stockfish(String processCommand) {
        this.processCommand = processCommand;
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
            sendCommand("uci");
            sendCommand("isready");
//            sendCommand("setoption name Threads value 8");
//            sendCommand("setoption name Hash value 1024");
            sendCommand("setoption name MultiPV value 6");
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
            logger.debug("> {}", command);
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

    public EngineNode getBestMove(MoveList moveList) throws IOException {
        if (moveList.isEmpty()) {
            return getBestMove("position startpos");
        } else {
            return getBestMove("position startpos moves " + StringUtils.join(moveList, " "));
        }
    }

    public EngineNode getBestMove(String position) {
        sendCommand(position);
        //go depth x movetime y
        sendCommand("go depth 30 movetime 10000");

        //info depth 22 seldepth 52 multipv 1 score cp 410 nodes 61240851 nps 29800900 hashfull 12 tbhits 0 time 2055 pv d4c5 d7c5 g5h4 h7h6 f3d4 c5d3 d1d3 e8g8 e1g1 f8e8 f2f3 c8d7 a1d1 a8c8 d4b3 d8b6 h4f6 e8e3 d3d4 g7f6 b3c5 b6a5

        EngineNode retVal = new EngineNode();

        while (true) {
            String text = null;
            try {
                text = executorService.submit(() -> {
                    try {
                        String s = processReader.readLine();
                        logger.debug("< {}", s);
                        return s;
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).get(1, TimeUnit.MINUTES);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            Matcher matcher = bestMovePattern.matcher(text);
            if (matcher.matches()) {
                String bestMoveUci = matcher.group(1);
                Optional<EngineNode.Move> first = retVal.getMultiPv().values().stream().filter(it -> it.getUci().equals(bestMoveUci)).findFirst();
                if (first.isPresent()) {
                    int cp = first.get().getCp();
                    retVal.setBestMove(new EngineNode.BestMove(cp, bestMoveUci));
                }
                return retVal;
            }
            Matcher infoDepthMatcher = infoDepthPattern.matcher(text);

            if (infoDepthMatcher.matches()) {
                int multiPv = Integer.parseInt(infoDepthMatcher.group(2));
                String score = infoDepthMatcher.group(3);
                int parsedCp = Integer.parseInt(score.split(" ")[1]);
                int cp = switch (score.split(" ")[0]) {
                    case "cp" -> parsedCp;
                    case "mate" -> parsedCp > 0 ? 30001 - 2 * parsedCp : -30000 - 2 * parsedCp;
                    default -> throw new IllegalStateException("Unexpected value: " + score.split(" ")[0]);
                };
                String uci = infoDepthMatcher.group(6);
                retVal.getMultiPv().put(multiPv, new EngineNode.Move(cp, uci));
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
            executorService.shutdown();
        } catch (IOException e) {
        }
    }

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