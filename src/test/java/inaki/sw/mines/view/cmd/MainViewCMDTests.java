package inaki.sw.mines.view.cmd;

import inaki.sw.mines.model.Board;
import static inaki.sw.mines.view.cmd.MainViewCMD.BoardCellStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class MainViewCMDTests {

    @Test
    void lossPreservesCorrectFlagsAndDistinguishesWrongFlagsFromUnmarkedCells() {
        assertEquals(FLAG, FLAG.revealOnLoss(Board.BOARD_MINE));
        assertEquals(FLAG_FAILED, FLAG.revealOnLoss(Board.BOARD_1));
        assertEquals(DISCOVERED, HIDDEN.revealOnLoss(Board.BOARD_MINE));
        assertEquals(DISCOVERED, HIDDEN.revealOnLoss(Board.BOARD_1));
    }
}
