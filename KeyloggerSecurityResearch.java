
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class KeyloggerSecurityResearch extends JFrame {

    private JTextArea inputArea;
    private JTextArea logArea;
    private JLabel statusLabel;
    private JLabel countLabel;

    private boolean monitoring = false;
    private int keyCount = 0;

    private final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public KeyloggerSecurityResearch() {

        setTitle("Keylogger Security Research Simulator");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel(
            "JAVA KEYLOGGER SECURITY SIMULATOR",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 22));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        inputArea = new JTextArea();
        inputArea.setFont(new Font("Consolas", Font.PLAIN, 16));
        inputArea.setLineWrap(true);

        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(
            BorderFactory.createTitledBorder(
                "Research Input - Type Here"
            )
        );

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 13));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(
            BorderFactory.createTitledBorder("Security Event Logs")
        );

        centerPanel.add(inputScroll);
        centerPanel.add(logScroll);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(3, 1, 5, 5));

        statusLabel = new JLabel("Status: STOPPED");
        countLabel = new JLabel("Total Key Events: 0");

        JButton startButton = new JButton("START MONITORING");
        JButton stopButton = new JButton("STOP MONITORING");
        JButton exportButton = new JButton("EXPORT LOGS");
        JButton clearButton = new JButton("CLEAR LOGS");

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(clearButton);

        bottomPanel.add(statusLabel);
        bottomPanel.add(countLabel);
        bottomPanel.add(buttonPanel);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        inputArea.addKeyListener(new KeyAdapter() {

            public void keyPressed(KeyEvent e) {

                if (!monitoring) {
                    return;
                }

                keyCount++;

                String keyName = KeyEvent.getKeyText(e.getKeyCode());

                String timestamp =
                    LocalDateTime.now().format(formatter);

                String event =
                    "[" + timestamp + "] KEY PRESSED: " + keyName;

                logArea.append(event + "\n");

                countLabel.setText(
                    "Total Key Events: " + keyCount
                );
            }

            public void keyReleased(KeyEvent e) {

                if (!monitoring) {
                    return;
                }

                String keyName = KeyEvent.getKeyText(e.getKeyCode());

                logArea.append(
                    "[" +
                    LocalDateTime.now().format(formatter) +
                    "] KEY RELEASED: " +
                    keyName +
                    "\n"
                );
            }
        });

        startButton.addActionListener(e -> {

            monitoring = true;

            statusLabel.setText("Status: MONITORING ACTIVE");

            logArea.append(
                "\n--- Monitoring Started ---\n"
            );

            inputArea.requestFocusInWindow();
        });

        stopButton.addActionListener(e -> {

            monitoring = false;

            statusLabel.setText("Status: STOPPED");

            logArea.append(
                "\n--- Monitoring Stopped ---\n"
            );
        });

        exportButton.addActionListener(e -> exportLogs());

        clearButton.addActionListener(e -> {

            logArea.setText("");
            keyCount = 0;

            countLabel.setText("Total Key Events: 0");
        });

        setVisible(true);
    }

    private void exportLogs() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new File("SecurityResearchLogs.txt")
        );

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try (BufferedWriter writer =
                new BufferedWriter(
                    new FileWriter(chooser.getSelectedFile())
                )) {

                writer.write(logArea.getText());

                JOptionPane.showMessageDialog(
                    this,
                    "Research logs exported successfully!"
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Export Error: " + ex.getMessage()
                );
            }
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new KeyloggerSecurityResearch()
        );
    }
}

