import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ArchiverFrame extends JFrame {

    private final EngineRunner engineRunner;
    private JTextField inputField;
    private JTextField outputField;
    private JTextArea logArea;
    private JButton compressBtn;
    private JButton decompressBtn;

    public ArchiverFrame(EngineRunner engineRunner) {
        this.engineRunner = engineRunner;
        initUI();
    }

    private void initUI() {
        setTitle("RLE Архиватор (Java + C++)");
        setSize(520, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Панель выбора файлов
        JPanel filePanel = new JPanel(new GridLayout(2, 3, 5, 10));
        filePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        inputField = new JTextField();
        JButton browseInputBtn = new JButton("Обзор...");
        browseInputBtn.addActionListener(e -> chooseFile(inputField, true));

        outputField = new JTextField();
        JButton browseOutputBtn = new JButton("Сохранить как...");
        browseOutputBtn.addActionListener(e -> chooseFile(outputField, false));

        filePanel.add(new JLabel("Входной файл:"));
        filePanel.add(inputField);
        filePanel.add(browseInputBtn);

        filePanel.add(new JLabel("Выходной файл:"));
        filePanel.add(outputField);
        filePanel.add(browseOutputBtn);

        // Панель кнопок действий
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        compressBtn = new JButton("Сжать (-c)");
        decompressBtn = new JButton("Распаковать (-d)");

        compressBtn.addActionListener(e -> startTask("-c"));
        decompressBtn.addActionListener(e -> startTask("-d"));

        actionPanel.add(compressBtn);
        actionPanel.add(decompressBtn);

        // Область логов
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Статус выполнения"));

        // Сборка окна
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(filePanel, BorderLayout.CENTER);
        topContainer.add(actionPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void chooseFile(JTextField targetField, boolean isOpenDialog) {
        JFileChooser fileChooser = new JFileChooser();
        int result = isOpenDialog ? fileChooser.showOpenDialog(this) : fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            targetField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void startTask(String mode) {
        String inputPath = inputField.getText().trim();
        String outputPath = outputField.getText().trim();

        if (inputPath.isEmpty() || outputPath.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Выберите оба файла!", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setButtonsEnabled(false);
        logArea.setText("Запуск движка...\n");

        engineRunner.execute(
                mode,
                inputPath,
                outputPath,
                line -> logArea.append(line + "\n"),
                () -> setButtonsEnabled(true)
        );
    }

    private void setButtonsEnabled(boolean enabled) {
        compressBtn.setEnabled(enabled);
        decompressBtn.setEnabled(enabled);
    }
}
