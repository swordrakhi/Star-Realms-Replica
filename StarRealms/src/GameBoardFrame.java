import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class GameBoardFrame extends JFrame {
    private JTextArea chatArea;
    private JTextField chatInput;
    private JButton sendButton;
    private JButton playAllButton;
    private String username;
    private String opponentName;
    private Consumer<String> onMessageSentListener;
    private List<String> chatMessages = new ArrayList<>();
    private JLabel playerAuthorityLabel;
    private JLabel opponentAuthorityLabel;
    private JLabel opponentNameLabel;
    private JLabel activePlayerLabel;
    private int playerAuthority = 50;
    private int opponentAuthority = 50;

    // Game state components
    private GameState gameState;
    private JPanel tradeRowPanel;
    private JPanel playerHandPanel;
    private JPanel decksPanel;
    private JLabel playerDeckCountLabel;
    private JLabel opponentDeckCountLabel;
    private JLabel explorerCountLabel;
    private JLabel drawDeckCountLabel;

    public GameBoardFrame(String username) {
        this.username = username;
        this.opponentName = "Opponent";
        setTitle("SR- " + username);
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

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel opponentPanel = createOpponentAreaPanel();
        centerPanel.add(opponentPanel, BorderLayout.NORTH);
        JPanel tradePanel = createTradePanel();
        centerPanel.add(tradePanel, BorderLayout.CENTER);
        JPanel playerPanel = createPlayerAreaPanel();
        centerPanel.add(playerPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        JPanel rightPanel = createRightPanel();
        mainPanel.add(rightPanel, BorderLayout.EAST);

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void paintStarfield(Graphics g) {
        Random rand = new Random(42);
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
    /**
     * Scans StarRealms/public/SRCards/Ships/ for all PNG files,
     * shuffles them, and returns the first `count` paths.
     * Falls back to the numbered filenames if the directory can't be read.
     */
    private List<String> getRandomTradeRowCards(int count) {
        List<String> allCards = new ArrayList<>();

        File shipsDir = new File("StarRealms/public/SRCards/Ships");
        if (shipsDir.exists() && shipsDir.isDirectory()) {
            File[] files = shipsDir.listFiles(
                    (dir, name) -> name.toLowerCase().endsWith(".png")
            );
            if (files != null) {
                for (File f : files) {
                    allCards.add(f.getPath());
                }
            }
        }

        // Fallback: use the known filenames if directory scan fails
        if (allCards.isEmpty()) {
            for (int i = 1; i <= 10; i++) {
                allCards.add(String.format(
                        "StarRealms/public/SRCards/Ships/2026-03-23-09-12-%04d.png", i));
            }
        }

        java.util.Collections.shuffle(allCards, new Random());
        return allCards.subList(0, Math.min(count, allCards.size()));
    }

    /**
     * Builds a starting deck of 8 Scouts + 2 Vipers, shuffles it,
     * and returns the first 5 as the opening hand.
     */
    private List<String> getRandomStartingHand() {
        List<String> deck = new ArrayList<>();

        String scoutPath = "StarRealms/public/SRCards/Scout/scout.png";
        String viperPath = "StarRealms/public/SRCards/Viper/viper.png";

        for (int i = 0; i < 8; i++) deck.add(scoutPath);
        for (int i = 0; i < 2; i++) deck.add(viperPath);

        java.util.Collections.shuffle(deck, new Random());
        return deck.subList(0, 5);   // draw 5
    }
    private JPanel createOpponentAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 50, 50), 2));
        panel.setBackground(new Color(30, 10, 10, 150));
        panel.setPreferredSize(new Dimension(0, 130));
        JPanel opponentInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        opponentInfoPanel.setOpaque(false);

        opponentNameLabel = new JLabel(opponentName);
        opponentNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        opponentNameLabel.setForeground(new Color(220, 50, 50));
        opponentInfoPanel.add(opponentNameLabel);

        // Active player indicator
        activePlayerLabel = new JLabel("");
        activePlayerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        activePlayerLabel.setForeground(new Color(255, 200, 0));
        opponentInfoPanel.add(activePlayerLabel);

        JLabel authorityLabelText = new JLabel("Authority:");
        authorityLabelText.setFont(new Font("Arial", Font.PLAIN, 14));
        authorityLabelText.setForeground(Color.WHITE);
        opponentInfoPanel.add(authorityLabelText);

        opponentAuthorityLabel = new JLabel(String.valueOf(opponentAuthority));
        opponentAuthorityLabel.setFont(new Font("Arial", Font.BOLD, 28));
        opponentAuthorityLabel.setForeground(new Color(220, 50, 50));
        opponentInfoPanel.add(opponentAuthorityLabel);

        panel.add(opponentInfoPanel, BorderLayout.WEST);
        JPanel opponentCardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        opponentCardsPanel.setOpaque(false);

        // Show hidden cards (back of card) for opponent
        String backImagePath = "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png";
        for (int i = 0; i < 5; i++) {
            JLabel cardLabel = createCardImageLabel(backImagePath, 60, 100);
            opponentCardsPanel.add(cardLabel);
        }

        panel.add(opponentCardsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTradePanel() {
        JPanel tradePanel = new JPanel(new BorderLayout(10, 10));
        tradePanel.setOpaque(false);
        JLabel tradeTitle = new JLabel("Trade Row");
        tradeTitle.setFont(new Font("Arial", Font.BOLD, 16));
        tradeTitle.setForeground(Color.WHITE);
        tradePanel.add(tradeTitle, BorderLayout.NORTH);

        // Trade row display with cards
        tradeRowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        tradeRowPanel.setOpaque(false);

        List<String> tradeRowCards = getRandomTradeRowCards(5);
        for (String cardPath : tradeRowCards) {
            JLabel cardLabel = createCardImageLabel(cardPath, 70, 120);
            cardLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 2));
            tradeRowPanel.add(cardLabel);
        }

        tradePanel.add(tradeRowPanel, BorderLayout.CENTER);
        decksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 10));
        decksPanel.setOpaque(false);

        JPanel explorerDeckPanel = createDeckDisplay("Explorer Deck", new Color(100, 150, 200),
                "StarRealms/public/SRCards/Explorer/explorer.png");
        decksPanel.add(explorerDeckPanel);

        JPanel playdecksPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        playdecksPanel.setOpaque(false);

        JPanel playerDeckPanel = createDeckDisplay("Your Deck", new Color(100, 200, 100),
                "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png");
        playdecksPanel.add(playerDeckPanel);

        JPanel opponentDeckPanel = createDeckDisplay("Opponent Deck", new Color(220, 100, 100),
                "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png");
        playdecksPanel.add(opponentDeckPanel);

        decksPanel.add(playdecksPanel);

        tradePanel.add(decksPanel, BorderLayout.SOUTH);
        return tradePanel;
    }

    private JPanel createDeckDisplay(String title, Color color, String backImagePath) {
        JPanel deckPanel = new JPanel(new BorderLayout(5, 5));
        deckPanel.setOpaque(false);
        deckPanel.setBorder(BorderFactory.createLineBorder(color, 2));
        deckPanel.setPreferredSize(new Dimension(120, 80));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        titleLabel.setForeground(color);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        deckPanel.add(titleLabel, BorderLayout.NORTH);

        // Create a small card back display
        JLabel cardBackLabel = createCardImageLabel(backImagePath, 40, 60);
        deckPanel.add(cardBackLabel, BorderLayout.WEST);

        // Card count label
        JLabel countLabel = new JLabel("0 cards");
        countLabel.setFont(new Font("Arial", Font.BOLD, 16));
        countLabel.setForeground(color);
        countLabel.setHorizontalAlignment(JLabel.CENTER);

        // Store reference for updates
        if (title.contains("Your Deck")) {
            playerDeckCountLabel = countLabel;
        } else if (title.contains("Opponent Deck")) {
            opponentDeckCountLabel = countLabel;
        } else if (title.contains("Explorer")) {
            explorerCountLabel = countLabel;
        }

        deckPanel.add(countLabel, BorderLayout.CENTER);

        return deckPanel;
    }

    private JPanel createPlayerAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(100, 255, 100), 2));
        panel.setBackground(new Color(10, 30, 10, 150));
        panel.setPreferredSize(new Dimension(0, 130));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel playerInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        playerInfoPanel.setOpaque(false);

        JLabel playerNameLabel = new JLabel(username + " (You)");
        playerNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        playerNameLabel.setForeground(new Color(100, 255, 100));
        playerInfoPanel.add(playerNameLabel);

        JLabel authorityLabelText = new JLabel("Authority:");
        authorityLabelText.setFont(new Font("Arial", Font.PLAIN, 14));
        authorityLabelText.setForeground(Color.WHITE);
        playerInfoPanel.add(authorityLabelText);

        playerAuthorityLabel = new JLabel(String.valueOf(playerAuthority));
        playerAuthorityLabel.setFont(new Font("Arial", Font.BOLD, 28));
        playerAuthorityLabel.setForeground(new Color(100, 255, 100));
        playerInfoPanel.add(playerAuthorityLabel);

        panel.add(playerInfoPanel, BorderLayout.WEST);

        playerHandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        playerHandPanel.setOpaque(false);

        List<String> startingHand = getRandomStartingHand();
        for (String cardPath : startingHand) {
            JLabel cardLabel = createCardImageLabel(cardPath, 60, 100);
            playerHandPanel.add(cardLabel);
        }

        panel.add(playerHandPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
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

        JLabel aiLabel = new JLabel(username + " (You)");
        aiLabel.setFont(new Font("Arial", Font.BOLD, 18));
        aiLabel.setForeground(new Color(100, 255, 100));
        infoPanel.add(aiLabel);

        infoPanel.add(Box.createVerticalStrut(20));

        playAllButton = new JButton("PLAY ALL");
        playAllButton.setFont(new Font("Arial", Font.BOLD, 14));
        playAllButton.setBackground(new Color(70, 70, 90));
        playAllButton.setForeground(Color.WHITE);
        playAllButton.setBorder(new LineBorder(Color.GRAY, 2));
        playAllButton.setPreferredSize(new Dimension(150, 50));
        infoPanel.add(playAllButton);

        rightPanel.add(infoPanel, BorderLayout.NORTH);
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
        chatArea.append(message + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public void setOnMessageSentListener(Consumer<String> listener) {
        this.onMessageSentListener = listener;
    }

    public void disableInput() {
        chatInput.setEnabled(false);
        sendButton.setEnabled(false);
    }

    public void showDisconnectedMessage() {
        addChatMessage("\n[SYSTEM] Disconnected from server");
        disableInput();
    }

    public void setPlayerAuthority(int authority) {
        this.playerAuthority = Math.max(0, authority);
        playerAuthorityLabel.setText(String.valueOf(playerAuthority));
        playerAuthorityLabel.repaint();
    }
    public void setOpponentAuthority(int authority) {
        this.opponentAuthority = Math.max(0, authority);
        opponentAuthorityLabel.setText(String.valueOf(opponentAuthority));
        opponentAuthorityLabel.repaint();
    }
    public void setOpponentName(String name) {
        this.opponentName = name;
        if (opponentNameLabel != null) {
            opponentNameLabel.setText(name);
            opponentNameLabel.repaint();
        }
    }

    public void updateGameState(GameState newGameState) {
        this.gameState = newGameState;
        updateTradeRow();
        updateDeckCounts();
        updateActivePlayerIndicator();
        displayPlayerHand(newGameState.getPlayerHand(username)); // ADD THIS LINE
    }

    private void updateTradeRow() {
        if (gameState == null || tradeRowPanel == null) return;

        tradeRowPanel.removeAll();
        for (Card card : gameState.getTradeRow()) {
            JLabel cardLabel = createCardImageLabel(card.getImagePath(), 70, 120);
            cardLabel.setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 2));
            tradeRowPanel.add(cardLabel);
        }
        tradeRowPanel.revalidate();
        tradeRowPanel.repaint();
    }

    private void updateDeckCounts() {
        if (gameState == null) return;

        if (playerDeckCountLabel != null) {
            int playerDeckCount = gameState.getPlayerDeckCount(username);
            playerDeckCountLabel.setText(playerDeckCount + " cards");
            playerDeckCountLabel.repaint();
        }

        if (opponentDeckCountLabel != null) {
            String opponentName = gameState.getPlayer1Name().equals(username) ?
                    gameState.getPlayer2Name() : gameState.getPlayer1Name();
            int opponentDeckCount = gameState.getPlayerDeckCount(opponentName);
            opponentDeckCountLabel.setText(opponentDeckCount + " cards");
            opponentDeckCountLabel.repaint();
        }

        if (explorerCountLabel != null) {
            explorerCountLabel.setText("∞ cards");
            explorerCountLabel.repaint();
        }
    }

    private void updateActivePlayerIndicator() {
        if (gameState == null || activePlayerLabel == null) return;

        String activePlayer = gameState.getActivePlayer();
        if (activePlayer.equals(opponentName)) {
            activePlayerLabel.setText("(ACTIVE)");
            activePlayerLabel.setForeground(new Color(255, 200, 0));
        } else {
            activePlayerLabel.setText("");
        }
        activePlayerLabel.repaint();
    }

    public void displayPlayerHand(List<Card> hand) {
        if (playerHandPanel == null) return;

        playerHandPanel.removeAll();
        for (Card card : hand) {
            JLabel cardLabel = createCardImageLabel(card.getImagePath(), 60, 100);
            playerHandPanel.add(cardLabel);
        }
        playerHandPanel.revalidate();
        playerHandPanel.repaint();
    }

    public int getPlayerAuthority() {
        return playerAuthority;
    }
    public int getOpponentAuthority() {
        return opponentAuthority;
    }
    public String getOpponentName() {
        return opponentName;
    }
}
