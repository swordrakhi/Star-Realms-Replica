import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps card names to their purchase costs.
 */
public class CardCostMapper implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Map<String, Integer> cardCosts = new HashMap<>();
    private static final int DEFAULT_COST = 1;

    public static void registerCost(String cardName, int cost) {
        if (cost >= 0) {
            cardCosts.put(cardName, cost);
        }
    }

    public static int getCost(String cardName) {
        return cardCosts.getOrDefault(cardName, DEFAULT_COST);
    }

    public static boolean isCardRegistered(String cardName) {
        return cardCosts.containsKey(cardName);
    }

    public static int getRegisteredCardCount() {
        return cardCosts.size();
    }

    public static void clearAllCosts() {
        cardCosts.clear();
    }
}