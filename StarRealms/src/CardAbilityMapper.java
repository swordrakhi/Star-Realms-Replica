import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps card names to their abilities.
 * This system allows for centralized management of card abilities.
 * Populate this with card names and their corresponding abilities.
 */
public class CardAbilityMapper implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final Map<String, List<Ability>> cardAbilities = new HashMap<>();

    static {
        // Initialize with default ability mappings
        // Add your card ability mappings here
        // Format: addAbility("Card Name", new Ability(...));
    }

    /**
     * Adds an ability to a specific card.
     * Creates a new entry if the card doesn't exist yet.
     *
     * @param cardName The name of the card
     * @param ability The ability to add
     */
    public static void addAbility(String cardName, Ability ability) {
        if (ability != null) {
            cardAbilities.computeIfAbsent(cardName, k -> new ArrayList<>()).add(ability);
        }
    }

    /**
     * Adds multiple abilities to a specific card.
     *
     * @param cardName The name of the card
     * @param abilities A list of abilities to add
     */
    public static void addAbilities(String cardName, List<Ability> abilities) {
        if (abilities != null && !abilities.isEmpty()) {
            cardAbilities.computeIfAbsent(cardName, k -> new ArrayList<>()).addAll(abilities);
        }
    }

    /**
     * Gets all abilities for a specific card.
     * Returns a copy to prevent external modification.
     *
     * @param cardName The name of the card
     * @return A list of abilities for the card, or an empty list if none exist
     */
    public static List<Ability> getAbilities(String cardName) {
        List<Ability> abilities = cardAbilities.get(cardName);
        if (abilities == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(abilities);
    }

    /**
     * Checks if a card has any abilities mapped.
     *
     * @param cardName The name of the card
     * @return true if the card has abilities, false otherwise
     */
    public static boolean hasAbilities(String cardName) {
        List<Ability> abilities = cardAbilities.get(cardName);
        return abilities != null && !abilities.isEmpty();
    }

    /**
     * Gets the number of abilities for a specific card.
     *
     * @param cardName The name of the card
     * @return The count of abilities
     */
    public static int getAbilityCount(String cardName) {
        return cardAbilities.getOrDefault(cardName, new ArrayList<>()).size();
    }

    /**
     * Checks if a card has been registered with any abilities.
     *
     * @param cardName The name of the card
     * @return true if the card is registered, false otherwise
     */
    public static boolean isCardRegistered(String cardName) {
        return cardAbilities.containsKey(cardName);
    }

    /**
     * Removes all abilities for a specific card.
     *
     * @param cardName The name of the card
     */
    public static void clearAbilities(String cardName) {
        cardAbilities.remove(cardName);
    }

    /**
     * Clears all ability mappings.
     * Use with caution - this removes all mappings.
     */
    public static void clearAllAbilities() {
        cardAbilities.clear();
    }

    /**
     * Gets all registered card names that have abilities.
     *
     * @return A set of all card names with mapped abilities
     */
    public static Set<String> getRegisteredCards() {
        return new java.util.HashSet<>(cardAbilities.keySet());
    }

    /**
     * Gets the total number of registered cards.
     *
     * @return The count of cards with mapped abilities
     */
    public static int getRegisteredCardCount() {
        return cardAbilities.size();
    }

    /**
     * Applies abilities to a card by looking up the card name.
     * Returns true if abilities were found and applied, false otherwise.
     *
     * @param card The card to apply abilities to
     * @return true if abilities were applied, false if none were found
     */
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

    /**
     * Gets all cards that have a specific ability effect.
     *
     * @param effect The AbilityEffect to search for
     * @return A set of card names that have this ability effect
     */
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

    /**
     * Gets all cards that have abilities from a specific faction.
     *
     * @param faction The Faction to search for
     * @return A set of card names that have faction-based abilities
     */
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

    // ===== NEW METHODS FOR ENHANCED ABILITY SYSTEM =====

    /**
     * Gets all cards that have scrap abilities.
     *
     * @return A set of card names that have scrap abilities
     */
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

    /**
     * Gets all cards that have scrap abilities.
     * Convenience method for getCardsByAbilityType(AbilityType.SCRAP)
     *
     * @return A set of card names with scrap abilities
     */
    public static Set<String> getScrapCards() {
        return getCardsByAbilityType(AbilityType.SCRAP);
    }

    /**
     * Gets all cards that have ally bonus abilities.
     * Convenience method for getCardsByAbilityType(AbilityType.ALLY)
     *
     * @return A set of card names with ally bonus abilities
     */
    public static Set<String> getAllyCards() {
        return getCardsByAbilityType(AbilityType.ALLY);
    }

    /**
     * Checks if a specific card has a scrap ability.
     *
     * @param cardName The name of the card
     * @return true if the card has a scrap ability, false otherwise
     */
    public static boolean hasScrapAbility(String cardName) {
        List<Ability> abilities = getAbilities(cardName);
        return abilities.stream().anyMatch(Ability::isScrapAbility);
    }

    /**
     * Checks if a specific card has an ally bonus ability.
     *
     * @param cardName The name of the card
     * @return true if the card has an ally bonus, false otherwise
     */
    public static boolean hasAllyAbility(String cardName) {
        List<Ability> abilities = getAbilities(cardName);
        return abilities.stream().anyMatch(Ability::isAllyAbility);
    }

    /**
     * Gets all scrap abilities for a specific card.
     *
     * @param cardName The name of the card
     * @return A list of scrap abilities for this card
     */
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

    /**
     * Gets all ally bonus abilities for a specific card.
     *
     * @param cardName The name of the card
     * @return A list of ally abilities for this card
     */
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

    /**
     * Gets all main abilities for a specific card (non-scrap, non-ally).
     *
     * @param cardName The name of the card
     * @return A list of main abilities for this card
     */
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

    /**
     * Gets all cards that have complex abilities (multiple effects per ability).
     *
     * @return A set of card names with complex abilities
     */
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

    /**
     * Gets all cards that have a specific effect within any of their abilities.
     * More thorough than getCardsByAbilityEffect - checks all effects in complex abilities too.
     *
     * @param effect The AbilityEffect to search for
     * @return A set of card names that have this effect
     */
    public static Set<String> getCardsByEffect(AbilityEffect effect) {
        Set<String> result = new java.util.HashSet<>();
        for (Map.Entry<String, List<Ability>> entry : cardAbilities.entrySet()) {
            for (Ability ability : entry.getValue()) {
                // Check primary effect (backward compatibility)
                if (ability.getEffect() == effect) {
                    result.add(entry.getKey());
                    break;
                }
                // Check all effects in complex abilities
                if (ability.hasEffect(effect)) {
                    result.add(entry.getKey());
                    break;
                }
            }
        }
        return result;
    }
}
