import java.io.Serializable;

/**
 * Represents a single effect and its value within an ability.
 * Allows an ability to have multiple effects (e.g., draw a card AND destroy a base).
 */
public class AbilityEffectValue implements Serializable {
    private static final long serialVersionUID = 1L;

    private AbilityEffect effect;
    private int value;

    public AbilityEffectValue(AbilityEffect effect, int value) {
        this.effect = effect;
        this.value = value;
    }

    public AbilityEffect getEffect() {
        return effect;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    @Override
    public String toString() {
        if (value > 0) {
            return effect.getDisplayName() + " +" + value;
        }
        return effect.getDisplayName();
    }
}
