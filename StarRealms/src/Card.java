import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Card implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private int cost;
    private CardType cardType;
    private String description;
    private List<Ability> abilities;
    private String imagePath;

    public enum CardType {
        SHIP,
        BASE,
        OUTPOST,
        FIGHTER,
        EXPLORER
    }

    public Card(String name, int cost, CardType cardType, String description, String imagePath) {
        this.name = name;
        this.cost = cost;
        this.cardType = cardType;
        this.description = description;
        this.imagePath = imagePath;
        this.abilities = new ArrayList<>();
    }
    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public CardType getCardType() {
        return cardType;
    }

    public String getDescription() {
        return description;
    }

    public List<Ability> getAbilities() {
        return new ArrayList<>(abilities);
    }

    public String getImagePath() {
        return imagePath;
    }

    public void addAbility(Ability ability) {
        if (ability != null) {
            abilities.add(ability);
        }
    }

    public void removeAbility(Ability ability) {
        abilities.remove(ability);
    }

    public void clearAbilities() {
        abilities.clear();
    }

    public int getTotalDamage() {
        return abilities.stream()
                .filter(a -> a.getEffect() == AbilityEffect.DAMAGE)
                .mapToInt(Ability::getValue)
                .sum();
    }
    public int getTotalAuthority() {
        return abilities.stream()
                .filter(a -> a.getEffect() == AbilityEffect.AUTHORITY)
                .mapToInt(Ability::getValue)
                .sum();
    }
    public int getTotalTrade() {
        return abilities.stream()
                .filter(a -> a.getEffect() == AbilityEffect.TRADE)
                .mapToInt(Ability::getValue)
                .sum();
    }
    public boolean hasAbilityEffect(AbilityEffect effect) {
        return abilities.stream().anyMatch(a -> a.getEffect() == effect);
    }
    public int getDrawCount() {
        return abilities.stream()
                .filter(a -> a.getEffect() == AbilityEffect.DRAW)
                .mapToInt(Ability::getValue)
                .sum();
    }
    public boolean isScrapable() {
        return hasAbilityEffect(AbilityEffect.SCRAP);
    }

    @Override
    public String toString() {
        return name + " (" + cost + "₾) - " + cardType + "\n" +
                "Abilities: " + abilities.size() +
                (abilities.isEmpty() ? " (none)" : "");
    }
}
