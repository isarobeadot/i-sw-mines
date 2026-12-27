package inaki.sw.mines.controller;

import inaki.sw.mines.view.IChooseGameView;
import inaki.sw.mines.view.IMainView;
import inaki.sw.mines.view.ViewMode;
import inaki.sw.mines.view.swing.ChooseGameView;
import inaki.sw.mines.view.swing.MainView;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import org.junit.jupiter.api.Test;

class WindowCloseIT {

    @Test
    void closeChooserFirst() throws Exception {
        checkCloseOrder(ChooseGameView.class, MainView.class);
    }

    @Test
    void closeBoardFirst() throws Exception {
        checkCloseOrder(MainView.class, ChooseGameView.class);
    }

    private void checkCloseOrder(Class<? extends JFrame> first, Class<? extends JFrame> last) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        List<Window> existing = Arrays.asList(Window.getWindows());
        Controller controller = new Controller(ViewMode.DEBUG);
        List<Window> windows = Arrays.stream(Window.getWindows()).filter(w -> !existing.contains(w)).toList();
        JFrame firstFrame = first.cast(windows.stream().filter(first::isInstance).findFirst().orElseThrow());
        JFrame lastFrame = last.cast(windows.stream().filter(last::isInstance).findFirst().orElseThrow());
        try {
            SwingUtilities.invokeAndWait(() -> {
                controller.startController();
                controller.actionPerformed(new ActionEvent(this, 0, IChooseGameView.CGV_EASY));
                controller.actionPerformed(new ActionEvent(this, 0, IMainView.MV_NEW));
            });
            SwingUtilities.invokeAndWait(() -> {
                // Never dispatch a closing event that could terminate the test runner.
                assertNotEquals(JFrame.EXIT_ON_CLOSE, firstFrame.getDefaultCloseOperation());
                assertNotEquals(JFrame.EXIT_ON_CLOSE, lastFrame.getDefaultCloseOperation());
                firstFrame.dispatchEvent(new WindowEvent(firstFrame, WindowEvent.WINDOW_CLOSING));
            });
            SwingUtilities.invokeAndWait(() -> {
                assertFalse(firstFrame.isVisible());
                assertTrue(lastFrame.isShowing());
                lastFrame.dispatchEvent(new WindowEvent(lastFrame, WindowEvent.WINDOW_CLOSING));
            });
            SwingUtilities.invokeAndWait(() -> assertFalse(windows.stream().anyMatch(Window::isDisplayable)));
        } finally {
            SwingUtilities.invokeAndWait(() -> windows.forEach(Window::dispose));
        }
    }
}
