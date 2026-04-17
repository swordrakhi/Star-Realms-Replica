import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Classifies cards as SHIP or BASE based on card name mappings.
 * This system allows for centralized management of card types.
 * Populate this with card names and their corresponding types.
 */
public class CardClassifier implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Map<String, Card.CardType> cardClassifications = new HashMap<>();

    static {
        // Initialize with default classifications
        // Add your card classifications here
        // Format: cardClassifications.put("Card Name", Card.CardType.SHIP or Card.CardType.BASE);
    }

    /**
     * Registers a card name with its type classification.
     *
     * @param cardName The name of the card
     * @param type The Card.CardType (SHIP, BASE, etc.)
     */
    public static void registerCard(String cardName, Card.CardType type) {
        cardClassifications.put(cardName, type);
    }

    /**
     * Gets the classification for a card by name.
     * If the card is not registered, defaults to SHIP.
     *
     * @param cardName The name of the card
     * @return The Card.CardType for this card
     */
    public static Card.CardType getCardType(String cardName) {
        return cardClassifications.getOrDefault(cardName, Card.CardType.SHIP);
    }

    /**
     * Checks if a card is classified as a SHIP.
     *
     * @param cardName The name of the card
     * @return true if the card is a SHIP, false otherwise
     */
    public static boolean isShip(String cardName) {
        return getCardType(cardName) == Card.CardType.SHIP;
    }

    /**
     * Checks if a card is classified as a BASE.
     *
     * @param cardName The name of the card
     * @return true if the card is a BASE, false otherwise
     */
    public static boolean isBase(String cardName) {
        return getCardType(cardName) == Card.CardType.BASE;
    }

    /**
     * Checks if a card name has been registered.
     *
     * @param cardName The name of the card
     * @return true if the card is registered, false otherwise
     */
    public static boolean isCardRegistered(String cardName) {
        return cardClassifications.containsKey(cardName);
    }

    /**
     * Gets all registered card names.
     *
     * @return A set of all registered card names
     */
    public static Set<String> getRegisteredCards() {
        return new java.util.HashSet<>(cardClassifications.keySet());
    }

    /**
     * Gets the total number of registered cards.
     *
     * @return The count of registered cards
     */
    public static int getRegisteredCardCount() {
        return cardClassifications.size();
    }

    /**
     * Clears all card classifications.
     * Use with caution - this removes all mappings.
     */
    public static void clearAllClassifications() {
        cardClassifications.clear();
    }

    /**
     * Gets all cards classified as a specific type.
     *
     * @param type The Card.CardType to filter by
     * @return A set of card names of the specified type
     */
    public static Set<String> getCardsByType(Card.CardType type) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, Card.CardType> entry : cardClassifications.entrySet()) {
            if (entry.getValue() == type) {
                result.add(entry.getKey());
            }
        }
        return result;
    }
}
