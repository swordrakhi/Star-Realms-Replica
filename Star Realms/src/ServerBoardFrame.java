import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class ServerBoardFrame extends JFrame {
    private JTextArea chatArea;
    private JTextField chatInput;
    private JButton sendButton;
    private JButton playAllButton;
    private String hostUsername;
    private Consumer<String> onMessageSentListener;
    private List<String> chatMessages = new ArrayList<>();
    private JLabel scoreLabel;
    private JLabel opponentScoreLabel;
    private JLabel opponentNameLabel;

    public ServerBoardFrame(String hostUsername) {
        this.hostUsername = hostUsername;
        setTitle("Star Realms - " + hostUsername + " (Host)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1600, 1000);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                paintStarfield(g);
            }
        };
        mainPanel.setBackground(new Color(10, 10, 20));
        mainPanel.setLayout(new BorderLayout());

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);

        // TOP: Opponent's cards
        JPanel opponentPanel = createOpponentPanel();
        centerPanel.add(opponentPanel, BorderLayout.NORTH);

        // MIDDLE: Score and game info
        JPanel scorePanel = createScorePanel();
        centerPanel.add(scorePanel, BorderLayout.CENTER);

        // BOTTOM: Host's hand
        JPanel hostPanel = createPlayerPanel();
        centerPanel.add(hostPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // RIGHT: Chat and host info
        JPanel rightPanel = createRightPanel();
        mainPanel.add(rightPanel, BorderLayout.EAST);

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void paintStarfield(Graphics g) {
        Random rand = new Random(42); // Fixed seed for consistent stars
        int width = getWidth();
        int height = getHeight();

        for (int i = 0; i < 200; i++) {
            int x = rand.nextInt(width);
            int y = rand.nextInt(height);
            int brightness = 100 + rand.nextInt(155);
            g.setColor(new Color(brightness, brightness, brightness));
            g.fillOval(x, y, 2, 2);
        }
    }

    private JPanel createOpponentPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(0, 200));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Opponent name
        opponentNameLabel = new JLabel("Waiting for opponent...");
        opponentNameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        opponentNameLabel.setForeground(Color.WHITE);
        opponentNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(opponentNameLabel);

        // Cards panel
        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        cardsPanel.setOpaque(false);

        // Load opponent's cards
        String[] shipFiles = {
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0001.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0002.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0003.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0004.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0005.png"
        };

        for (String cardPath : shipFiles) {
            JLabel cardLabel = createCardImageLabel(cardPath, 80, 130);
            cardsPanel.add(cardLabel);
        }

        panel.add(cardsPanel);
        return panel;
    }

    private JPanel createScorePanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // Host score (Yellow circle)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 50, 10, 50);
        JPanel yellowScore = createScoreCircle(new Color(255, 200, 0), "0");
        panel.add(yellowScore, gbc);

        // Opponent score (Red circle)
        gbc.gridx = 1;
        JPanel redScore = createScoreCircle(new Color(220, 50, 50), "0");
        panel.add(redScore, gbc);

        return panel;
    }

    private JPanel createScoreCircle(Color color, String score) {
        JPanel circle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(3));
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
            }
        };
        circle.setOpaque(false);
        circle.setPreferredSize(new Dimension(100, 100));
        circle.setLayout(new GridBagLayout());

        JLabel scoreJLabel = new JLabel(score);
        scoreJLabel.setFont(new Font("Arial", Font.BOLD, 40));
        scoreJLabel.setForeground(Color.WHITE);
        circle.add(scoreJLabel);

        return circle;
    }

    private JPanel createPlayerPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setPreferredSize(new Dimension(0, 180));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Load host's cards (displayed in hand at bottom)
        String[] hostCardFiles = {
                "public/Star Realms Cards/Scout/2026-03-19-09-46-0002.png",
                "public/Star Realms Cards/Viper/2026-03-19-09-46-0003.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0010.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0015.png",
                "public/Star Realms Cards/Ships/2026-03-23-09-12-0020.png"
        };

        for (String cardPath : hostCardFiles) {
            JLabel cardLabel = createCardImageLabel(cardPath, 70, 120);
            panel.add(cardLabel);
        }

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Host info
        JPanel infoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel hostLabel = new JLabel(hostUsername);
        hostLabel.setFont(new Font("Arial", Font.BOLD, 18));
        hostLabel.setForeground(new Color(100, 200, 255));
        infoPanel.add(hostLabel);

        scoreLabel = new JLabel("50");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 32));
        scoreLabel.setForeground(new Color(100, 200, 255));
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(scoreLabel);

        infoPanel.add(Box.createVerticalGlue());

        // Play All button
        playAllButton = new JButton("PLAY ALL");
        playAllButton.setFont(new Font("Arial", Font.BOLD, 14));
        playAllButton.setBackground(new Color(70, 70, 90));
        playAllButton.setForeground(Color.WHITE);
        playAllButton.setBorder(new LineBorder(Color.GRAY, 2));
        playAllButton.setPreferredSize(new Dimension(150, 50));
        infoPanel.add(playAllButton);

        rightPanel.add(infoPanel, BorderLayout.NORTH);

        // Chat panel
        JPanel chatPanel = createChatPanel();
        rightPanel.add(chatPanel, BorderLayout.CENTER);

        return rightPanel;
    }

    private JPanel createChatPanel() {
        JPanel chatPanel = new JPanel(new BorderLayout(5, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 0, 0, 200));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        chatPanel.setOpaque(false);
        chatPanel.setBorder(new LineBorder(new Color(100, 100, 110), 2));

        JLabel chatLabel = new JLabel("Chat");
        chatLabel.setFont(new Font("Arial", Font.BOLD, 14));
        chatLabel.setForeground(Color.WHITE);
        chatLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        chatPanel.add(chatLabel, BorderLayout.NORTH);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(30, 30, 40));
        chatArea.setForeground(Color.WHITE);
        chatArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        chatArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBackground(new Color(40, 40, 45));
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(30, 30, 40));
        chatPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setOpaque(false);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        chatInput = new JTextField();
        chatInput.setBackground(new Color(50, 50, 60));
        chatInput.setForeground(Color.WHITE);
        chatInput.setCaretColor(Color.WHITE);
        chatInput.setFont(new Font("Arial", Font.PLAIN, 11));
        chatInput.addActionListener(this::onSendMessage);
        inputPanel.add(chatInput, BorderLayout.CENTER);

        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFont(new Font("Arial", Font.BOLD, 11));
        sendButton.addActionListener(this::onSendMessage);
        inputPanel.add(sendButton, BorderLayout.EAST);

        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        return chatPanel;
    }

    private JLabel createCardImageLabel(String cardPath, int width, int height) {
        JLabel label = new JLabel();
        try {
            File cardFile = new File(cardPath);
            if (cardFile.exists()) {
                ImageIcon icon = new ImageIcon(cardPath);
                Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(scaledImage));
            } else {
                label.setText("Card");
                label.setBackground(new Color(80, 80, 100));
                label.setOpaque(true);
                label.setPreferredSize(new Dimension(width, height));
            }
        } catch (Exception e) {
            label.setText("Card");
            label.setBackground(new Color(80, 80, 100));
            label.setOpaque(true);
            label.setPreferredSize(new Dimension(width, height));
        }
        label.setPreferredSize(new Dimension(width, height));
        label.setHorizontalAlignment(JLabel.CENTER);
        label.setVerticalAlignment(JLabel.CENTER);
        return label;
    }

    private void onSendMessage(ActionEvent e) {
        String message = chatInput.getText().trim();
        if (!message.isEmpty()) {
            chatInput.setText("");
            if (onMessageSentListener != null) {
                onMessageSentListener.accept(message);
            }
        }
    }

    public void addChatMessage(String message) {
        chatMessages.add(message);
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    public void setOnMessageSentListener(Consumer<String> listener) {
        this.onMessageSentListener = listener;
    }

    public void disableInput() {
        chatInput.setEnabled(false);
        sendButton.setEnabled(false);
    }

    public void setOpponentName(String name) {
        opponentNameLabel.setText(name);
    }

    public void showDisconnectedMessage() {
        addChatMessage("\n[SYSTEM] Opponent disconnected");
        disableInput();
    }
}
