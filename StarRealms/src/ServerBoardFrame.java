import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private String opponentName = "Waiting for opponent...";
    private Consumer<String> onMessageSentListener;
    private List<String> chatMessages = new ArrayList<>();
    private JLabel hostAuthorityLabel;
    private JLabel opponentAuthorityLabel;
    private JLabel opponentNameLabel;
    private JLabel activePlayerLabel;
    private int hostAuthority = 50;
    private int opponentAuthority = 50;
    private GameState gameState;
    private JPanel tradeRowPanel;
    private JPanel hostHandPanel;
    private JPanel decksPanel;
    private JLabel hostDeckCountLabel;
    private JLabel opponentDeckCountLabel;
    private JLabel explorerCountLabel;

    public ServerBoardFrame(String hostUsername) {
        this.hostUsername = hostUsername;
        //setTitle("SR- " + hostUsername + " (Host)");
        setTitle("Server");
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
        JPanel hostPanel = createHostAreaPanel();
        centerPanel.add(hostPanel, BorderLayout.SOUTH);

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

    private JPanel createOpponentAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 50, 50), 2));
        panel.setBackground(new Color(30, 10, 10, 150));
        panel.setPreferredSize(new Dimension(0, 140));

        JPanel opponentInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        opponentInfoPanel.setOpaque(false);

        opponentNameLabel = new JLabel(opponentName);
        opponentNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        opponentNameLabel.setForeground(new Color(220, 50, 50));
        opponentInfoPanel.add(opponentNameLabel);

        activePlayerLabel = new JLabel("");
        activePlayerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        activePlayerLabel.setForeground(new Color(255, 200, 0));
        opponentInfoPanel.add(activePlayerLabel);

        // Counter displays
        opponentInfoPanel.add(createCounterDisplay("Authority", String.valueOf(opponentAuthority), new Color(220, 50, 50)));
        opponentInfoPanel.add(createCounterDisplay("Trade", "0", new Color(100, 150, 200)));
        opponentInfoPanel.add(createCounterDisplay("Damage", "0", new Color(255, 100, 100)));

        panel.add(opponentInfoPanel, BorderLayout.WEST);

        JPanel opponentCardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        opponentCardsPanel.setOpaque(false);
        String backImagePath = "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png";
        for (int i = 0; i < 5; i++) {
            JLabel cardLabel = createCardImageLabel(backImagePath, 60, 100);
            opponentCardsPanel.add(cardLabel);
        }

        panel.add(opponentCardsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCounterDisplay(String label, String value, Color color) {
        JPanel counterPanel = new JPanel(new BorderLayout(5, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
        };
        counterPanel.setOpaque(false);
        counterPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        counterPanel.setPreferredSize(new Dimension(100, 50));

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Arial", Font.BOLD, 11));
        labelText.setForeground(color);
        labelText.setHorizontalAlignment(JLabel.CENTER);
        counterPanel.add(labelText, BorderLayout.NORTH);

        JLabel valueText = new JLabel(value);
        valueText.setFont(new Font("Arial", Font.BOLD, 20));
        valueText.setForeground(color);
        valueText.setHorizontalAlignment(JLabel.CENTER);
        counterPanel.add(valueText, BorderLayout.CENTER);

        return counterPanel;
    }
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
        return deck.subList(0, 5);
    }
    private JPanel createTradePanel() {
        JPanel tradePanel = new JPanel(new BorderLayout(15, 15));
        tradePanel.setOpaque(false);

        // Title
        JLabel tradeTitle = new JLabel("Trade Row");
        tradeTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tradeTitle.setForeground(new Color(200, 200, 255));
        tradePanel.add(tradeTitle, BorderLayout.NORTH);

        // Center area: Trade row cards + Explorer deck side-by-side
        JPanel centerArea = new JPanel(new BorderLayout(20, 10));
        centerArea.setOpaque(false);

        // Trade row cards (larger)
        tradeRowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        tradeRowPanel.setOpaque(false);

        List<String> tradeRowCards = getRandomTradeRowCards(5);
        for (String cardPath : tradeRowCards) {
            JPanel cardPanel = createZoomableCardPanel(cardPath, 90, 150);
            tradeRowPanel.add(cardPanel);
        }
        centerArea.add(tradeRowPanel, BorderLayout.CENTER);

        // Explorer deck on the right
        JPanel explorerDeckPanel = createDeckDisplay("Explorer Deck", new Color(100, 150, 200),
                "StarRealms/public/SRCards/Explorer/explorer.png");
        explorerDeckPanel.setPreferredSize(new Dimension(140, 180));
        centerArea.add(explorerDeckPanel, BorderLayout.EAST);

        tradePanel.add(centerArea, BorderLayout.CENTER);

        // Bottom: Player and Opponent decks
        decksPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        decksPanel.setOpaque(false);

        JPanel hostDeckPanel = createDeckDisplay("Your Deck", new Color(100, 200, 100),
                "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png");
        hostDeckPanel.setPreferredSize(new Dimension(140, 100));
        decksPanel.add(hostDeckPanel);

        JPanel opponentDeckPanel = createDeckDisplay("Opponent Deck", new Color(220, 100, 100),
                "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png");
        opponentDeckPanel.setPreferredSize(new Dimension(140, 100));
        decksPanel.add(opponentDeckPanel);

        tradePanel.add(decksPanel, BorderLayout.SOUTH);
        return tradePanel;
    }

    private JPanel createDeckDisplay(String title, Color color, String backImagePath) {
        JPanel deckPanel = new JPanel(new BorderLayout(5, 8));
        deckPanel.setOpaque(false);
        deckPanel.setBorder(BorderFactory.createLineBorder(color, 3));
        deckPanel.setBackground(new Color(20, 20, 35, 150));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleLabel.setForeground(color);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        deckPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel cardAndCountPanel = new JPanel(new BorderLayout(8, 0));
        cardAndCountPanel.setOpaque(false);
        cardAndCountPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel cardPanel = createZoomableCardPanel(backImagePath, 50, 75);
        cardAndCountPanel.add(cardPanel, BorderLayout.WEST);

        JLabel countLabel = new JLabel("0 cards");
        countLabel.setFont(new Font("Arial", Font.BOLD, 18));
        countLabel.setForeground(color);
        countLabel.setHorizontalAlignment(JLabel.CENTER);
        countLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));

        if (title.contains("Your Deck")) {
            hostDeckCountLabel = countLabel;
        } else if (title.contains("Opponent Deck")) {
            opponentDeckCountLabel = countLabel;
        } else if (title.contains("Explorer")) {
            explorerCountLabel = countLabel;
        }

        cardAndCountPanel.add(countLabel, BorderLayout.CENTER);
        deckPanel.add(cardAndCountPanel, BorderLayout.CENTER);

        return deckPanel;
    }

    private JPanel createHostAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(100, 200, 255), 2));
        panel.setBackground(new Color(10, 20, 40, 150));
        panel.setPreferredSize(new Dimension(0, 140));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel hostInfoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        hostInfoPanel.setOpaque(false);

        JLabel hostNameLabel = new JLabel(hostUsername + " (You - Host)");
        hostNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        hostNameLabel.setForeground(new Color(100, 200, 255));
        hostInfoPanel.add(hostNameLabel);

        // Counter displays with better styling
        hostAuthorityLabel = new JLabel(String.valueOf(hostAuthority));
        hostAuthorityLabel.setFont(new Font("Arial", Font.BOLD, 28));
        hostAuthorityLabel.setForeground(new Color(100, 200, 255));
        hostInfoPanel.add(createCounterDisplay("Authority", String.valueOf(hostAuthority), new Color(100, 200, 255)));
        hostInfoPanel.add(createCounterDisplay("Trade", "0", new Color(100, 200, 255)));
        hostInfoPanel.add(createCounterDisplay("Damage", "0", new Color(255, 150, 150)));

        panel.add(hostInfoPanel, BorderLayout.WEST);
        hostHandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        hostHandPanel.setOpaque(false);

        panel.add(hostHandPanel, BorderLayout.CENTER);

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

        JLabel hostLabel = new JLabel(hostUsername + " (Host)");
        hostLabel.setFont(new Font("Arial", Font.BOLD, 18));
        hostLabel.setForeground(new Color(100, 200, 255));
        infoPanel.add(hostLabel);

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

    private JPanel createZoomableCardPanel(String cardPath, int baseWidth, int baseHeight) {
        JPanel cardPanel = new JPanel() {
            private ImageIcon baseIcon;
            private ImageIcon hoverIcon;

            {
                try {
                    File cardFile = new File(cardPath);
                    if (cardFile.exists()) {
                        ImageIcon icon = new ImageIcon(cardPath);
                        Image baseImage = icon.getImage().getScaledInstance(baseWidth, baseHeight, Image.SCALE_SMOOTH);
                        baseIcon = new ImageIcon(baseImage);

                        int hoverWidth = (int) (baseWidth * 1.6);
                        int hoverHeight = (int) (baseHeight * 1.6);
                        Image hoverImage = icon.getImage().getScaledInstance(hoverWidth, hoverHeight, Image.SCALE_SMOOTH);
                        hoverIcon = new ImageIcon(hoverImage);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                setPreferredSize(new Dimension(baseWidth, baseHeight));
                setBorder(BorderFactory.createLineBorder(new Color(200, 180, 0), 2));
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (hoverIcon != null) {
                            setPreferredSize(new Dimension((int)(baseWidth * 1.6), (int)(baseHeight * 1.6)));
                            repaint();
                            getParent().repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        setPreferredSize(new Dimension(baseWidth, baseHeight));
                        repaint();
                        getParent().repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon icon = getSize().width > baseWidth ? hoverIcon : baseIcon;
                if (icon != null) {
                    int x = (getWidth() - icon.getIconWidth()) / 2;
                    int y = (getHeight() - icon.getIconHeight()) / 2;
                    icon.paintIcon(this, g, x, y);
                }
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setLayout(null);
        return cardPanel;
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
        this.opponentName = name;
        if (opponentNameLabel != null) {
            opponentNameLabel.setText(name);
            opponentNameLabel.repaint();
        }
    }
    public void setHostAuthority(int authority) {
        this.hostAuthority = Math.max(0, authority);
        hostAuthorityLabel.setText(String.valueOf(hostAuthority));
        hostAuthorityLabel.repaint();
    }


    public void setOpponentAuthority(int authority) {
        this.opponentAuthority = Math.max(0, authority);
        opponentAuthorityLabel.setText(String.valueOf(opponentAuthority));
        opponentAuthorityLabel.repaint();
    }
    public int getHostAuthority() {
        return hostAuthority;
    }
    public int getOpponentAuthority() {
        return opponentAuthority;
    }


    public void updateGameState(GameState newGameState) {
        this.gameState = newGameState;
        updateTradeRow();
        updateDeckCounts();
        updateActivePlayerIndicator();
        displayHostHand(newGameState.getPlayerHand(hostUsername));
        System.out.println(gameState.getActivePlayer());
    }

    private void updateTradeRow() {
        if (gameState == null || tradeRowPanel == null) return;
        tradeRowPanel.removeAll();
        for (Card card : gameState.getTradeRow()) {
            JPanel cardPanel = createZoomableCardPanel(card.getImagePath(), 90, 150);
            tradeRowPanel.add(cardPanel);
        }
        tradeRowPanel.revalidate();
        tradeRowPanel.repaint();
    }

    private void updateDeckCounts() {
        if (gameState == null) return;

        if (hostDeckCountLabel != null) {
            int hostDeckCount = gameState.getPlayerDeckCount(hostUsername);
            hostDeckCountLabel.setText(hostDeckCount + " cards");
            hostDeckCountLabel.repaint();
        }

        if (opponentDeckCountLabel != null) {
            String opponentName = gameState.getPlayer1Name().equals(hostUsername) ?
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

    public void displayHostHand(List<Card> hand) {
        if (hostHandPanel == null) return;

        hostHandPanel.removeAll();
        for (Card card : hand) {
            JLabel cardLabel = createCardImageLabel(card.getImagePath(), 60, 100);
            hostHandPanel.add(cardLabel);
        }
        hostHandPanel.revalidate();
        hostHandPanel.repaint();
    }

    public void showDisconnectedMessage() {
        addChatMessage("\n[SYSTEM] Opponent disconnected");
        disableInput();
    }
}
