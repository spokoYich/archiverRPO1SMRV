import javax.swing.*;

public class Main {
    private static final String ENGINE_PATH = "../engine.exe";

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            EngineRunner runner = new EngineRunner(ENGINE_PATH);
            ArchiverFrame frame = new ArchiverFrame(runner);
            frame.setVisible(true);
        });
    }
}
