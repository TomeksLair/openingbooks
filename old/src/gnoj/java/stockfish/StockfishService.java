package chess.stockfish;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import v2.StockfishNode;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StockfishService extends IStockfishService {

    private final Map<String, String> stockfishCache = new ConcurrentHashMap<>();


    public StockfishService(String processCommand, String uciCommand, Collection<String> loadingCaches, String savingCache) {
        this.processCommand = processCommand;
        this.uciCommand = uciCommand;

        for (String loadingCache : loadingCaches) {

            File stockfishCacheDirectory = new File(loadingCache);

            if (stockfishCacheDirectory.exists()) {
                for (File file : stockfishCacheDirectory.listFiles()) {
                    try {
                        ObjectMapper mapper = new ObjectMapper();
                        Map<String, String> map = mapper.readValue(file, new TypeReference<>() {
                        });
                        stockfishCache.putAll(map);
                        System.out.println("Loading stockfish cache from: " + file.getAbsolutePath());
                        System.out.println("Current stockfish cache size: " + stockfishCache.size());
                    } catch (Exception e) {
                        e.printStackTrace(System.err);
                    }
                }
            }

        }
        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> {
                    Map<String, Map<String, String>> splittedCache = new ConcurrentHashMap<>();
                    for (Map.Entry<String, String> entry : stockfishCache.entrySet()) {
                        String key = entry.getKey().split("/")[0];
                        if (!splittedCache.containsKey(key)) {
                            splittedCache.put(key, new ConcurrentHashMap<>());
                        }
                        splittedCache.get(key).put(entry.getKey(), entry.getValue());
                    }
                    ObjectMapper mapper = new ObjectMapper();
                    mapper.enable(SerializationFeature.INDENT_OUTPUT);
                    try {
                        new File(savingCache).mkdirs();
                        for (Map.Entry<String, Map<String, String>> entry : splittedCache.entrySet()) {
                            mapper.writeValue(new File(
                                    savingCache + entry.getKey() + ".json"
                            ), new TreeMap<>(entry.getValue()));
                        }
                    } catch (IOException e) {
                        e.printStackTrace(System.err);
                    }
                })
        );

    }

    @Override
    public StockfishNode getBestMove(String fen, MoveList moveList, Side sideToMove) throws InterruptedException, IOException {
        if (!stockfishCache.containsKey(fen)) {
            StockfishNode bestMove = trulyRunProcessNotCache(fen, processCommand, uciCommand,
                    List.of("Missing stockfish cache for FEN: " + fen, "Missing stockfish cache for PGN: " + moveList.toSanWithMoveNumbers()));
            stockfishCache.put(fen, bestMove.getBestMove());
        } else {
            System.out.println("Reusing stockfish cache for FEN: " + fen);
            System.out.println("Reusing stockfish cache for PGN: " + moveList.toSanWithMoveNumbers());
        }

        StockfishNode retVal = new StockfishNode(Integer.MIN_VALUE, stockfishCache.get(fen), Integer.MIN_VALUE);

        System.out.println("Stockfish suggests: " + Stream.of(retVal).map(
                it -> {
                    moveList.add(new Move(it.getBestMove(), sideToMove));
                    return Arrays.asList(moveList.toSanArray()).getLast();
                }
        ).collect(Collectors.toSet()));

        return retVal;
    }

    @Override
    public StockfishNode getBestMoveCacheOnly(String fen, MoveList moves, Side sideToMove) {
        return new StockfishNode(Integer.MIN_VALUE, stockfishCache.get(fen).toString(), Integer.MIN_VALUE);
    }

    private final String processCommand;
    private final String uciCommand;


}
