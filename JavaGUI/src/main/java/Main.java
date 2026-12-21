import javax.swing.*;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        String enginePath = extractEngine();

        SwingUtilities.invokeLater(() -> {
            EngineRunner runner = new EngineRunner(enginePath);
            ArchiverFrame frame = new ArchiverFrame(runner);
            frame.setVisible(true);
        });
    }

    private static String extractEngine() {
        try {
            Path tempEngine = Path.of(System.getProperty("java.io.tmpdir"), "rle_archiver_engine.exe");

            try (InputStream is = Main.class.getResourceAsStream("/engine.exe")) {
                if (is != null) {
                    Files.copy(is, tempEngine, StandardCopyOption.REPLACE_EXISTING);
                    return tempEngine.toAbsolutePath().toString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new File("../engine.exe").exists() ? "../engine.exe" : "engine.exe";
    }
}
