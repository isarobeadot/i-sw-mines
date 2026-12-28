package inaki.sw.mines.view.swing;

import inaki.sw.mines.model.Board;
import static inaki.sw.mines.view.IMainView.MV_FLAG_TXT;
import javax.swing.JButton;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class MainViewTests {

    @Test
    void lossPreservesCorrectFlagsAndDistinguishesWrongFlagsFromUnmarkedCells() {
        assertLossCell(MV_FLAG_TXT, Board.BOARD_MINE, MV_FLAG_TXT);
        assertLossCell(MV_FLAG_TXT, Board.BOARD_1, "X");
        assertLossCell(" ", Board.BOARD_MINE, ":(");
        assertLossCell("1", Board.BOARD_1, "1");
    }

    private void assertLossCell(String before, int value, String after) {
        JButton cell = new JButton(before);
        MainView.revealOnLoss(cell, value);
        assertEquals(after, cell.getText());
        assertFalse(cell.isEnabled());
    }
}
