import java.io.Serializable;
import java.util.*;

/**
 * Authoritative game state.
 *
 * Major mechanics implemented here:
 *  - Trade row + explorer pile
 *  - Per-player hand / deck / discard / ships-in-play / bases-in-play
 *  - Playing cards (with full effect resolution: TRADE, DAMAGE, AUTHORITY/heal,
 *    DRAW, DISCARD_OP)
 *  - Faction ally bonuses (a card's ALLY abilities trigger as soon as ANOTHER
 *    card of the same faction is on the field; Mech World counts as every
 *    faction via ALLYALL)
 *  - Bases & outposts: stay in play between turns, re-trigger their MAIN
 *    ability at the start of each of their owner's turns
 *  - Attack system: outposts must be cleared before anything else can be
 *    attacked; bases are optional targets; the player is targeted directly
 *    only once outposts are gone
 *  - Pending discards: DISCARD_OP queues forced discards which resolve at the
 *    start of the opponent's next turn (cards removed at random from hand)
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 3L;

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
    private List<Card> player1InPlay;   // ships played this turn (cleared on end)
    private List<Card> player1Bases;    // bases/outposts (persist across turns)

    private List<Card> player2Hand;
    private List<Card> player2Deck;
    private List<Card> player2Discard;
    private List<Card> player2InPlay;
    private List<Card> player2Bases;

    private int player1Authority = 50;
    private int player2Authority = 50;
    private int currentTrade = 0;
    private int currentDamage = 0;

    // Forced discards owed by each player on their next turn start.
    private int player1PendingDiscards = 0;
    private int player2PendingDiscards = 0;

    private List<Card> scrapPile;
    private String activePlayer;
    private boolean gameStarted = false;
    private boolean gameOver = false;
    private String winner = null;
    private int turn = 0;

    // Most recent server-side action message, surfaced to clients in the log.
    private String lastActionLog = "";

    private static final int SCOUT_COUNT = 8;
    private static final int VIPER_COUNT = 2;
    private static final int INITIAL_HAND_DRAW_P1 = 3;
    private static final int REGULAR_HAND_DRAW = 5;
    private static final int COPIES_PER_REGISTRY_CARD = 3;

    public GameState() {
        tradeDeck = new ArrayList<>();
        tradeRow = new ArrayList<>();
        player1Hand = new ArrayList<>();
        player1Deck = new ArrayList<>();
        player1Discard = new ArrayList<>();
        player1InPlay = new ArrayList<>();
        player1Bases = new ArrayList<>();
        player2Hand = new ArrayList<>();
        player2Deck = new ArrayList<>();
        player2Discard = new ArrayList<>();
        player2InPlay = new ArrayList<>();
        player2Bases = new ArrayList<>();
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

    private void refillTradeRow() {
        while (tradeRow.size() < TRADE_ROW_SIZE && !tradeDeck.isEmpty()) {
            tradeRow.add(tradeDeck.remove(0));
        }
    }

    // ------------------------------------------------------------------
    // Action dispatch
    // ------------------------------------------------------------------

    public synchronized boolean applyAction(GameAction action) {
        if (action == null || !gameStarted || gameOver) return false;
        if (!action.getPlayerName().equals(activePlayer)) return false;

        switch (action.getType()) {
            case PLAY_CARD:
                return playCard(action.getPlayerName(), action.getCardName());
            case PLAY_ALL:
                return playAll(action.getPlayerName());
            case BUY_CARD:
                return buyCard(action.getPlayerName(), action.getCardName(), action.isExplorer());
            case ATTACK_BASE:
                return attackBase(action.getPlayerName(), action.getCardName());
            case ATTACK_PLAYER:
                return attackPlayer(action.getPlayerName());
            case END_TURN:
                endTurn();
                return true;
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Faction / ally logic
    // ------------------------------------------------------------------

    /**
     * Faction lookup that doesn't rely on the Ship faction field (which the
     * registry-based factory sets to TRADE_FEDERATION for everyone). Instead
     * we consult CardClassifier, which has the *real* faction.
     */
    private Faction factionOf(Card c) {
        if (c == null) return null;
        if (!CardClassifier.isCardRegistered(c.getName())) {
            // Scout has no faction; Viper/Explorer are Trade Federation.
            if (c instanceof Ship) return ((Ship) c).getFaction();
            return null;
        }
        return CardClassifier.getCardFaction(c.getName());
    }

    /**
     * "Mech World" is the canonical ALLYALL card — while it's in play, every
     * faction is considered to have an ally for the owning player.
     */
    private boolean hasAllyAll(String playerName) {
        for (Card b : basesFor(playerName)) {
            for (Ability a : b.getAbilities()) {
                if (a.hasEffect(AbilityEffect.ALLYALL)) return true;
            }
        }
        return false;
    }

    /**
     * Does the player have *another* card of the given faction in play besides
     * `excludeCard`? Includes ships-in-play AND bases.
     */
    private boolean hasFactionAlly(String playerName, Faction faction, Card excludeCard) {
        if (faction == null) return false;
        if (hasAllyAll(playerName)) return true;
        for (Card c : inPlayFor(playerName)) {
            if (c == excludeCard) continue;
            if (factionOf(c) == faction) return true;
        }
        for (Card c : basesFor(playerName)) {
            if (c == excludeCard) continue;
            if (factionOf(c) == faction) return true;
        }
        return false;
    }

    /**
     * Per-turn map of cards whose ally abilities have already fired. Marked
     * transient so it isn't serialized to clients.
     */
    private transient Map<Card, Boolean> allyFiredThisTurn = new IdentityHashMap<>();

    private void ensureAllyMap() {
        if (allyFiredThisTurn == null) allyFiredThisTurn = new IdentityHashMap<>();
    }

    private void resetAllyFlags() {
        ensureAllyMap();
        allyFiredThisTurn.clear();
    }

    /**
     * After a new card enters play, walk every other on-field card of the
     * matching faction and re-check whether any of *their* ally abilities
     * should now trigger. Ally bonuses are symmetric: playing a second Blob
     * ship triggers the ally on the *first* Blob ship as well.
     */
    private void checkAndFireAllies(String playerName, Card newlyPlayed) {
        ensureAllyMap();
        Faction f = factionOf(newlyPlayed);

        List<Card> field = new ArrayList<>();
        field.addAll(inPlayFor(playerName));
        field.addAll(basesFor(playerName));

        for (Card c : field) {
            Faction cf = factionOf(c);
            if (cf == null) continue;

            boolean trigger = false;
            if (c != newlyPlayed && f != null && cf == f) trigger = true;
            if (hasAllyAll(playerName) && c != newlyPlayed) trigger = true;

            if (!trigger) continue;
            if (Boolean.TRUE.equals(allyFiredThisTurn.get(c))) continue;
            fireAllyAbilities(playerName, c);
            allyFiredThisTurn.put(c, Boolean.TRUE);
        }

        if (newlyPlayed != null && f != null
                && hasFactionAlly(playerName, f, newlyPlayed)
                && !Boolean.TRUE.equals(allyFiredThisTurn.get(newlyPlayed))) {
            fireAllyAbilities(playerName, newlyPlayed);
            allyFiredThisTurn.put(newlyPlayed, Boolean.TRUE);
        }
    }

    private void fireAllyAbilities(String playerName, Card card) {
        for (Ability a : card.getAbilities()) {
            if (a.getAbilityType() != AbilityType.ALLY) continue;
            applyAbilityEffects(playerName, a);
        }
    }

    // ------------------------------------------------------------------
    // Playing cards
    // ------------------------------------------------------------------

    private boolean playCard(String playerName, String cardName) {
        List<Card> hand = handFor(playerName);
        Card target = removeFirstByName(hand, cardName);
        if (target == null) return false;

        Card.CardType t = target.getCardType();
        if (t == Card.CardType.BASE || t == Card.CardType.OUTPOST) {
            basesFor(playerName).add(target);
        } else {
            inPlayFor(playerName).add(target);
        }

        awardCardMainEffects(playerName, target);
        checkAndFireAllies(playerName, target);
        return true;
    }

    private boolean playAll(String playerName) {
        List<Card> hand = handFor(playerName);
        if (hand.isEmpty()) return false;
        List<Card> snapshot = new ArrayList<>(hand);
        hand.clear();
        for (Card c : snapshot) {
            Card.CardType t = c.getCardType();
            if (t == Card.CardType.BASE || t == Card.CardType.OUTPOST) {
                basesFor(playerName).add(c);
            } else {
                inPlayFor(playerName).add(c);
            }
            awardCardMainEffects(playerName, c);
            checkAndFireAllies(playerName, c);
        }
        return true;
    }

    /**
     * Apply the MAIN ability (and any non-ally, non-scrap, non-ORR effects)
     * of a card that just entered play.
     */
    private void awardCardMainEffects(String playerName, Card card) {
        // Fleet HQ recurring boost: ships get +1 damage while it's on field.
        int shipDamageBoost = 0;
        if (card.getCardType() == Card.CardType.SHIP
                || card.getCardType() == Card.CardType.EXPLORER
                || card.getCardType() == Card.CardType.FIGHTER) {
            shipDamageBoost = shipDamageBoostFor(playerName);
        }

        for (Ability a : card.getAbilities()) {
            AbilityType at = a.getAbilityType();
            if (at == AbilityType.ALLY) continue;
            if (at == AbilityType.SCRAP) continue;
            if (at == AbilityType.ORR) continue;
            if (at == AbilityType.RECURRING) continue;
            applyAbilityEffects(playerName, a);
        }

        if (shipDamageBoost > 0) {
            currentDamage += shipDamageBoost;
        }
    }

    /**
     * Sum of SHIPDBOOST values from recurring base abilities on the player's
     * field (e.g. Fleet HQ).
     */
    private int shipDamageBoostFor(String playerName) {
        int boost = 0;
        for (Card b : basesFor(playerName)) {
            for (Ability a : b.getAbilities()) {
                if (a.getAbilityType() == AbilityType.RECURRING
                        && a.hasEffect(AbilityEffect.SHIPDBOOST)) {
                    boost += a.getValueForEffect(AbilityEffect.SHIPDBOOST);
                }
            }
        }
        return boost;
    }

    /**
     * Apply the concrete effects of a single Ability to the active player.
     */
    private void applyAbilityEffects(String playerName, Ability ability) {
        for (AbilityEffectValue ev : ability.getEffects()) {
            AbilityEffect effect = ev.getEffect();
            int v = Math.max(0, ev.getValue());
            switch (effect) {
                case TRADE:
                    currentTrade += v;
                    break;
                case DAMAGE:
                    currentDamage += v;
                    break;
                case AUTHORITY:
                    setPlayerAuthority(playerName, getPlayerAuthority(playerName) + v);
                    break;
                case DRAW:
                    drawCards(handFor(playerName), deckFor(playerName),
                              discardFor(playerName), v > 0 ? v : 1);
                    break;
                case DISCARD_OP:
                    addPendingDiscard(opponentOf(playerName), v > 0 ? v : 1);
                    break;
                default:
                    // SCRAP, ACQUIRE, DESTROY_BASE, PlACE_TOP, ALLY, ALLYALL,
                    // SHIPDBOOST, HEALTH — handled elsewhere or no-op for now.
                    break;
            }
        }
    }

    private void addPendingDiscard(String playerName, int n) {
        if (playerName == null || n <= 0) return;
        if (playerName.equals(player1Name)) player1PendingDiscards += n;
        else if (playerName.equals(player2Name)) player2PendingDiscards += n;
    }

    private void resolvePendingDiscards(String playerName) {
        int owed = playerName.equals(player1Name) ? player1PendingDiscards
                 : playerName.equals(player2Name) ? player2PendingDiscards : 0;
        if (owed <= 0) return;
        List<Card> hand = handFor(playerName);
        List<Card> discard = discardFor(playerName);
        Random r = new Random();
        int discarded = 0;
        for (int i = 0; i < owed && !hand.isEmpty(); i++) {
            int idx = r.nextInt(hand.size());
            discard.add(hand.remove(idx));
            discarded++;
        }
        if (discarded > 0) {
            lastActionLog = playerName + " was forced to discard " + discarded
                    + " card" + (discarded == 1 ? "" : "s");
        }
        if (playerName.equals(player1Name)) player1PendingDiscards = 0;
        else if (playerName.equals(player2Name)) player2PendingDiscards = 0;
    }

    // ------------------------------------------------------------------
    // Buying
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // Attacking
    // ------------------------------------------------------------------

    /**
     * Attack a specific base or outpost on the opponent's field. Returns true
     * on success. Damage equal to the base's HEALTH is spent; extra damage is
     * wasted.
     */
    private boolean attackBase(String attackerName, String baseName) {
        String opp = opponentOf(attackerName);
        if (opp == null || baseName == null) return false;

        List<Card> oppBases = basesFor(opp);
        Card target = findFirstByName(oppBases, baseName);
        if (target == null) return false;

        // Outposts gate everything else: while one is up, only outposts are
        // legal targets.
        boolean oppHasOutpost = oppHasOutposts(opp);
        if (oppHasOutpost && target.getCardType() != Card.CardType.OUTPOST) {
            return false;
        }

        int hp = baseHealth(target);
        if (currentDamage < hp) return false;

        currentDamage -= hp;
        oppBases.remove(target);
        discardFor(opp).add(target);
        lastActionLog = attackerName + " destroyed " + opp + "'s "
                + target.getName() + " (-" + hp + " damage)";
        return true;
    }

    /**
     * Attack the opponent directly. Disallowed while they still have an
     * outpost on the field.
     */
    private boolean attackPlayer(String attackerName) {
        String opp = opponentOf(attackerName);
        if (opp == null) return false;
        if (oppHasOutposts(opp)) return false;
        if (currentDamage <= 0) return false;

        int dmg = currentDamage;
        currentDamage = 0;
        setPlayerAuthority(opp, getPlayerAuthority(opp) - dmg);
        lastActionLog = attackerName + " dealt " + dmg + " damage to " + opp;

        if (getPlayerAuthority(opp) <= 0) {
            gameOver = true;
            winner = attackerName;
            lastActionLog += "  —  " + attackerName + " WINS!";
        }
        return true;
    }

    private boolean oppHasOutposts(String oppName) {
        for (Card b : basesFor(oppName)) {
            if (b.getCardType() == Card.CardType.OUTPOST) return true;
        }
        return false;
    }

    /**
     * A base's HEALTH stat lives in an Ability with effect HEALTH. Default 4
     * if none is found.
     */
    private int baseHealth(Card base) {
        for (Ability a : base.getAbilities()) {
            if (a.hasEffect(AbilityEffect.HEALTH)) {
                return a.getValueForEffect(AbilityEffect.HEALTH);
            }
            if (a.getEffect() == AbilityEffect.HEALTH) {
                return a.getValue();
            }
        }
        return 4;
    }

    // ------------------------------------------------------------------
    // Turn end / start
    // ------------------------------------------------------------------

    private void endTurn() {
        // Leftover damage no longer auto-applies; the player has to attack
        // with it explicitly. Wasted damage is wasted.
        List<Card> inPlay = inPlayFor(activePlayer);
        List<Card> discard = discardFor(activePlayer);
        List<Card> hand = handFor(activePlayer);

        discard.addAll(inPlay);
        inPlay.clear();
        discard.addAll(hand);
        hand.clear();
        // Bases STAY where they are.

        activePlayer = opponentOf(activePlayer);
        turn++;
        currentTrade = 0;
        currentDamage = 0;
        resetAllyFlags();

        // Draw first, then resolve any forced discards owed to the new active
        // player. This matches the digital-app convention: forced discards
        // come out of the fresh 5-card hand, so the discard actually has
        // something to land on. (If we discarded before drawing, the hand
        // would always be empty and the effect would be a no-op.)
        drawCards(handFor(activePlayer), deckFor(activePlayer),
                  discardFor(activePlayer), REGULAR_HAND_DRAW);

        resolvePendingDiscards(activePlayer);

        retriggerBasesOnTurnStart(activePlayer);
    }

    /**
     * Bases re-trigger their MAIN ability at the start of each owner's turn.
     * Ally bonuses between bases also re-evaluate.
     */
    private void retriggerBasesOnTurnStart(String playerName) {
        List<Card> bases = new ArrayList<>(basesFor(playerName));
        for (Card b : bases) {
            for (Ability a : b.getAbilities()) {
                if (a.getAbilityType() == AbilityType.MAIN) {
                    applyAbilityEffects(playerName, a);
                }
            }
        }
        for (Card b : bases) {
            checkAndFireAllies(playerName, b);
        }
    }

    // ------------------------------------------------------------------
    // Player lookups
    // ------------------------------------------------------------------

    private String opponentOf(String name) {
        if (name == null) return null;
        if (name.equals(player1Name)) return player2Name;
        if (name.equals(player2Name)) return player1Name;
        return null;
    }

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
    private List<Card> basesFor(String name) {
        return name.equals(player1Name) ? player1Bases
             : name.equals(player2Name) ? player2Bases : null;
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

    // ------------------------------------------------------------------
    // Public getters (used by GameBoardFrame / ServerBoardFrame)
    // ------------------------------------------------------------------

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
    public List<Card> getPlayerBases(String n) {
        List<Card> b = basesFor(n);
        return b == null ? new ArrayList<>() : new ArrayList<>(b);
    }

    /**
     * Convenience for the UI: is there at least one outpost in the opponent's
     * base zone?
     */
    public boolean opponentHasOutposts(String myName) {
        String opp = opponentOf(myName);
        return opp != null && oppHasOutposts(opp);
    }

    /**
     * All cards currently owned by a player (deck + discard + hand + in-play
     * + bases).
     */
    public List<Card> getAllPlayerCards(String n) {
        List<Card> all = new ArrayList<>();
        all.addAll(getPlayerDeck(n));
        all.addAll(getPlayerDiscard(n));
        all.addAll(getPlayerHand(n));
        all.addAll(getPlayerInPlay(n));
        all.addAll(getPlayerBases(n));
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
    public boolean isGameOver() { return gameOver; }
    public String getWinner() { return winner; }
    public List<Card> getTradeDeck() { return new ArrayList<>(tradeDeck); }
    public int getTradeDeckCount() { return tradeDeck.size(); }
    public int getTurn() { return turn; }
    public String getLastActionLog() { return lastActionLog; }

    public int getBaseHealth(Card base) { return baseHealth(base); }
}
