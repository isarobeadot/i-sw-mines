package inaki.sw.mines;

import com.fasterxml.jackson.databind.ObjectMapper;
import inaki.sw.mines.model.StatisticList;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StatisticImporterTest {

    @TempDir
    Path directory;

    private String game(long date, String name) {
        return """
               {"name":"%s","winDate":%d,"type":"EASY","totalMinutes":1,"totalSeconds":3,
                "horizontalSize":9,"verticalSize":9,"mineNumber":10,"primaryClikNumber":25,
                "discoveredHistory":[10,80,100]}
               """.formatted(name, date);
    }

    @Test
    void addsNewWinsOnlyAndPreservesExistingEntries() throws IOException {
        Path saved = Files.writeString(directory.resolve("statistics.json"), "[" + game(1, "first") + "]");
        String next = game(2, "second");
        Path source = Files.writeString(directory.resolve("backup.json"),
                "[" + game(1, "other") + "," + next + "," + next + "]");

        assertEquals(1, StatisticImporter.merge(source, saved));
        assertEquals(0, StatisticImporter.merge(source, saved));
        StatisticList games = new ObjectMapper().readValue(saved.toFile(), StatisticList.class);
        assertEquals(2, games.size());
        assertEquals("first", games.get(0).getName());
        assertEquals("second", games.get(1).getName());
        assertEquals(List.of(10, 80, 100), games.get(1).getDiscoveredHistory());
    }

    @Test
    void importsIntoANewHistory() throws IOException {
        Path saved = directory.resolve("statistics.json");
        Path source = Files.writeString(directory.resolve("backup.json"), "[" + game(1, "first") + "]");
        assertEquals(1, StatisticImporter.merge(source, saved));
        assertEquals(0, StatisticImporter.merge(saved, saved));
    }

    @Test
    void invalidInputLeavesTheHistoryUntouched() throws IOException {
        String original = "[" + game(1, "first") + "]";
        Path saved = Files.writeString(directory.resolve("statistics.json"), original);
        Path source = directory.resolve("backup.json");
        for (String invalid : List.of("null", "[null]", "[{}]", "[] []", "[" + game(2, "new") + ",{}]")) {
            Files.writeString(source, invalid);
            assertThrows(IOException.class, () -> StatisticImporter.merge(source, saved));
            assertEquals(original, Files.readString(saved));
        }
    }

    @Test
    void refusesToRewriteInvalidOrNewerHistory() throws IOException {
        Path saved = directory.resolve("statistics.json");
        Path source = Files.writeString(directory.resolve("backup.json"), "[" + game(1, "first") + "]");
        String existing = "[" + game(2, "second") + "]";
        for (String invalid : List.of("[", existing.replace("\"name\"", "\"extra\":true,\"name\""),
                existing.replace("\"name\"", "\"name\":\"first\",\"name\""),
                existing.replace("\"type\":\"EASY\",", ""), existing.replace("\"EASY\"", "0"),
                existing.replace("\"totalSeconds\":3", "\"totalSeconds\":3.5"),
                existing.replace("\"totalSeconds\":3", "\"totalSeconds\":60"))) {
            Files.writeString(saved, invalid);
            assertThrows(IOException.class, () -> StatisticImporter.merge(source, saved));
            assertEquals(invalid, Files.readString(saved));
        }
    }
}
