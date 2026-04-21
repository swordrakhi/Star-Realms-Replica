import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ability implements Serializable {
    private static final long serialVersionUID = 1L;

    private AbilityEffect effect;  // Keep for backward compatibility
    private int value;              // Keep for backward compatibility
    private String description;
    private Faction faction;
    private AbilityType abilityType;  // NEW: Type of ability (MAIN, SCRAP, ALLY, etc.)
    private List<AbilityEffectValue> effects;  // NEW: Support multiple effects

    // BACKWARD COMPATIBLE CONSTRUCTORS
    public Ability(AbilityEffect effect, int value, String description) {
        this.effect = effect;
        this.value = value;
        this.description = description;
        this.faction = null;
        this.abilityType = AbilityType.MAIN;
        this.effects = new ArrayList<>();
        this.effects.add(new AbilityEffectValue(effect, value));
    }

    public Ability(AbilityEffect effect, int value, Faction faction, String description) {
        this.effect = effect;
        this.value = value;
        this.faction = faction;
        this.description = description;
        this.abilityType = faction != null ? AbilityType.ALLY : AbilityType.MAIN;
        this.effects = new ArrayList<>();
        this.effects.add(new AbilityEffectValue(effect, value));
    }

    public Ability(AbilityEffect effect, String description) {
        this.effect = effect;
        this.value = 0;
        this.description = description;
        this.faction = null;
        this.abilityType = AbilityType.MAIN;
        this.effects = new ArrayList<>();
        this.effects.add(new AbilityEffectValue(effect, 0));
    }

    // NEW: Constructor for complex abilities with explicit type
    public Ability(AbilityType abilityType, String description) {
        this.effect = null;
        this.value = 0;
        this.description = description;
        this.faction = null;
        this.abilityType = abilityType;
        this.effects = new ArrayList<>();
    }

    // NEW: Constructor for complex abilities with multiple effects
    public Ability(AbilityType abilityType, List<AbilityEffectValue> effects, String description) {
        this.effect = null;
        this.value = 0;
        this.description = description;
        this.faction = null;
        this.abilityType = abilityType;
        this.effects = new ArrayList<>(effects);
    }

    // NEW: Constructor for ally abilities with type
    public Ability(AbilityType abilityType, AbilityEffect effect, int value,
                   Faction faction, String description) {
        this.effect = effect;
        this.value = value;
        this.description = description;
        this.faction = faction;
        this.abilityType = abilityType;
        this.effects = new ArrayList<>();
        this.effects.add(new AbilityEffectValue(effect, value));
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

    // ===== NEW METHODS FOR ENHANCED ABILITY SYSTEM =====

    /**
     * Gets the ability type (MAIN, SCRAP, ALLY, etc.)
     */
    public AbilityType getAbilityType() {
        return abilityType;
    }

    /**
     * Sets the ability type
     */
    public void setAbilityType(AbilityType type) {
        this.abilityType = type;
    }

    /**
     * Checks if this is a scrap ability
     */
    public boolean isScrapAbility() {
        return abilityType == AbilityType.SCRAP;
    }

    /**
     * Checks if this is an ally bonus ability
     */
    public boolean isAllyAbility() {
        return abilityType == AbilityType.ALLY;
    }

    /**
     * Checks if this is a main ability
     */
    public boolean isMainAbility() {
        return abilityType == AbilityType.MAIN;
    }

    /**
     * Gets all effects in this ability
     */
    public List<AbilityEffectValue> getEffects() {
        return new ArrayList<>(effects);
    }

    /**
     * Adds a single effect to this ability
     * Supports building complex abilities incrementally
     */
    public void addEffect(AbilityEffect effectType, int value) {
        this.effects.add(new AbilityEffectValue(effectType, value));
    }

    /**
     * Adds a single effect to this ability without value
     */
    public void addEffect(AbilityEffect effectType) {
        this.effects.add(new AbilityEffectValue(effectType, 0));
    }

    /**
     * Gets the number of effects in this ability
     */
    public int getEffectCount() {
        return effects.size();
    }

    /**
     * Checks if this ability has a specific effect type
     */
    public boolean hasEffect(AbilityEffect effectType) {
        return effects.stream().anyMatch(e -> e.getEffect() == effectType);
    }

    /**
     * Gets the value for a specific effect type, or 0 if not found
     */
    public int getValueForEffect(AbilityEffect effectType) {
        return effects.stream()
                .filter(e -> e.getEffect() == effectType)
                .mapToInt(AbilityEffectValue::getValue)
                .findFirst()
                .orElse(0);
    }

    /**
     * Checks if this ability has multiple effects (complex ability)
     */
    public boolean isComplex() {
        return effects.size() > 1;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Show ability type if it's not MAIN
        if (abilityType != AbilityType.MAIN) {
            sb.append("[").append(abilityType.getDisplayName()).append("] ");
        }

        // Show all effects
        if (!effects.isEmpty()) {
            for (int i = 0; i < effects.size(); i++) {
                if (i > 0) {
                    sb.append(" + ");
                }
                sb.append(effects.get(i).toString());
            }
        } else if (effect != null) {
            // Fallback for backward compatibility
            sb.append(effect.getDisplayName());
            if (value > 0) {
                sb.append(" +").append(value);
            }
        }

        // Show faction if it's an ally ability
        if (faction != null) {
            sb.append(" (").append(faction).append(" ally)");
        }

        // Show description
        if (!description.isEmpty()) {
            sb.append(" - ").append(description);
        }

        return sb.toString();
    }
}
