import java.io.Serializable;
import java.util.*;

/**
 * Classifies cards as SHIP or BASE based on card name mappings.
 */
public class CardClassifier implements Serializable {
    private static final long serialVersionUID = 1L;

    // A simple helper class to store both the type and faction together
    private static class CardData implements Serializable {
        Card.CardType type;
        Faction faction;

        CardData(Card.CardType type, Faction faction) {
            this.type = type;
            this.faction = faction;
        }
    }

    // The Map now stores CardData objects instead of raw ArrayLists
    private static final Map<String, CardData> cardClassifications = new HashMap<>();

    static {
        // Initialize with default classifications
        // Example: registerCard("Scout", Card.CardType.SHIP, "Star Alliance");
    }

    /**
     * Registers a card name with its type classification and faction.
     */
    public static void registerCard(String cardName, Card.CardType type, Faction faction) {
        cardClassifications.put(cardName, new CardData(type, faction));
    }

    /**
     * Gets the classification for a card by name.
     * Defaults to SHIP if not found.
     */
    public static Card.CardType getCardType(String cardName) {
        CardData data = cardClassifications.get(cardName);
        return (data != null) ? data.type : Card.CardType.SHIP;
    }

    /**
     * Checks if a card is classified as a SHIP.
     */
    public static boolean isShip(String cardName) {
        return getCardType(cardName) == Card.CardType.SHIP;
    }

    /**
     * Checks if a card is classified as a BASE.
     */
    public static boolean isBase(String cardName) {
        return getCardType(cardName) == Card.CardType.BASE;
    }

    /**
     * Checks if a card name has been registered.
     */
    public static boolean isCardRegistered(String cardName) {
        return cardClassifications.containsKey(cardName);
    }

    /**
     * Gets all registered card names.
     */
    public static Set<String> getRegisteredCards() {
        return new HashSet<>(cardClassifications.keySet());
    }

    /**
     * Gets the total number of registered cards.
     */
    public static int getRegisteredCardCount() {
        return cardClassifications.size();
    }

    /**
     * Clears all card classifications.
     */
    public static void clearAllClassifications() {
        cardClassifications.clear();
    }

    /**
     * Gets all cards classified as a specific type.
     */
    public static Set<String> getCardsByType(Card.CardType type) {
        Set<String> result = new HashSet<>();
        // Now iterating over Map.Entry<String, CardData> works perfectly
        for (Map.Entry<String, CardData> entry : cardClassifications.entrySet()) {
            if (entry.getValue().type == type) {
                result.add(entry.getKey());
            }
        }
        return result;
    }
}