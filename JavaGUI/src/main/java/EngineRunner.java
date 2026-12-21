import javax.swing.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class EngineRunner {

    private final String enginePath;

    public EngineRunner(String enginePath) {
        this.enginePath = enginePath;
    }

    public void execute(String mode, String inputPath, String outputPath,
                        Consumer<String> onLog, Runnable onComplete) {
        new Thread(() -> {
            try {
                ProcessBuilder pb = new ProcessBuilder(enginePath, mode, inputPath, outputPath);
                pb.redirectErrorStream(true);

                Process process = pb.start();

                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        final String outputLine = line;
                        SwingUtilities.invokeLater(() -> onLog.accept(outputLine));
                    }
                }

                int exitCode = process.waitFor();
                SwingUtilities.invokeLater(() -> {
                    onLog.accept("Процесс завершён с кодом: " + exitCode);
                    onComplete.run();
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    onLog.accept("Ошибка запуска: " + ex.getMessage());
                    onComplete.run();
                });
            }
        }).start();
    }
}
