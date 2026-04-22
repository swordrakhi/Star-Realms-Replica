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
        CardClassifier.registerCard("Port of Call", Card.CardType.OUTPOST, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Central Office", Card.CardType.BASE, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Blob Destroyer", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Batllecruiser", Card.CardType.SHIP,Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Brain World", Card.CardType.OUTPOST,Faction.MACHINE);
        CardClassifier.registerCard("Recycling Station", Card.CardType.OUTPOST, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Blob World", Card.CardType.BASE,Faction.BLOB);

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

        // Port of Call
        CardAbilityMapper.addAbility("Port of Call", new Ability(AbilityEffect.TRADE, 3, "Trade value"));
        Ability scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
        scrap.addEffect(AbilityEffect.DRAW, 1);
        scrap.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Port of Call", scrap);
        CardAbilityMapper.addAbility("Port of Call",new Ability(AbilityEffect.HEALTH,6,"Base health"));

        // Central Office
        CardAbilityMapper.addAbility("Central Office",  new Ability(AbilityEffect.TRADE, 2, "Trade value"));
        CardAbilityMapper.addAbility("Central Office",  new Ability(AbilityEffect.PlACE_TOP, "Place next ship you purchase at the top of deck"));
        Ability ally = new Ability(AbilityEffect.ALLY, "Ally: Draw a card");
        ally.addEffect(AbilityEffect.DRAW,1);
        CardAbilityMapper.addAbility("Central Office", ally);
        CardAbilityMapper.addAbility("Central Office",new Ability(AbilityEffect.HEALTH,6,"Base health"));


        // Blob Destroyer
        CardAbilityMapper.addAbility("Blob Destroyer", new Ability(AbilityEffect.DAMAGE,6,"Attack"));
        ally = new Ability(AbilityEffect.ALLY, "Ally: Destroy base + scrap trade row");
        ally.addEffect(AbilityEffect.DESTROY_BASE);
        ally.addEffect(AbilityEffect.SCRAP_T);
        CardAbilityMapper.addAbility("Blob Destroyer", ally);

        // Battlecruiser
        CardAbilityMapper.addAbility("Battlecruiser", new Ability(AbilityEffect.DAMAGE,5,"Attack"));
        CardAbilityMapper.addAbility("Battlecruiser", new Ability(AbilityEffect.DRAW,1,"Draw card"));
        ally = new Ability(AbilityEffect.ALLY, "Ally: Opponent discards");
        ally.addEffect(AbilityEffect.DISCARD_OPP,1);
        CardAbilityMapper.addAbility("Battlecruiser", ally);
        scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
        scrap.addEffect(AbilityEffect.DRAW, 1);
        scrap.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Battlecruiser",scrap);

        // Brain World
        CardAbilityMapper.addAbility("Brain World", new Ability(AbilityEffect.SCRAP,2,"Scrap 2 cards from your deck"));
        CardAbilityMapper.addAbility("Brain World", new Ability(AbilityEffect.DRAW,2,"Draw 2 cards"));
        CardAbilityMapper.addAbility("Brain World",new Ability(AbilityEffect.HEALTH,6,"Base health"));

        // Recycling Station
        CardAbilityMapper.addAbility("Recycling Station", new Ability(AbilityEffect.TRADE,1,"Trade value"));
        CardAbilityMapper.addAbility("Recycling Station", new Ability(AbilityEffect.DISCARD, 2,"Discard"));
        CardAbilityMapper.addAbility("Recycling Station", new Ability(AbilityEffect.DRAW,2,"Draw 2 cards"));
        CardAbilityMapper.addAbility("Recycling Station",new Ability(AbilityEffect.HEALTH,4,"Base health"));

        // Blob Destroyer
        CardAbilityMapper.addAbility("Blob Destroyer", new Ability(AbilityEffect.DAMAGE,5,"Attack"));
        CardAbilityMapper.addAbility("Blob Destroyer",new Ability(AbilityEffect.HEALTH,7,"Base health"));

    }
    private static void registerCardCosts() {
        // TODO: Add card costs here
        // Format: CardCostMapper.registerCost("Card Name", cost);
        CardCostMapper.registerCost("Port of Call", 6);
        CardCostMapper.registerCost("Central Office", 7);
        CardCostMapper.registerCost("Blob Destroyer", 6);
        CardCostMapper.registerCost("Battlecruiser",6);
        CardCostMapper.registerCost("Brain World",8);
        CardCostMapper.registerCost("Recycling Station",4);
        CardCostMapper.registerCost("Blob World", 8);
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
