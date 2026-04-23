import java.io.Serializable;

/**
 * Defines the trigger type or category of an ability.
 * This helps distinguish between main abilities, scrap triggers, ally bonuses, etc.
 */
public enum AbilityType implements Serializable {
    MAIN("Main Ability", "Regular ability that activates when card is played"),
    ORR("One of two", "IDK"),
    SCRAP("Scrap Ability", "Ability that triggers when this card is scrapped"),
    ALLY("Ally Bonus", "Bonus that triggers when a card of the same faction is also played"),
    RECURRING("Recurring", "Ability that applies every turn if card is in play"),
    OUTPOST_ABILITY("Outpost", "Special ability when card is an outpost/base"),
    DESTROY_BASE("Destroy", "Ability triggered when destroying bases"),
    DRAW_TRIGGER("Draw Trigger", "Ability triggered when drawing cards"),
    CUSTOM("Custom", "Custom ability type");

    private final String displayName;
    private final String description;

    AbilityType(String displayName, String description) {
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
