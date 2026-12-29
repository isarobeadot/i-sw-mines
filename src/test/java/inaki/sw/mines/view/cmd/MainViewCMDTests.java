package inaki.sw.mines.view.cmd;

import static java.nio.charset.StandardCharsets.US_ASCII;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class MainViewCMDTests {

    @Test
    void printsAUnicodeFlagOnUtf8Terminals() {
        assertEquals("\u2691", MainViewCMD.flagSymbol(UTF_8));
    }

    @Test
    void keepsTheLetterOnTerminalsThatCannotPrintTheFlag() {
        assertEquals("F", MainViewCMD.flagSymbol(US_ASCII));
    }
}
