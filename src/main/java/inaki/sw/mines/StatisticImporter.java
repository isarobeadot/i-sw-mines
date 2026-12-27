package inaki.sw.mines;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import inaki.sw.mines.model.Statistic;
import inaki.sw.mines.model.StatisticList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;

final class StatisticImporter {

    private StatisticImporter() {
    }

    static int merge(Path source, Path destination) throws IOException {
        // Reject ambiguous files before rewriting either a future or a malformed history.
        ObjectMapper mapper = new ObjectMapper()
                .enable(JsonParser.Feature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS,
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                        DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
        StatisticList incoming = read(mapper, source);
        StatisticList saved = Files.notExists(destination) ? new StatisticList() : read(mapper, destination);

        // Statistic.equals identifies a win by its date. Leave existing records in their original order.
        var known = new HashSet<>(saved);
        int before = saved.size();
        for (Statistic game : incoming) {
            if (known.add(game)) {
                saved.add(game);
            }
        }
        int added = saved.size() - before;
        if (added == 0) {
            return 0;
        }

        Path temp = Files.createTempFile(destination.toAbsolutePath().getParent(), "statistics-", ".tmp");
        try {
            mapper.writeValue(temp.toFile(), saved);
            Files.move(temp, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        return added;
    }

    private static StatisticList read(ObjectMapper mapper, Path file) throws IOException {
        StatisticList games = mapper.readValue(file.toFile(), StatisticList.class);
        if (games == null) {
            throw new IOException("Expected a list of games in " + file);
        }
        for (Statistic game : games) {
            // Older games can omit viewMode. Controller supplies the default when loading the history.
            if (game == null || game.getWinDate() == null || game.getType() == null || game.getName() == null
                    || game.getHorizontalSize() == null || game.getVerticalSize() == null || game.getMineNumber() == null
                    || game.getTotalMinutes() == null || game.getTotalSeconds() == null
                    || game.getPrimaryClikNumber() == null || game.getDiscoveredHistory() == null) {
                throw new IOException("Incomplete game in " + file);
            }
            if (game.getHorizontalSize() < 1 || game.getVerticalSize() < 1 || game.getMineNumber() < 0
                    || game.getMineNumber() >= (long) game.getHorizontalSize() * game.getVerticalSize()
                    || game.getTotalMinutes() < 0 || game.getTotalSeconds() < 0 || game.getTotalSeconds() >= 60
                    || game.getPrimaryClikNumber() < 0
                    || game.getDiscoveredHistory().stream().anyMatch(n -> n == null || n < 0 || n > 100)) {
                throw new IOException("Invalid game in " + file);
            }
        }
        return games;
    }
}
