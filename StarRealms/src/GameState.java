import java.io.Serializable;
import java.util.*;

/**
 * Authoritative state for a 2-player Star Realms-style game.
 *
 * GameState owns ALL of the rules logic: deck building from the registry,
 * shuffling, drawing, playing cards (which awards trade and damage),
 * buying cards (which spends trade and refills the row), turn ending, etc.
 *
 * The board frames are pure views — they read from this object and never
 * mutate it directly. The server applies actions via applyAction() and
 * broadcasts the resulting state.
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 2L;

    // ---- trade row / decks ----
    private List<Card> tradeDeck;
    private List<Card> tradeRow;
    private static final int TRADE_ROW_SIZE = 5;
    private Card explorerCard;
    private int explorerCount = Integer.MAX_VALUE;

    // ---- players ----
    private String player1Name;
    private String player2Name;

    private List<Card> player1Hand;
    private List<Card> player1Deck;
    private List<Card> player1Discard;
    private List<Card> player1InPlay;

    private List<Card> player2Hand;
    private List<Card> player2Deck;
    private List<Card> player2Discard;
    private List<Card> player2InPlay;

    private int player1Authority = 50;
    private int player2Authority = 50;

    // Per-turn pools for the active player (reset each turn end).
    private int currentTrade = 0;
    private int currentDamage = 0;

    private List<Card> scrapPile;
    private String activePlayer;
    private boolean gameStarted = false;
    private int turn = 0;

    // ---- constants ----
    private static final int SCOUT_COUNT = 8;
    private static final int VIPER_COUNT = 2;
    // Star Realms: P1 draws 3 on their first turn (handicap for going first),
    // P2 draws 5. We deal P1's 3 here at init; P2's 5 is dealt the first time
    // the turn flips to them via endTurn(), so P2 can never have a "stale"
    // hand sitting around before their turn.
    private static final int INITIAL_HAND_DRAW_P1 = 3;
    private static final int REGULAR_HAND_DRAW = 5;

    // How many copies of each registered (non-starter) card to put in the
    // trade deck. Star Realms uses 3 of most cards.
    private static final int COPIES_PER_REGISTRY_CARD = 3;

    public GameState() {
        tradeDeck = new ArrayList<>();
        tradeRow = new ArrayList<>();
        player1Hand = new ArrayList<>();
        player1Deck = new ArrayList<>();
        player1Discard = new ArrayList<>();
        player1InPlay = new ArrayList<>();
        player2Hand = new ArrayList<>();
        player2Deck = new ArrayList<>();
        player2Discard = new ArrayList<>();
        player2InPlay = new ArrayList<>();
        scrapPile = new ArrayList<>();
    }

    public void initializeGame(String p1Name, String p2Name) {
        this.player1Name = p1Name;
        this.player2Name = p2Name;
        this.activePlayer = p1Name;
        CardRegistry.initializeAll();

        this.explorerCard = CardFactory.createExplorer();

        initializePlayerDeck(player1Deck);
        initializePlayerDeck(player2Deck);

        initializeTradeDeck();
        Collections.shuffle(tradeDeck);
        dealInitialTradeRow();

        drawCards(player1Hand, player1Deck, player1Discard, INITIAL_HAND_DRAW_P1);
        // P2 gets their hand the moment their turn starts (handled in endTurn).

        gameStarted = true;
        turn = 1;
        currentTrade = 0;
        currentDamage = 0;
    }

    private void initializePlayerDeck(List<Card> deck) {
        for (int i = 0; i < SCOUT_COUNT; i++) deck.add(CardFactory.createScout());
        for (int i = 0; i < VIPER_COUNT; i++) deck.add(CardFactory.createViper());
        Collections.shuffle(deck);
    }

    /**
     * Build the trade deck from EVERY card registered in CardRegistry. This
     * means the trade deck is driven by the registry, not by file scanning.
     * A new card added to CardRegistry automatically appears in the deck.
     */
    private void initializeTradeDeck() {
        Set<String> registered = CardClassifier.getRegisteredCards();
        for (String name : registered) {
            for (int i = 0; i < COPIES_PER_REGISTRY_CARD; i++) {
                Card c = CardFactory.createFromRegistry(name);
                if (c != null) tradeDeck.add(c);
            }
        }
    }

    private void dealInitialTradeRow() {
        for (int i = 0; i < TRADE_ROW_SIZE && !tradeDeck.isEmpty(); i++) {
            tradeRow.add(tradeDeck.remove(0));
        }
    }

    /**
     * Draw `count` cards from `deck` into `hand`. If the deck runs out,
     * the discard pile is shuffled to form a new deck.
     */
    private void drawCards(List<Card> hand, List<Card> deck, List<Card> discard, int count) {
        for (int i = 0; i < count; i++) {
            if (deck.isEmpty()) {
                if (discard.isEmpty()) return;
                deck.addAll(discard);
                discard.clear();
                Collections.shuffle(deck);
            }
            hand.add(deck.remove(0));
        }
    }

    /** Refill the trade row up to TRADE_ROW_SIZE from the trade deck. */
    private void refillTradeRow() {
        while (tradeRow.size() < TRADE_ROW_SIZE && !tradeDeck.isEmpty()) {
            tradeRow.add(tradeDeck.remove(0));
        }
    }

    // ----------- ACTIONS (server-applied) -----------

    /**
     * Top-level entry point — server calls this with whatever action the
     * active player took, mutating GameState in place.
     */
    public synchronized boolean applyAction(GameAction action) {
        if (action == null || !gameStarted) return false;
        if (!action.getPlayerName().equals(activePlayer)) {
            // Out-of-turn action: ignore.
            return false;
        }
        switch (action.getType()) {
            case PLAY_CARD:
                return playCard(action.getPlayerName(), action.getCardName());
            case PLAY_ALL:
                return playAll(action.getPlayerName());
            case BUY_CARD:
                return buyCard(action.getPlayerName(), action.getCardName(), action.isExplorer());
            case END_TURN:
                endTurn();
                return true;
        }
        return false;
    }

    /**
     * Play a single named card from the active player's hand. Awards every
     * TRADE and DAMAGE effect on the card's main abilities to the current pools.
     */
    private boolean playCard(String playerName, String cardName) {
        List<Card> hand = handFor(playerName);
        List<Card> inPlay = inPlayFor(playerName);
        Card target = removeFirstByName(hand, cardName);
        if (target == null) return false;
        inPlay.add(target);
        awardCardEffects(target);
        return true;
    }

    private boolean playAll(String playerName) {
        List<Card> hand = handFor(playerName);
        if (hand.isEmpty()) return false;
        List<Card> inPlay = inPlayFor(playerName);
        // Copy because we're mutating hand while iterating.
        List<Card> snapshot = new ArrayList<>(hand);
        hand.clear();
        for (Card c : snapshot) {
            inPlay.add(c);
            awardCardEffects(c);
        }
        return true;
    }

    /**
     * Awards trade and damage from the card's MAIN abilities (and abilities
     * with no specified type, which CardFactory may add for starter cards).
     */
    private void awardCardEffects(Card card) {
        for (Ability a : card.getAbilities()) {
            // Skip ally / scrap / ORR abilities — those need extra logic.
            AbilityType at = a.getAbilityType();
            if (at == AbilityType.ALLY || at == AbilityType.SCRAP
                    || at == AbilityType.ORR || at == AbilityType.RECURRING) {
                continue;
            }
            // Top-level fields (legacy single-effect abilities)
            if (a.getEffect() == AbilityEffect.TRADE) {
                currentTrade += Math.max(a.getValue(), 0);
            } else if (a.getEffect() == AbilityEffect.DAMAGE) {
                currentDamage += Math.max(a.getValue(), 0);
            }
            // Multi-effect abilities (added via addEffect)
            for (AbilityEffectValue ev : a.getEffects()) {
                if (ev.getEffect() == AbilityEffect.TRADE) {
                    currentTrade += Math.max(ev.getValue(), 0);
                } else if (ev.getEffect() == AbilityEffect.DAMAGE) {
                    currentDamage += Math.max(ev.getValue(), 0);
                }
            }
        }
    }

    private boolean buyCard(String playerName, String cardName, boolean isExplorer) {
        Card target;
        if (isExplorer) {
            int cost = explorerCard != null ? explorerCard.getCost() : 2;
            if (currentTrade < cost) return false;
            target = CardFactory.createExplorer();
            currentTrade -= cost;
        } else {
            target = findFirstByName(tradeRow, cardName);
            if (target == null) return false;
            if (currentTrade < target.getCost()) return false;
            currentTrade -= target.getCost();
            tradeRow.remove(target);
            refillTradeRow();
        }
        discardFor(playerName).add(target);
        return true;
    }

    /**
     * End the active player's turn: deal damage to opponent, move all
     * in-play and remaining hand to discard, draw 5, switch active player,
     * reset pools.
     */
    private void endTurn() {
        // 1. Deal damage to the opponent's authority.
        String opponent = activePlayer.equals(player1Name) ? player2Name : player1Name;
        if (currentDamage > 0) {
            setPlayerAuthority(opponent, getPlayerAuthority(opponent) - currentDamage);
        }

        // 2. Move active player's in-play (ships only — bases stay) and hand to discard.
        List<Card> inPlay = inPlayFor(activePlayer);
        List<Card> discard = discardFor(activePlayer);
        List<Card> hand = handFor(activePlayer);
        // For now treat all in-play as ships and discard them all.
        discard.addAll(inPlay);
        inPlay.clear();
        discard.addAll(hand);
        hand.clear();

        // 3. Switch active player.
        activePlayer = opponent;
        turn++;

        // 4. Reset per-turn pools.
        currentTrade = 0;
        currentDamage = 0;

        // 5. Active player draws 5.
        drawCards(handFor(activePlayer), deckFor(activePlayer),
                  discardFor(activePlayer), REGULAR_HAND_DRAW);
    }

    // ----------- helpers -----------

    private List<Card> handFor(String name) {
        return name.equals(player1Name) ? player1Hand
             : name.equals(player2Name) ? player2Hand : null;
    }
    private List<Card> deckFor(String name) {
        return name.equals(player1Name) ? player1Deck
             : name.equals(player2Name) ? player2Deck : null;
    }
    private List<Card> discardFor(String name) {
        return name.equals(player1Name) ? player1Discard
             : name.equals(player2Name) ? player2Discard : null;
    }
    private List<Card> inPlayFor(String name) {
        return name.equals(player1Name) ? player1InPlay
             : name.equals(player2Name) ? player2InPlay : null;
    }

    private static Card removeFirstByName(List<Card> list, String name) {
        Iterator<Card> it = list.iterator();
        while (it.hasNext()) {
            Card c = it.next();
            if (c.getName().equals(name)) { it.remove(); return c; }
        }
        return null;
    }
    private static Card findFirstByName(List<Card> list, String name) {
        for (Card c : list) if (c.getName().equals(name)) return c;
        return null;
    }

    // ----------- getters used by views -----------

    public List<Card> getTradeRow() { return new ArrayList<>(tradeRow); }
    public Card getExplorerCard() { return explorerCard; }

    public List<Card> getPlayerHand(String n) {
        List<Card> h = handFor(n);
        return h == null ? new ArrayList<>() : new ArrayList<>(h);
    }
    public List<Card> getPlayerDeck(String n) {
        List<Card> d = deckFor(n);
        return d == null ? new ArrayList<>() : new ArrayList<>(d);
    }
    public List<Card> getPlayerDiscard(String n) {
        List<Card> d = discardFor(n);
        return d == null ? new ArrayList<>() : new ArrayList<>(d);
    }
    public List<Card> getPlayerInPlay(String n) {
        List<Card> p = inPlayFor(n);
        return p == null ? new ArrayList<>() : new ArrayList<>(p);
    }

    /**
     * All cards currently owned by a player (deck + discard + hand + in-play).
     * Useful for the "click your deck to see all your cards" feature.
     */
    public List<Card> getAllPlayerCards(String n) {
        List<Card> all = new ArrayList<>();
        all.addAll(getPlayerDeck(n));
        all.addAll(getPlayerDiscard(n));
        all.addAll(getPlayerHand(n));
        all.addAll(getPlayerInPlay(n));
        return all;
    }

    public int getPlayerDeckCount(String n) { return getPlayerDeck(n).size(); }
    public int getPlayerDiscardCount(String n) { return getPlayerDiscard(n).size(); }

    public int getPlayerAuthority(String n) {
        return n.equals(player1Name) ? player1Authority
             : n.equals(player2Name) ? player2Authority : 50;
    }
    public void setPlayerAuthority(String n, int v) {
        v = Math.max(0, v);
        if (n.equals(player1Name)) player1Authority = v;
        else if (n.equals(player2Name)) player2Authority = v;
    }

    public int getCurrentTrade() { return currentTrade; }
    public int getCurrentDamage() { return currentDamage; }

    public String getActivePlayer() { return activePlayer; }
    public String getPlayer1Name() { return player1Name; }
    public String getPlayer2Name() { return player2Name; }
    public boolean isGameStarted() { return gameStarted; }
    public List<Card> getTradeDeck() { return new ArrayList<>(tradeDeck); }
    public int getTradeDeckCount() { return tradeDeck.size(); }
    public int getTurn() { return turn; }
}
