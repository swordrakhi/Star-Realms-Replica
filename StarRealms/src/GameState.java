import java.io.File;
import java.io.Serializable;
import java.util.*;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Card> tradeDeck;
    private List<Card> tradeRow;
    private static final int TRADE_ROW_SIZE = 5;
    private Card explorerCard;
    private int explorerCount = Integer.MAX_VALUE;
    private String player1Name;
    private String player2Name;

    private List<Card> player1Hand;
    private List<Card> player1Deck;
    private List<Card> player1Discard;

    private List<Card> player2Hand;
    private List<Card> player2Deck;
    private List<Card> player2Discard;
    private int player1Authority = 50;
    private int player2Authority = 50;
    private List<Card> scrapPile;
    private String activePlayer;
    private boolean gameStarted = false;
    private int turn = 0;
    private static final int SCOUT_COUNT = 8;
    private static final int VIPER_COUNT = 2;
    private static final int INITIAL_HAND_DRAW_P1 = 3;
    private static final int INITIAL_HAND_DRAW_P2 = 5;
    private static final int REGULAR_HAND_DRAW = 5;

    public GameState() {
        tradeDeck = new ArrayList<>();
        tradeRow = new ArrayList<>();
        player1Hand = new ArrayList<>();
        player1Deck = new ArrayList<>();
        player1Discard = new ArrayList<>();
        player2Hand = new ArrayList<>();
        player2Deck = new ArrayList<>();
        player2Discard = new ArrayList<>();
        scrapPile = new ArrayList<>();
    }
    public void initializeGame(String p1Name, String p2Name) {
        this.player1Name = p1Name;
        this.player2Name = p2Name;
        this.activePlayer = p1Name;

        // Initialize all card data (classifications and abilities)
        CardRegistry.initializeAll();

        this.explorerCard = new Card("Explorer", 2, Card.CardType.EXPLORER,
                "Always available to purchase", "public/SRCards/Explorer/explorer.png");
        initializePlayerDeck(player1Deck, player1Discard);
        initializePlayerDeck(player2Deck, player2Discard);
        initializeTradeDeck();
        shuffleTradeDeck();
        dealInitialTradeRow();
        drawInitialHand(player1Hand, player1Deck, INITIAL_HAND_DRAW_P1);
        drawInitialHand(player2Hand, player2Deck, INITIAL_HAND_DRAW_P2);

        gameStarted = true;
        turn = 1;
    }

    private void initializePlayerDeck(List<Card> deck, List<Card> discard) {
        for (int i = 0; i < SCOUT_COUNT; i++) {
            deck.add(CardFactory.createScout());
        }
        for (int i = 0; i < VIPER_COUNT; i++) {
            deck.add(CardFactory.createViper());
        }
        Collections.shuffle(deck);
    }

    private void initializeTradeDeck() {
        String[] shipPaths = getAvailableShipPaths();
        int cardsPerImage = 80 / Math.min(shipPaths.length, 80);
        for (String path : shipPaths) {
            String cardName = extractCardName(path);
            for (int i = 0; i < cardsPerImage && tradeDeck.size() < 80; i++) {
                Card.CardType cardType = CardClassifier.getCardType(cardName);
                Card card = new Card(cardName, getCardCost(cardName), cardType,
                        "Trade card", path);
                CardAbilityMapper.applyAbilitiesToCard(card);
                tradeDeck.add(card);
            }
        }
        while (tradeDeck.size() < 80) {
            String cardName = "Ship";
            Card.CardType cardType = CardClassifier.getCardType(cardName);
            Card card = new Card(cardName, 1, cardType, "Trade card",
                    shipPaths[tradeDeck.size() % shipPaths.length]);
            CardAbilityMapper.applyAbilitiesToCard(card);
            tradeDeck.add(card);
        }
    }

    private String[] getAvailableShipPaths() {
        // Dynamically scan the Ships directory
        List<String> paths = new ArrayList<>();
        File shipsDir = new File("StarRealms/public/SRCards/Ships");
        if (shipsDir.exists() && shipsDir.isDirectory()) {
            File[] files = shipsDir.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
            if (files != null) {
                for (File f : files) paths.add(f.getPath());
            }
        }
        // Fallback
        if (paths.isEmpty()) {
            for (int i = 1; i <= 10; i++)
                paths.add(String.format("StarRealms/public/SRCards/Ships/2026-03-23-09-12-%04d.png", i));
        }
        return paths.toArray(new String[0]);
    }

    private String extractCardName(String path) {
        String[] parts = path.split("/");
        String filename = parts[parts.length - 1];
        return filename.replace(".png", "").replace("2026-03-23-09-12-", "Ship ");
    }

    private int getCardCost(String cardName) {
        return CardCostMapper.getCost(cardName);
    }

    private void shuffleTradeDeck() {
        Collections.shuffle(tradeDeck);
    }

    private void dealInitialTradeRow() {
        for (int i = 0; i < TRADE_ROW_SIZE && !tradeDeck.isEmpty(); i++) {
            tradeRow.add(tradeDeck.remove(0));
        }
    }

    private void drawInitialHand(List<Card> hand, List<Card> deck, int cardsToDraw) {
        for (int i = 0; i < cardsToDraw && !deck.isEmpty(); i++) {
            hand.add(deck.remove(0));
        }
    }
    public void refreshTradeRow(Card boughtCard) {
        tradeRow.remove(boughtCard);
        if (!tradeDeck.isEmpty()) {
            tradeRow.add(tradeDeck.remove(0));
        }
    }
    public void endTurn() {
        activePlayer = activePlayer.equals(player1Name) ? player2Name : player1Name;
        turn++;
        List<Card> activeHand = activePlayer.equals(player1Name) ? player1Hand : player2Hand;
        List<Card> activeDeck = activePlayer.equals(player1Name) ? player1Deck : player2Deck;
        drawInitialHand(activeHand, activeDeck, REGULAR_HAND_DRAW);
    }
    public List<Card> getTradeRow() {
        return new ArrayList<>(tradeRow);
    }

    public Card getExplorerCard() {
        return explorerCard;
    }

    public List<Card> getPlayerHand(String playerName) {
        if (playerName.equals(player1Name)) {
            return new ArrayList<>(player1Hand);
        } else if (playerName.equals(player2Name)) {
            return new ArrayList<>(player2Hand);
        }
        return new ArrayList<>();
    }

    public List<Card> getPlayerDeck(String playerName) {
        if (playerName.equals(player1Name)) {
            return new ArrayList<>(player1Deck);
        } else if (playerName.equals(player2Name)) {
            return new ArrayList<>(player2Deck);
        }
        return new ArrayList<>();
    }

    public int getPlayerDeckCount(String playerName) {
        return getPlayerDeck(playerName).size();
    }

    public int getPlayerAuthority(String playerName) {
        if (playerName.equals(player1Name)) {
            return player1Authority;
        } else if (playerName.equals(player2Name)) {
            return player2Authority;
        }
        return 50;
    }

    public void setPlayerAuthority(String playerName, int authority) {
        if (playerName.equals(player1Name)) {
            player1Authority = authority;
        } else if (playerName.equals(player2Name)) {
            player2Authority = authority;
        }
    }

    public String getActivePlayer() {
        return activePlayer;
    }

    public String getPlayer1Name() {
        return player1Name;
    }

    public String getPlayer2Name() {
        return player2Name;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public List<Card> getTradeDeck() {
        return new ArrayList<>(tradeDeck);
    }

    public int getTradeDeckCount() {
        return tradeDeck.size();
    }
}
