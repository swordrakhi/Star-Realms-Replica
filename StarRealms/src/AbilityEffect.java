import java.io.Serializable;
public enum AbilityEffect implements Serializable {
    DAMAGE("Damage", "Deal damage to opponent"),
    AUTHORITY("Authority", "Gain defense points"),
    TRADE("Trade", "Gain trade value for purchases"),
    DRAW("Draw", "Draw additional cards"),
    SCRAP("Scrap", "Remove cards from the game"),
    SCRAP_T("Scrap Trade Row", "Remove trade row cards from the game"),
    ACQUIRE("Acquire", "Purchase cards from trade row"),
    DISCARD("Discard", "Discard cards"),
    DISCARD_OPP("Discard", "Discard cards"),
    ALLY("Ally", "Bonus when cards of same faction are played"),
    DESTROY_BASE("Destroy Base", "Reduce opponent's bases"),
    TRANSFER("Transfer", "Transfer cards between zones"),
    PlACE_TOP("Place", "Place next ship you purchase at the top of deck"),
    HEALTH("Health","Base health");

    private final String displayName;
    private final String description;

    AbilityEffect(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
