import java.io.Serializable;
public class Ability implements Serializable {
    private static final long serialVersionUID = 1L;

    private AbilityEffect effect;
    private int value;
    private String description;
    private Faction faction;
    public Ability(AbilityEffect effect, int value, String description) {
        this.effect = effect;
        this.value = value;
        this.description = description;
        this.faction = null;
    }
    public Ability(AbilityEffect effect, int value, Faction faction, String description) {
        this.effect = effect;
        this.value = value;
        this.faction = faction;
        this.description = description;
    }
    public Ability(AbilityEffect effect, String description) {
        this.effect = effect;
        this.value = 0;
        this.description = description;
        this.faction = null;
    }
    public AbilityEffect getEffect() {
        return effect;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public Faction getFaction() {
        return faction;
    }

    public boolean hasAllyBonus() {
        return faction != null;
    }
    public int getActualValue(boolean allyConditionMet) {
        if (effect == AbilityEffect.ALLY && allyConditionMet && faction != null) {
            return value;
        }
        return value;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(effect.getDisplayName());
        
        if (value > 0) {
            sb.append(" +").append(value);
        }
        
        if (faction != null) {
            sb.append(" (").append(faction).append(" ally)");
        }
        
        if (!description.isEmpty()) {
            sb.append(" - ").append(description);
        }
        
        return sb.toString();
    }
}
