/**
 * CardRegistry - Centralized configuration for all card data
 *
 * This class serves as a single point to register and configure:
 * - Card classifications (SHIP vs BASE, etc.)
 * - Card abilities
 *
 * Usage:
 * 1. Add card classifications in registerCardClassifications()
 * 2. Add card abilities in registerCardAbilities()
 * 3. Call initializeAll() once at game startup
 *
 * This keeps all game data organized and makes it easy to configure
 * or update card properties without modifying multiple files.
 */
public class CardRegistry {

    /**
     * Initialize all card data (classifications and abilities).
     * Call this once when the game starts, before any cards are created.
     */
    public static void initializeAll() {
        registerCardClassifications();
        registerCardAbilities();
        registerCardCosts();
    }

    /**
     * Register all card type classifications here.
     * Classify each card as SHIP, BASE, OUTPOST, etc.
     *
     * Example:
     * CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
     * CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
     */
    private static void registerCardClassifications() {
        CardClassifier.registerCard("Blob Destroyer", Card.CardType.SHIP);
        CardClassifier.registerCard("Central Office", Card.CardType.BASE);
        CardClassifier.registerCard("Port of Call", Card.CardType.OUTPOST);

        // TODO: Add card classifications here
        // Format: CardClassifier.registerCard("Card Name", Card.CardType.TYPE);
        //
        // Example classifications:
        // CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
        // CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
        // CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
        // CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
    }

    /**
     * Register all card abilities here.
     * Add abilities for each card in the trade deck.
     *
     * Example:
     * CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
     * CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.TRADE, 1, "Trade value"));
     */
    private static void registerCardAbilities() {
        // Blob Destroyer - 6 attack with ally scrap/destroy base
        CardAbilityMapper.addAbility("Blob Destroyer",
                new Ability(AbilityEffect.DAMAGE, 6, "Direct attack"));
        CardAbilityMapper.addAbility("Blob Destroyer",
                new Ability(AbilityEffect.SCRAP, 1, Faction.BLOB, "Ally: Scrap card"));
        CardAbilityMapper.addAbility("Blob Destroyer",
                new Ability(AbilityEffect.DESTROY_BASE, 1, Faction.BLOB, "Ally: Destroy base"));
        CardAbilityMapper.addAbility("Central Office",
                new Ability(AbilityEffect.AUTHORITY, 6, "Base Health"));
        // In registerCardAbilities()
// Main ability: 2 trade
        CardAbilityMapper.addAbility("Central Office",
                new Ability(AbilityEffect.TRADE, 2, "Trade value"));

// Special ability: Put next ship on top of deck
// (Using TRANSFER to represent moving cards between zones)
        CardAbilityMapper.addAbility("Central Office",
                new Ability(AbilityEffect.TRANSFER, 1, "Put next ship on top of deck"));

// Ally ability: Draw a card
        CardAbilityMapper.addAbility("Central Office",
                new Ability(AbilityEffect.DRAW, 1, Faction.TRADE_FEDERATION, "Ally: Draw a card"));
        // TODO: Add card abilities here
        // Format: CardAbilityMapper.addAbility("Card Name", new Ability(...));
        //
        // Example abilities:
        // CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.DAMAGE, 2, "Basic attack"));
        // CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.TRADE, 1, "Trade value"));
        // CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.AUTHORITY, 3, "Defense"));
        // CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.TRADE, 2, "Extra trade"));
    }
    private static void registerCardCosts() {
        // TODO: Add card costs here
        // Format: CardCostMapper.registerCost("Card Name", cost);
        CardCostMapper.registerCost("Central Office", 7);
        CardCostMapper.registerCost("Blob Destroyer", 6);
        CardCostMapper.registerCost("Port of Call", 6);
        // Add all your cards here
    }
    /**
     * Utility method to get a summary of registered cards.
     * Useful for debugging and verification.
     *
     * @return A formatted string showing registered cards and their classifications
     */
    public static String getRegistryStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Card Registry Status ===\n");

        int classifiedCount = CardClassifier.getRegisteredCardCount();
        int abilityCount = CardAbilityMapper.getRegisteredCardCount();

        sb.append("Cards with classifications: ").append(classifiedCount).append("\n");
        sb.append("Cards with abilities: ").append(abilityCount).append("\n");

        sb.append("\nShips:\n");
        for (String card : CardClassifier.getCardsByType(Card.CardType.SHIP)) {
            int abilityCount2 = CardAbilityMapper.getAbilityCount(card);
            sb.append("  - ").append(card).append(" (").append(abilityCount2).append(" abilities)\n");
        }

        sb.append("\nBases:\n");
        for (String card : CardClassifier.getCardsByType(Card.CardType.BASE)) {
            int abilityCount2 = CardAbilityMapper.getAbilityCount(card);
            sb.append("  - ").append(card).append(" (").append(abilityCount2).append(" abilities)\n");
        }

        return sb.toString();
    }

    /**
     * Prints the registry status to console.
     * Useful for debugging.
     */
    public static void printRegistryStatus() {
        System.out.println(getRegistryStatus());
    }
}
