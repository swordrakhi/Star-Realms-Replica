import java.io.Serializable;
import java.util.*;

public class CardClassifier implements Serializable {
    private static final long serialVersionUID = 1L;

    private static class CardData implements Serializable {
        Card.CardType type;
        Faction faction;

        CardData(Card.CardType type, Faction faction) {
            this.type = type;
            this.faction = faction;
        }
    }
    private static final Map<String, CardData> cardClassifications = new HashMap<>();

    public static void registerCard(String cardName, Card.CardType type, Faction faction) {
        cardClassifications.put(cardName, new CardData(type, faction));
    }

    public static Card.CardType getCardType(String cardName) {
        CardData data = cardClassifications.get(cardName);
        return (data != null) ? data.type : Card.CardType.SHIP;
    }

    public static Faction getCardFaction(String cardName) {
        CardData data = cardClassifications.get(cardName);
        return (data != null) ? data.faction : null;
    }

    public static boolean isShip(String cardName) {
        return getCardType(cardName) == Card.CardType.SHIP;
    }

    public static boolean isBase(String cardName) {
        return getCardType(cardName) == Card.CardType.BASE;
    }

    public static boolean isCardRegistered(String cardName) {
        return cardClassifications.containsKey(cardName);
    }

    public static Set<String> getRegisteredCards() {
        return new HashSet<>(cardClassifications.keySet());
    }

    public static int getRegisteredCardCount() {
        return cardClassifications.size();
    }

    public static void clearAllClassifications() {
        cardClassifications.clear();
    }

    public static Set<String> getCardsByType(Card.CardType type) {
        Set<String> result = new HashSet<>();
        for (Map.Entry<String, CardData> entry : cardClassifications.entrySet()) {
            if (entry.getValue().type == type) {
                result.add(entry.getKey());
            }
        }
        return result;
    }
}