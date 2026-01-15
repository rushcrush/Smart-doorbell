import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.FileWriter;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Objects;
import java.util.Properties;

public class SmartDoorbellApp {


    // Email credentials. these were annoying to get
    private static final String SENDER_EMAIL = System.getenv().getOrDefault("SENDER_EMAIL", "SENDER_EMAIL");
    private static final String APP_PASSWORD = System.getenv().getOrDefault("APP_PASSWORD", "APP_PASSWORD");
    private static final String RECEIVER_EMAIL = System.getenv().getOrDefault("RECEIVER_EMAIL", "RECEIVER_EMAIL");

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JFrame mainFrame;
    private JButton bellButton;
    private JPanel keyboardPanel;
    private JTextField messageField;
    private JButton sendButton;
    private LogWindow logWindow;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartDoorbellApp app = new SmartDoorbellApp();
            app.start();
        });
    }

    private void start() {
        // Log window first, because knowing who rang the bell is half the battle.
        logWindow = new LogWindow();
        logWindow.showAt(900, 100);

        buildMainWindow();
    }

    private void buildMainWindow() {
        mainFrame = new JFrame("Smart Doorbell");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(700, 400);
        mainFrame.setLayout(new BorderLayout(10, 10));
        mainFrame.setLocation(100, 100);

        JLabel title = new JLabel("Press the Bell to enter visitor name", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(new EmptyBorder(10, 10, 0, 10));
        mainFrame.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel bellPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bellButton = new JButton("\uD83D\uDD14  RING");
        bellButton.setFont(new Font("SansSerif", Font.BOLD, 24));
        bellButton.setFocusable(false);
        bellButton.setPreferredSize(new Dimension(220, 70));
        bellButton.addActionListener(e -> {
            playBellSound();
            toggleInputAndKeyboard(true);
        });

        bellPanel.add(bellButton);
        center.add(bellPanel, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new BorderLayout(8, 8));
        messageField = new JTextField();
        messageField.setFont(new Font("SansSerif", Font.PLAIN, 20));
        messageField.setVisible(false);

        sendButton = new JButton("Send");
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        sendButton.setVisible(false);
        sendButton.addActionListener(e -> onSendPressed());

        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        center.add(inputPanel, BorderLayout.CENTER);

        keyboardPanel = createKeyboardPanel(messageField);
        keyboardPanel.setVisible(false);
        center.add(keyboardPanel, BorderLayout.SOUTH);

        mainFrame.add(center, BorderLayout.CENTER);

        JButton hideButton = new JButton("Hide Input");
        hideButton.addActionListener(e -> toggleInputAndKeyboard(false));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.add(hideButton);
        mainFrame.add(bottom, BorderLayout.SOUTH);

        mainFrame.setVisible(true);
    }

    private void playBellSound() {
        try {
            // Load the audio as a resource from the classpath
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(
                    getClass().getResource("/bell.wav")); // leading slash important

            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            clip.start();
        } catch (Exception e) {
            System.out.println("Error playing sound: " + e.getMessage());
            e.printStackTrace();
        }
    }



    private void toggleInputAndKeyboard(boolean show) {
        messageField.setVisible(show);
        sendButton.setVisible(show);
        keyboardPanel.setVisible(show);
        mainFrame.revalidate();
        mainFrame.repaint();
        if (show) messageField.requestFocusInWindow();
    }

    private void onSendPressed() {
        String name = messageField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(mainFrame, "Enter a name before sending.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String timestamp = LocalDateTime.now().format(dtf);
        String logEntry = name + " - " + timestamp;

        logWindow.appendLine(logEntry);

        new Thread(() -> appendToFile(logEntry)).start();

        new Thread(() -> {
            try {
                String subject = "Doorbell Alert: " + name + " rang";
                String body = "Person: " + name + "\nTime: " + timestamp;
                sendEmail(subject, body);
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(mainFrame, "Email attempt failed impressively: " + ex.getMessage(), "Email Error", JOptionPane.ERROR_MESSAGE)
                );
            }
        }).start();

        messageField.setText("");
        toggleInputAndKeyboard(false);
    }

    private void appendToFile(String line) {
        try (FileWriter fw = new FileWriter("doorbell_log.txt", true)) {
            fw.write(line + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Failed to write to log file. Probably deserved: " + e.getMessage());
        }
    }

    private JPanel createKeyboardPanel(JTextField target) {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 7, 6, 6));

        String[] keys = {
                "Q","W","E","R","T","Y","U",
                "I","O","P","A","S","D","F",
                "G","H","J","K","L","Z","X",
                "C","V","B","N","M","SPACE","BACK"
        };

        for (String k : keys) {
            JButton b = new JButton(k);
            b.setFont(new Font("SansSerif", Font.PLAIN, 14));
            b.addActionListener(e -> {
                if (k.equals("SPACE")) target.setText(target.getText() + " ");
                else if (k.equals("BACK")) {
                    String t = target.getText();
                    if (!t.isEmpty()) target.setText(t.substring(0, t.length() - 1));
                } else target.setText(target.getText() + k);
            });
            panel.add(b);
        }

        JButton clear = new JButton("CLEAR");
        clear.setFont(new Font("SansSerif", Font.PLAIN, 14));
        clear.addActionListener(e -> target.setText(""));
        panel.add(clear);

        return panel;
    }

    private void sendEmail(String subject, String body) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, APP_PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(SENDER_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(SmartDoorbellApp.RECEIVER_EMAIL));
        message.setSubject(subject);
        message.setText(body);

        Transport.send(message);
    }

    private static class LogWindow {
        private final JFrame frame;
        private final JTextArea textArea;

        public LogWindow() {
            frame = new JFrame("Doorbell Log");
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.setSize(360, 600);
            textArea = new JTextArea();
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(textArea);
            frame.add(scroll);
        }

        public void showAt(int x, int y) {
            frame.setLocation(x, y);
            frame.setVisible(true);
        }

        public void appendLine(String line) {
            SwingUtilities.invokeLater(() -> {
                textArea.append(line + "\n");
                textArea.setCaretPosition(textArea.getDocument().getLength());
            });
        }
    }
}
