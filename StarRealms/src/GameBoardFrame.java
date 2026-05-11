import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.LineBorder;

/**
 * Client-side board view. Renders whatever GameState says and forwards user
 * input as GameAction objects via the action listener. Contains zero rules
 * logic — the server is authoritative.
 */
public class GameBoardFrame extends JFrame {
    private static final String CARD_BACK = "StarRealms/public/SRCards/Back of Card/2026-03-19-09-46-0001.png";

    private JTextArea chatArea;
    private JTextField chatInput;
    private JButton sendButton;
    private JButton playAllButton;
    private JButton endTurnButton;
    private final String username;
    private String opponentName = "Opponent";

    private Consumer<String> onMessageSentListener;
    private Consumer<GameAction> onActionListener;

    private final List<String> chatMessages = new ArrayList<>();

    private JLabel playerAuthorityValueLabel;
    private JLabel opponentAuthorityValueLabel;
    private JLabel tradeValueLabel;
    private JLabel damageValueLabel;
    private JLabel opponentNameLabel;
    private JLabel activePlayerLabel;
    private JLabel turnLabel;

    private GameState gameState;
    private JPanel tradeRowPanel;
    private JPanel playerHandPanel;
    private JPanel opponentHandPanel;
    private JPanel playerBasesPanel;
    private JPanel opponentBasesPanel;
    private JLabel playerDeckCountLabel;
    private JLabel opponentDeckCountLabel;
    private JLabel playerDiscardCountLabel;
    private JLabel opponentDiscardCountLabel;
    private JLabel explorerCountLabel;
    private JButton attackPlayerButton;

