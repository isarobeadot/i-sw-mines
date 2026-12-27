package inaki.sw.mines;

import inaki.sw.mines.controller.Controller;
import inaki.sw.mines.view.ViewMode;
import java.io.IOException;
import java.nio.file.Path;

/**
 *
 * @author inaki
 * @since 2.1 or before
 */
public class Mines {

    /**
     * @param args the command line arguments
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        if (args.length > 0 && "--import-statistics".equals(args[0])) {
            if (args.length != 2) {
                System.err.println("Usage: --import-statistics <statistics.json>");
                System.exit(2);
            }
            try {
                int count = StatisticImporter.merge(Path.of(args[1]), Path.of("statistics.json"));
                System.out.println("Games imported: " + count);
            } catch (IOException ex) {
                System.err.println("Import failed: " + ex.getMessage());
                System.exit(1);
            }
            return;
        }

        ViewMode viewMode = ViewMode.SWING;
        if (args.length > 0) {
            viewMode = switch (args[0]) {
                case "--debug" ->
                    ViewMode.DEBUG;
                case "--cmd" ->
                    ViewMode.CMD;
                default ->
                    ViewMode.SWING;
            };
        }
        final Controller c = new Controller(viewMode);
        c.startController();
    }

}
