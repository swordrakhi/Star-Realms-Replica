import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CardAbilityMapper implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Map<String, List<Ability>> cardAbilities = new HashMap<>();

    static {
        // Add your card ability mappings here
        // Format: addAbility("Card Name", new Ability(...));
    }

    public static void addAbility(String cardName, Ability ability) {
        if (ability != null) {
            cardAbilities.computeIfAbsent(cardName, k -> new ArrayList<>()).add(ability);
        }
    }

    public static void addAbilities(String cardName, List<Ability> abilities) {
        if (abilities != null && !abilities.isEmpty()) {
            cardAbilities.computeIfAbsent(cardName, k -> new ArrayList<>()).addAll(abilities);
        }
    }

    public static List<Ability> getAbilities(String cardName) {
        List<Ability> abilities = cardAbilities.get(cardName);
        if (abilities == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(abilities);
    }


    public static boolean hasAbilities(String cardName) {
        List<Ability> abilities = cardAbilities.get(cardName);
        return abilities != null && !abilities.isEmpty();
    }

    public static int getAbilityCount(String cardName) {
        return cardAbilities.getOrDefault(cardName, new ArrayList<>()).size();
    }

    public static boolean isCardRegistered(String cardName) {
        return cardAbilities.containsKey(cardName);
    }

    public static void clearAbilities(String cardName) {
        cardAbilities.remove(cardName);
    }
    public static void clearAllAbilities() {
        cardAbilities.clear();
    }

    public static Set<String> getRegisteredCards() {
        return new java.util.HashSet<>(cardAbilities.keySet());
    }

    public static int getRegisteredCardCount() {
        return cardAbilities.size();
    }

    public static boolean applyAbilitiesToCard(Card card) {
        if (card == null) {
            return false;
        }

        List<Ability> abilities = getAbilities(card.getName());
        if (abilities.isEmpty()) {
            return false;
        }

        for (Ability ability : abilities) {
            card.addAbility(ability);
        }
        return true;
    }

    public static Set<String> getCardsByAbilityEffect(AbilityEffect effect) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                if (ability.getEffect() == effect || ability.hasEffect(effect)) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }

    public static Set<String> getCardsByFaction(Faction faction) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                if (faction != null && ability.getFaction() == faction) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }


    public static Set<String> getCardsByAbilityType(AbilityType type) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                if (ability.getAbilityType() == type) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }

    public static Set<String> getScrapCards() {
        return getCardsByAbilityType(AbilityType.SCRAP);
    }

    public static Set<String> getAllyCards() {
        return getCardsByAbilityType(AbilityType.ALLY);
    }

    public static boolean hasScrapAbility(String cardName) {
        List<Ability> abilities = getAbilities(cardName);
        return abilities.stream().anyMatch(Ability::isScrapAbility);
    }

    public static boolean hasAllyAbility(String cardName) {
        List<Ability> abilities = getAbilities(cardName);
        return abilities.stream().anyMatch(Ability::isAllyAbility);
    }

    public static List<Ability> getScrapAbilities(String cardName) {
        List<Ability> result = new ArrayList<>();
        List<Ability> allAbilities = getAbilities(cardName);
        for (Ability ability : allAbilities) {
            if (ability.isScrapAbility()) {
                result.add(ability);
            }
        }
        return result;
    }

    public static List<Ability> getAllyAbilities(String cardName) {
        List<Ability> result = new ArrayList<>();
        List<Ability> allAbilities = getAbilities(cardName);
        for (Ability ability : allAbilities) {
            if (ability.isAllyAbility()) {
                result.add(ability);
            }
        }
        return result;
    }

    public static List<Ability> getMainAbilities(String cardName) {
        List<Ability> result = new ArrayList<>();
        List<Ability> allAbilities = getAbilities(cardName);
        for (Ability ability : allAbilities) {
            if (ability.isMainAbility()) {
                result.add(ability);
            }
        }
        return result;
    }

    public static Set<String> getComplexAbilityCards() {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                if (ability.isComplex()) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }


    public static Set<String> getCardsByEffect(AbilityEffect effect) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                if (ability.getEffect() == effect) {
                    result.add(entry.getKey());
                    break;
                }
                if (ability.hasEffect(effect)) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }
}