    public GameBoardFrame(String username) {
        this.username = username;
        setTitle("Star Realms — " + username);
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

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.add(createOpponentAreaPanel(), BorderLayout.NORTH);
        centerPanel.add(createTradePanel(), BorderLayout.CENTER);
        centerPanel.add(createPlayerAreaPanel(), BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(createRightPanel(), BorderLayout.EAST);

        getContentPane().add(mainPanel);
        setVisible(true);
    }

    private void paintStarfield(Graphics g) {
        Random rand = new Random(42);
        int w = getWidth(), h = getHeight();
        for (int i = 0; i < 200; i++) {
            int x = rand.nextInt(w), y = rand.nextInt(h);
            int b = 100 + rand.nextInt(155);
            g.setColor(new Color(b, b, b));
            g.fillOval(x, y, 2, 2);
        }
    }

    private JPanel createOpponentAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(220, 50, 50), 2));
        panel.setPreferredSize(new Dimension(0, 260));

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        info.setOpaque(false);

        opponentNameLabel = new JLabel(opponentName);
        opponentNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        opponentNameLabel.setForeground(new Color(220, 50, 50));
        info.add(opponentNameLabel);

        activePlayerLabel = new JLabel("");
        activePlayerLabel.setFont(new Font("Arial", Font.BOLD, 12));
        activePlayerLabel.setForeground(new Color(255, 200, 0));
        info.add(activePlayerLabel);

        opponentAuthorityValueLabel = new JLabel("50");
        info.add(createCounterDisplay("Authority", opponentAuthorityValueLabel, new Color(220, 50, 50)));

        panel.add(info, BorderLayout.WEST);

        // Right side: bases stacked above hand.
        JPanel rightSide = new JPanel();
        rightSide.setLayout(new BoxLayout(rightSide, BoxLayout.Y_AXIS));
        rightSide.setOpaque(false);

        opponentBasesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        opponentBasesPanel.setOpaque(false);
        opponentBasesPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 80, 80), 1),
                "Opponent Bases (click to attack)",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.PLAIN, 11),
                new Color(220, 120, 120)));
        opponentBasesPanel.setPreferredSize(new Dimension(0, 100));
        rightSide.add(opponentBasesPanel);

        opponentHandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        opponentHandPanel.setOpaque(false);
        for (int i = 0; i < 5; i++) {
            opponentHandPanel.add(CardComponentFactory.createImageLabel(CARD_BACK, 70, 110, false));
        }
        rightSide.add(opponentHandPanel);

        panel.add(rightSide, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createCounterDisplay(String label, JLabel valueLabel, Color color) {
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
        counterPanel.setPreferredSize(new Dimension(100, 60));

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Arial", Font.BOLD, 11));
        labelText.setForeground(color);
        labelText.setHorizontalAlignment(JLabel.CENTER);
        counterPanel.add(labelText, BorderLayout.NORTH);

        valueLabel.setFont(new Font("Arial", Font.BOLD, 22));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        counterPanel.add(valueLabel, BorderLayout.CENTER);
        return counterPanel;
    }

    private JPanel createTradePanel() {
        JPanel tradePanel = new JPanel(new BorderLayout(15, 15));
        tradePanel.setOpaque(false);

        JLabel tradeTitle = new JLabel("Trade Row");
        tradeTitle.setFont(new Font("Arial", Font.BOLD, 18));
        tradeTitle.setForeground(new Color(200, 200, 255));
        tradePanel.add(tradeTitle, BorderLayout.NORTH);

        JPanel centerArea = new JPanel(new BorderLayout(20, 10));
        centerArea.setOpaque(false);

        tradeRowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        tradeRowPanel.setOpaque(false);
        centerArea.add(tradeRowPanel, BorderLayout.CENTER);

        JPanel explorerDeckPanel = createExplorerDisplay();
        explorerDeckPanel.setPreferredSize(new Dimension(160, 200));
        centerArea.add(explorerDeckPanel, BorderLayout.EAST);

        tradePanel.add(centerArea, BorderLayout.CENTER);

        JPanel bottomDecks = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        bottomDecks.setOpaque(false);

        bottomDecks.add(createPlayerDeckDisplay("Your Deck", "Your Discard",
                new Color(100, 200, 100), true));
        bottomDecks.add(createPlayerDeckDisplay("Opponent Deck", "Opponent Discard",
                new Color(220, 100, 100), false));

        tradePanel.add(bottomDecks, BorderLayout.SOUTH);
        return tradePanel;
    }

    private JPanel createExplorerDisplay() {
        JPanel deckPanel = new JPanel(new BorderLayout(5, 5));
        deckPanel.setOpaque(false);
        deckPanel.setBorder(BorderFactory.createLineBorder(new Color(100, 150, 200), 3));

        JLabel titleLabel = new JLabel("Explorer (2)");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleLabel.setForeground(new Color(100, 150, 200));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        deckPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel cardLabel = CardComponentFactory.createImageLabel(
                "StarRealms/public/SRCards/Explorer/explorer.png", 80, 120, true);
        cardLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (canAct()) sendAction(new GameAction(GameAction.Type.BUY_CARD, username, "Explorer", true));
            }
        });
        deckPanel.add(cardLabel, BorderLayout.CENTER);

        explorerCountLabel = new JLabel("∞");
        explorerCountLabel.setForeground(new Color(100, 150, 200));
        explorerCountLabel.setHorizontalAlignment(JLabel.CENTER);
        explorerCountLabel.setFont(new Font("Arial", Font.BOLD, 12));
        deckPanel.add(explorerCountLabel, BorderLayout.SOUTH);
        return deckPanel;
    }

    private JPanel createPlayerDeckDisplay(String deckTitle, String discardTitle,
                                           Color color, boolean isCurrentPlayer) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.X_AXIS));
        wrapper.setOpaque(false);

        JPanel deckPile = new JPanel(new BorderLayout(0, 5));
        deckPile.setOpaque(false);
        deckPile.setBorder(BorderFactory.createLineBorder(color, 2));
        deckPile.setPreferredSize(new Dimension(120, 160));

        JLabel deckLabel = new JLabel(deckTitle);
        deckLabel.setFont(new Font("Arial", Font.BOLD, 11));
        deckLabel.setForeground(color);
        deckLabel.setHorizontalAlignment(JLabel.CENTER);
        deckPile.add(deckLabel, BorderLayout.NORTH);

        JLabel deckCard = CardComponentFactory.createImageLabel(CARD_BACK, 70, 110, false);
        deckCard.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (isCurrentPlayer) {
            deckCard.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { showOwnDeck(); }
            });
        }
        deckPile.add(deckCard, BorderLayout.CENTER);

        JLabel deckCount = new JLabel("0");
        deckCount.setForeground(color);
        deckCount.setHorizontalAlignment(JLabel.CENTER);
        deckCount.setFont(new Font("Arial", Font.BOLD, 14));
        deckPile.add(deckCount, BorderLayout.SOUTH);

        JPanel discardPile = new JPanel(new BorderLayout(0, 5));
        discardPile.setOpaque(false);
        discardPile.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        discardPile.setPreferredSize(new Dimension(120, 160));

        JLabel discardLabel = new JLabel(discardTitle);
        discardLabel.setFont(new Font("Arial", Font.BOLD, 11));
        discardLabel.setForeground(color.darker());
        discardLabel.setHorizontalAlignment(JLabel.CENTER);
        discardPile.add(discardLabel, BorderLayout.NORTH);

        JLabel discardCard = new JLabel("Empty", JLabel.CENTER);
        discardCard.setForeground(Color.WHITE);
        discardCard.setOpaque(true);
        discardCard.setBackground(new Color(40, 40, 60));
        discardCard.setBorder(new LineBorder(color.darker(), 1));
        discardCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (isCurrentPlayer) {
            discardCard.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { showOwnDiscard(); }
            });
        }
        discardPile.add(discardCard, BorderLayout.CENTER);

        JLabel discardCount = new JLabel("0");
        discardCount.setForeground(color.darker());
        discardCount.setHorizontalAlignment(JLabel.CENTER);
        discardCount.setFont(new Font("Arial", Font.BOLD, 14));
        discardPile.add(discardCount, BorderLayout.SOUTH);

        wrapper.add(deckPile);
        wrapper.add(Box.createHorizontalStrut(8));
        wrapper.add(discardPile);

        if (isCurrentPlayer) {
            playerDeckCountLabel = deckCount;
            playerDiscardCountLabel = discardCount;
        } else {
            opponentDeckCountLabel = deckCount;
            opponentDiscardCountLabel = discardCount;
        }
        return wrapper;
    }

    private JPanel createPlayerAreaPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createLineBorder(new Color(100, 255, 100), 2));
        panel.setPreferredSize(new Dimension(0, 280));

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        info.setOpaque(false);

        JLabel playerNameLabel = new JLabel(username + " (You)");
        playerNameLabel.setFont(new Font("Arial", Font.BOLD, 20));
        playerNameLabel.setForeground(new Color(100, 255, 100));
        info.add(playerNameLabel);

        playerAuthorityValueLabel = new JLabel("50");
        info.add(createCounterDisplay("Authority", playerAuthorityValueLabel, new Color(100, 255, 100)));

        tradeValueLabel = new JLabel("0");
        info.add(createCounterDisplay("Trade", tradeValueLabel, new Color(100, 200, 255)));

        damageValueLabel = new JLabel("0");
        info.add(createCounterDisplay("Damage", damageValueLabel, new Color(255, 150, 150)));

        panel.add(info, BorderLayout.WEST);

        JPanel rightSide = new JPanel();
        rightSide.setLayout(new BoxLayout(rightSide, BoxLayout.Y_AXIS));
        rightSide.setOpaque(false);

        playerBasesPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        playerBasesPanel.setOpaque(false);
        playerBasesPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(80, 180, 80), 1),
                "Your Bases (stay between turns)",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.PLAIN, 11),
                new Color(120, 220, 120)));
        playerBasesPanel.setPreferredSize(new Dimension(0, 100));
        rightSide.add(playerBasesPanel);

        playerHandPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        playerHandPanel.setOpaque(false);
        rightSide.add(playerHandPanel);

        panel.add(rightSide, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(280, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel youLabel = new JLabel(username + " (You)");
        youLabel.setFont(new Font("Arial", Font.BOLD, 18));
        youLabel.setForeground(new Color(100, 255, 100));
        youLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(youLabel);

        turnLabel = new JLabel("Turn 1");
        turnLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        turnLabel.setForeground(Color.WHITE);
        turnLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(turnLabel);

        infoPanel.add(Box.createVerticalStrut(15));

        playAllButton = new JButton("PLAY ALL");
        playAllButton.setFont(new Font("Arial", Font.BOLD, 14));
        playAllButton.setBackground(new Color(70, 110, 70));
        playAllButton.setForeground(Color.WHITE);
        playAllButton.setBorder(new LineBorder(Color.GRAY, 2));
        playAllButton.setMaximumSize(new Dimension(250, 40));
        playAllButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        playAllButton.addActionListener(e -> {
            if (canAct()) sendAction(new GameAction(GameAction.Type.PLAY_ALL, username));
        });
        infoPanel.add(playAllButton);

        infoPanel.add(Box.createVerticalStrut(8));

        attackPlayerButton = new JButton("ATTACK OPPONENT");
        attackPlayerButton.setFont(new Font("Arial", Font.BOLD, 14));
        attackPlayerButton.setBackground(new Color(180, 60, 30));
        attackPlayerButton.setForeground(Color.WHITE);
        attackPlayerButton.setBorder(new LineBorder(Color.GRAY, 2));
        attackPlayerButton.setMaximumSize(new Dimension(250, 40));
        attackPlayerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        attackPlayerButton.setToolTipText(
                "Spend ALL current damage on the opponent. Outposts must be destroyed first.");
        attackPlayerButton.addActionListener(e -> {
            if (canAct() && gameState != null
                    && !gameState.opponentHasOutposts(username)
                    && gameState.getCurrentDamage() > 0) {
                sendAction(new GameAction(GameAction.Type.ATTACK_PLAYER, username));
            }
        });
        infoPanel.add(attackPlayerButton);

        infoPanel.add(Box.createVerticalStrut(8));

        endTurnButton = new JButton("END TURN");
        endTurnButton.setFont(new Font("Arial", Font.BOLD, 14));
        endTurnButton.setBackground(new Color(140, 60, 60));
        endTurnButton.setForeground(Color.WHITE);
        endTurnButton.setBorder(new LineBorder(Color.GRAY, 2));
        endTurnButton.setMaximumSize(new Dimension(250, 40));
        endTurnButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        endTurnButton.addActionListener(e -> {
            if (canAct()) sendAction(new GameAction(GameAction.Type.END_TURN, username));
        });
        infoPanel.add(endTurnButton);

        rightPanel.add(infoPanel, BorderLayout.NORTH);
        rightPanel.add(createChatPanel(), BorderLayout.CENTER);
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
        chatInput.addActionListener(this::onSendMessage);
        inputPanel.add(chatInput, BorderLayout.CENTER);

        sendButton = new JButton("Send");
        sendButton.setBackground(new Color(0, 120, 215));
        sendButton.setForeground(Color.WHITE);
        sendButton.addActionListener(this::onSendMessage);
        inputPanel.add(sendButton, BorderLayout.EAST);

        chatPanel.add(inputPanel, BorderLayout.SOUTH);
        return chatPanel;
    }


    private void onSendMessage(ActionEvent e) {
        String message = chatInput.getText().trim();
        if (!message.isEmpty()) {
            chatInput.setText("");
            if (onMessageSentListener != null) onMessageSentListener.accept(message);
        }
    }
    public void addChatMessage(String message) {
        chatMessages.add(message);
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }
    public void setOnMessageSentListener(Consumer<String> listener) { this.onMessageSentListener = listener; }
    public void setOnActionListener(Consumer<GameAction> l) { this.onActionListener = l; }
    public void disableInput() { chatInput.setEnabled(false); sendButton.setEnabled(false); }
    public void showDisconnectedMessage() { addChatMessage("\n[SYSTEM] Disconnected from server"); disableInput(); }
    public void setOpponentName(String name) {
        this.opponentName = name;
        if (opponentNameLabel != null) {
            opponentNameLabel.setText(name);
            opponentNameLabel.repaint();
        }
    }
    public String getOpponentName() { return opponentName; }

    private boolean canAct() {
        return gameState != null && username.equals(gameState.getActivePlayer());
    }
    private void sendAction(GameAction a) {
        if (onActionListener != null) onActionListener.accept(a);
    }


    public void updateGameState(GameState newGameState) {
        this.gameState = newGameState;
        SwingUtilities.invokeLater(() -> {
            updateTradeRow();
            updatePlayerHand();
            updateOpponentHand();
            updatePlayerBases();
            updateOpponentBases();
            updateDeckCounts();
            updateAuthorityAndPools();
            updateActivePlayerIndicator();
            updateTurnIndicator();
            updateAttackButton();
            maybeShowGameOver();
        });
    }

    private void updateTradeRow() {
        if (gameState == null || tradeRowPanel == null) return;
        tradeRowPanel.removeAll();
        for (Card card : gameState.getTradeRow()) {
            JLabel cardComp = CardComponentFactory.createCardComponent(card, 100, 160, true);
            cardComp.setCursor(new Cursor(Cursor.HAND_CURSOR));
            String name = card.getName();
            cardComp.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (canAct()) sendAction(new GameAction(GameAction.Type.BUY_CARD, username, name, false));
                }
            });
            tradeRowPanel.add(cardComp);
        }
        tradeRowPanel.revalidate();
        tradeRowPanel.repaint();
    }

    private void updatePlayerHand() {
        if (playerHandPanel == null || gameState == null) return;
        playerHandPanel.removeAll();
        for (Card card : gameState.getPlayerHand(username)) {
            JLabel comp = CardComponentFactory.createCardComponent(card, 80, 130, true);
            comp.setCursor(new Cursor(Cursor.HAND_CURSOR));
            String name = card.getName();
            comp.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (canAct()) sendAction(new GameAction(GameAction.Type.PLAY_CARD, username, name));
                }
            });
            playerHandPanel.add(comp);
        }
        playerHandPanel.revalidate();
        playerHandPanel.repaint();
    }

    private void updateOpponentHand() {
        if (opponentHandPanel == null || gameState == null) return;
        opponentHandPanel.removeAll();
        String oppName = oppName();
        int handSize = gameState.getPlayerHand(oppName).size();
        for (int i = 0; i < handSize; i++) {
            opponentHandPanel.add(CardComponentFactory.createImageLabel(CARD_BACK, 70, 110, false));
        }
        opponentHandPanel.revalidate();
        opponentHandPanel.repaint();
    }

    /**
     * Render the opponent's bases. Outposts (which gate everything else) are
     * shown with a yellow border; bases that can also be attacked are shown
     * with a normal border. A red overlay number shows the HP / required
     * damage to destroy. Clicking a card that can currently be destroyed
     * sends an ATTACK_BASE action.
     */
    private void updateOpponentBases() {
        if (opponentBasesPanel == null || gameState == null) return;
        opponentBasesPanel.removeAll();
        String oppName = oppName();
        List<Card> bases = gameState.getPlayerBases(oppName);
        boolean oppHasOutposts = gameState.opponentHasOutposts(username);

        for (Card base : bases) {
            int hp = gameState.getBaseHealth(base);
            boolean isOutpost = base.getCardType() == Card.CardType.OUTPOST;
            // Targetable only if either (a) it's an outpost, OR (b) there are no
            // outposts. AND current damage is enough.
            boolean isTargetable = canAct()
                    && gameState.getCurrentDamage() >= hp
                    && (isOutpost || !oppHasOutposts);

            JLabel comp = CardComponentFactory.createCardComponent(base, 90, 130, true);
            comp.setBorder(BorderFactory.createLineBorder(
                    isOutpost ? new Color(255, 200, 60) : new Color(200, 80, 80),
                    isTargetable ? 3 : 1));
            String tip;
            if (!canAct()) {
                tip = "Not your turn";
            } else if (gameState.getCurrentDamage() < hp) {
                tip = "Need " + hp + " damage (you have " + gameState.getCurrentDamage() + ")";
            } else if (oppHasOutposts && !isOutpost) {
                tip = "Outposts must be destroyed first";
            } else {
                tip = "Click to destroy (costs " + hp + " damage)";
            }
            comp.setToolTipText("<html><b>" + base.getName() + "</b>"
                    + (isOutpost ? " — Outpost" : " — Base")
                    + "<br>HP: " + hp + "<br>" + tip + "</html>");
            comp.setCursor(new Cursor(Cursor.HAND_CURSOR));
            final String name = base.getName();
            comp.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!canAct()) return;
                    if (gameState.getCurrentDamage() < hp) {
                        JOptionPane.showMessageDialog(GameBoardFrame.this,
                                "Not enough damage. Need " + hp + ", have "
                                        + gameState.getCurrentDamage() + ".",
                                "Cannot attack", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (oppHasOutposts && !isOutpost) {
                        JOptionPane.showMessageDialog(GameBoardFrame.this,
                                "You must destroy all of " + oppName
                                        + "'s outposts first.",
                                "Cannot attack base", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    sendAction(new GameAction(GameAction.Type.ATTACK_BASE, username, name));
                }
            });
            opponentBasesPanel.add(comp);
        }
        if (bases.isEmpty()) {
            JLabel empty = new JLabel("(no bases)");
            empty.setForeground(new Color(140, 140, 160));
            empty.setFont(new Font("Arial", Font.ITALIC, 11));
            opponentBasesPanel.add(empty);
        }
        opponentBasesPanel.revalidate();
        opponentBasesPanel.repaint();
    }

    private void updatePlayerBases() {
        if (playerBasesPanel == null || gameState == null) return;
        playerBasesPanel.removeAll();
        List<Card> bases = gameState.getPlayerBases(username);
        for (Card base : bases) {
            int hp = gameState.getBaseHealth(base);
            boolean isOutpost = base.getCardType() == Card.CardType.OUTPOST;
            JLabel comp = CardComponentFactory.createCardComponent(base, 90, 130, true);
            comp.setBorder(BorderFactory.createLineBorder(
                    isOutpost ? new Color(255, 200, 60) : new Color(80, 200, 80), 2));
            comp.setToolTipText("<html><b>" + base.getName() + "</b>"
                    + (isOutpost ? " — Outpost" : " — Base")
                    + "<br>HP: " + hp + "</html>");
            playerBasesPanel.add(comp);
        }
        if (bases.isEmpty()) {
            JLabel empty = new JLabel("(no bases)");
            empty.setForeground(new Color(140, 140, 160));
            empty.setFont(new Font("Arial", Font.ITALIC, 11));
            playerBasesPanel.add(empty);
        }
        playerBasesPanel.revalidate();
        playerBasesPanel.repaint();
    }

    private void updateAttackButton() {
        if (attackPlayerButton == null || gameState == null) return;
        boolean canAttackPlayer = canAct()
                && !gameState.opponentHasOutposts(username)
                && gameState.getCurrentDamage() > 0;
        attackPlayerButton.setEnabled(canAttackPlayer);
        if (!canAct()) {
            attackPlayerButton.setToolTipText("Not your turn");
        } else if (gameState.opponentHasOutposts(username)) {
            attackPlayerButton.setToolTipText("Destroy opponent's outposts first");
        } else if (gameState.getCurrentDamage() <= 0) {
            attackPlayerButton.setToolTipText("No damage to spend");
        } else {
            attackPlayerButton.setToolTipText("Spend all " + gameState.getCurrentDamage()
                    + " damage on the opponent");
        }
    }

    private boolean gameOverShown = false;
    private void maybeShowGameOver() {
        if (gameState == null || !gameState.isGameOver() || gameOverShown) return;
        gameOverShown = true;
        String winner = gameState.getWinner();
        String msg = (winner != null && winner.equals(username))
                ? "YOU WIN!\n\nYou reduced " + oppName() + "'s authority to 0."
                : (winner != null ? winner + " wins.\n\nYour authority hit 0." : "Game over.");
        JOptionPane.showMessageDialog(this, msg, "Game Over",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String oppName() {
        if (gameState == null) return opponentName;
        return gameState.getPlayer1Name().equals(username)
                ? gameState.getPlayer2Name() : gameState.getPlayer1Name();
    }

    private void updateDeckCounts() {
        if (gameState == null) return;
        if (playerDeckCountLabel != null) {
            playerDeckCountLabel.setText(gameState.getPlayerDeckCount(username) + " cards");
        }
        if (playerDiscardCountLabel != null) {
            playerDiscardCountLabel.setText(gameState.getPlayerDiscardCount(username) + " cards");
        }
        String oppName = oppName();
        if (opponentDeckCountLabel != null) {
            opponentDeckCountLabel.setText(gameState.getPlayerDeckCount(oppName) + " cards");
        }
        if (opponentDiscardCountLabel != null) {
            opponentDiscardCountLabel.setText(gameState.getPlayerDiscardCount(oppName) + " cards");
        }
        if (explorerCountLabel != null) explorerCountLabel.setText("∞");
    }

    private void updateAuthorityAndPools() {
        if (gameState == null) return;
        if (playerAuthorityValueLabel != null)
            playerAuthorityValueLabel.setText(String.valueOf(gameState.getPlayerAuthority(username)));
        if (opponentAuthorityValueLabel != null)
            opponentAuthorityValueLabel.setText(String.valueOf(gameState.getPlayerAuthority(oppName())));
        if (tradeValueLabel != null)
            tradeValueLabel.setText(String.valueOf(canAct() ? gameState.getCurrentTrade() : 0));
        if (damageValueLabel != null)
            damageValueLabel.setText(String.valueOf(canAct() ? gameState.getCurrentDamage() : 0));
    }

    private void updateActivePlayerIndicator() {
        if (gameState == null || activePlayerLabel == null) return;
        boolean opponentIsActive = gameState.getActivePlayer().equals(oppName());
        activePlayerLabel.setText(opponentIsActive ? "(ACTIVE)" : "");
        activePlayerLabel.repaint();

        boolean myTurn = canAct();
        if (playAllButton != null) playAllButton.setEnabled(myTurn);
        if (endTurnButton != null) endTurnButton.setEnabled(myTurn);
    }

    private void updateTurnIndicator() {
        if (gameState == null || turnLabel == null) return;
        turnLabel.setText("Turn " + gameState.getTurn());
    }

    private void showOwnDeck() {
        if (gameState == null) return;
        List<Card> all = gameState.getAllPlayerCards(username);
        CardComponentFactory.showCardListDialog(this, "Your Cards", all);
    }
    private void showOwnDiscard() {
        if (gameState == null) return;
        CardComponentFactory.showCardListDialog(this, "Your Discard Pile",
                gameState.getPlayerDiscard(username));
    }

    public void setPlayerAuthority(int authority) {
        if (playerAuthorityValueLabel != null) playerAuthorityValueLabel.setText(String.valueOf(authority));
    }
    public void setOpponentAuthority(int authority) {
        if (opponentAuthorityValueLabel != null) opponentAuthorityValueLabel.setText(String.valueOf(authority));
    }
    public int getPlayerAuthority() {
        return gameState == null ? 50 : gameState.getPlayerAuthority(username);
    }
    public int getOpponentAuthority() {
        return gameState == null ? 50 : gameState.getPlayerAuthority(oppName());
    }
}
