import java.io.Serializable;
public enum AbilityEffect implements Serializable {
    DAMAGE("Damage", "Deal damage to opponent"),
    AUTHORITY("Authority", "Gain defense points"),
    TRADE("Trade", "Gain trade value for purchases"),
    DRAW("Draw", "Draw additional cards"),
    SCRAP("Scrap", "Remove cards from the game"),
    ACQUIRE("Acquire", "Purchase cards from trade row"),
    DISCARD("Discard", "Discard cards"),
    DISCARD_OP("Discard opponent cards", "Target opponent discards a card"),
    ALLY("Ally", "Bonus when cards of same faction are played"),
    ALLYALL("Ally All", "Ally for all factions"),
    SHIPDBOOST("Damage to all ships", "Dmg"),
    DESTROY_BASE("Destroy Base", "Reduce opponent's bases"),
    TRANSFER("Transfer", "Transfer cards between zones"),
    HEALTH("Health", "Base health"),
    PlACE_TOP("Place", "Place next ship you purchase at the top of deck");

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
