import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ability implements Serializable {
    private static final long serialVersionUID = 1L;

    private AbilityEffect effect;
    private int value;
    private String description;
    private Faction faction;
    private AbilityType abilityType;
    private List<AbilityEffectValue> effects;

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

    public Ability(AbilityType abilityType, String description) {
        this.effect = null;
        this.value = 0;
        this.description = description;
        this.faction = null;
        this.abilityType = abilityType;
        this.effects = new ArrayList<>();
    }
    public Ability(AbilityType abilityType, List<AbilityEffectValue> effects, String description) {
        this.effect = null;
        this.value = 0;
        this.description = description;
        this.faction = null;
        this.abilityType = abilityType;
        this.effects = new ArrayList<>(effects);
    }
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

    public AbilityType getAbilityType() {
        return abilityType;
    }

    public void setAbilityType(AbilityType type) {
        this.abilityType = type;
    }

    public boolean isScrapAbility() {
        return abilityType == AbilityType.SCRAP;
    }

    public boolean isAllyAbility() {
        return abilityType == AbilityType.ALLY;
    }

    public boolean isMainAbility() {
        return abilityType == AbilityType.MAIN;
    }

    public List<AbilityEffectValue> getEffects() {
        return new ArrayList<>(effects);
    }

    public void addEffect(AbilityEffect effectType, int value) {
        this.effects.add(new AbilityEffectValue(effectType, value));
    }

    public void addEffect(AbilityEffect effectType) {
        this.effects.add(new AbilityEffectValue(effectType, 0));
    }

    public int getEffectCount() {
        return effects.size();
    }

    public boolean hasEffect(AbilityEffect effectType) {
        return effects.stream().anyMatch(e -> e.getEffect() == effectType);
    }

    public int getValueForEffect(AbilityEffect effectType) {
        return effects.stream()
                .filter(e -> e.getEffect() == effectType)
                .mapToInt(AbilityEffectValue::getValue)
                .findFirst()
                .orElse(0);
    }

    public boolean isComplex() {
        return effects.size() > 1;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (abilityType != AbilityType.MAIN) {
            sb.append("[").append(abilityType.getDisplayName()).append("] ");
        }

        if (!effects.isEmpty()) {
            for (int i = 0; i < effects.size(); i++) {
                if (i > 0) {
                    sb.append(" + ");
                }
                sb.append(effects.get(i).toString());
            }
        } else if (effect != null) {
            sb.append(effect.getDisplayName());
            if (value > 0) {
                sb.append(" +").append(value);
            }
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
