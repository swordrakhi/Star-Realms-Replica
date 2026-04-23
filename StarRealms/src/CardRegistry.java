
public class CardRegistry {

    public static void initializeAll() {
        registerCardClassifications();
        registerCardAbilities();
        registerCardCosts();
    }
    private static void registerCardClassifications() {
        CardClassifier.registerCard("Battlecruiser", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Mech World", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Fleet HQ", Card.CardType.BASE,Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Blob Fighter", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Embassy Yacht", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Barter World", Card.CardType.BASE, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Missile Mech", Card.CardType.SHIP,Faction.MACHINE);
        CardClassifier.registerCard("Imperial Fighter", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Trading Post", Card.CardType.OUTPOST, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Supply Bot", Card.CardType.SHIP, Faction.MACHINE);
        CardClassifier.registerCard("Battle Mech", Card.CardType.SHIP, Faction.MACHINE);
        CardClassifier.registerCard("Machine Base", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Imperial Frigate", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Royal Redoubt", Card.CardType.OUTPOST, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Dreadnaught", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("War World", Card.CardType.OUTPOST, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Blob Destroyer", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Federation Shuttle", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        // In registerCardClassifications():
        CardClassifier.registerCard("Trade Escort", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Command Ship", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Flagship", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Survey Ship", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Corvette", Card.CardType.SHIP, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Battle Pod", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Trade Pod", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Ram", Card.CardType.SHIP, Faction.BLOB);
        // In registerCardClassifications():
        CardClassifier.registerCard("Blob Wheel", Card.CardType.BASE, Faction.BLOB);
        CardClassifier.registerCard("Blob World", Card.CardType.BASE, Faction.BLOB);
        CardClassifier.registerCard("The Hive", Card.CardType.BASE, Faction.BLOB);
        CardClassifier.registerCard("Trade Bot", Card.CardType.SHIP, Faction.MACHINE);
        CardClassifier.registerCard("Missile Bot", Card.CardType.SHIP, Faction.MACHINE);
        CardClassifier.registerCard("Patrol Mech", Card.CardType.SHIP, Faction.MACHINE);
        CardClassifier.registerCard("Neural Network", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Cutter", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Central Office", Card.CardType.BASE, Faction.TRADE_FEDERATION);
        // In registerCardClassifications():
        CardClassifier.registerCard("Blob Carrier", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Mothership", Card.CardType.SHIP, Faction.BLOB);
        CardClassifier.registerCard("Brain World", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Defense Center", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Junkyard", Card.CardType.OUTPOST, Faction.MACHINE);
        CardClassifier.registerCard("Space Station", Card.CardType.OUTPOST, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Recycling Station", Card.CardType.OUTPOST, Faction.STAR_EMPIRE);
        CardClassifier.registerCard("Barter Ship", Card.CardType.SHIP, Faction.TRADE_FEDERATION);
        CardClassifier.registerCard("Port of Call", Card.CardType.OUTPOST, Faction.TRADE_FEDERATION);
    }
    private static void registerCardAbilities() {
        // Battlecruiser
        Ability main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE,5);
        main.addEffect(AbilityEffect.DRAW,1);
        CardAbilityMapper.addAbility("Battlecruiser", main);
        Ability ally = new Ability(AbilityType.ALLY, "Ally: Discard op");
        ally.addEffect(AbilityEffect.DISCARD_OP,1);
        CardAbilityMapper.addAbility("Battlecruiser", ally);
        Ability scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy Base");
        scrap.addEffect(AbilityEffect.DRAW,1);
        scrap.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Battlecruiser", scrap);

        // Mech World
        Ability recur = new Ability(AbilityType.RECURRING, "Recurring");
        recur.addEffect(AbilityEffect.ALLYALL);
        CardAbilityMapper.addAbility("Mech World", recur);
        CardAbilityMapper.addAbility("Mech World", new Ability(AbilityEffect.HEALTH,6,"Base health"));

        // Fleet HQ
        recur = new Ability(AbilityType.RECURRING, "Recurring");
        recur.addEffect(AbilityEffect.SHIPDBOOST, 1);
        CardAbilityMapper.addAbility("Fleet HQ", recur);
        CardAbilityMapper.addAbility("Fleet HQ", new Ability(AbilityEffect.HEALTH, 8, "Base health"));

        // Blob Fighter
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE,3);
        CardAbilityMapper.addAbility("Blob Fighter", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DRAW,1);
        CardAbilityMapper.addAbility("Blob Fighter", ally);

        // Embassy Yacht
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.AUTHORITY,3);
        main.addEffect(AbilityEffect.TRADE, 2);
        CardAbilityMapper.addAbility("Embassy Yacht",main);

        // Barter World
        Ability orr = new Ability(AbilityType.ORR, "A or T");
        orr.addEffect(AbilityEffect.AUTHORITY,2);
        orr.addEffect(AbilityEffect.TRADE,2);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.DAMAGE,5);
        CardAbilityMapper.addAbility("Barter World", orr);
        CardAbilityMapper.addAbility("Barter World", scrap);
        CardAbilityMapper.addAbility("Barter World", new Ability(AbilityEffect.HEALTH,4,"Base Health"));

        // Missile Mech
        main = new Ability(AbilityType.MAIN,"Main");
        main.addEffect(AbilityEffect.DAMAGE,6);
        main.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Missile Mech",main);
        ally = new Ability(AbilityType.ALLY,"Ally");
        ally.addEffect(AbilityEffect.DRAW,1);
        CardAbilityMapper.addAbility("Missile Mech",ally);

        // Imperial Fighter
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE,2);
        main.addEffect(AbilityEffect.DISCARD_OP,1);
        CardAbilityMapper.addAbility("Imperial Fighter", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE,2);
        CardAbilityMapper.addAbility("Imperial Fighter",ally);

        // Trading Post
        orr = new Ability(AbilityType.ORR, "A or T");
        orr.addEffect(AbilityEffect.AUTHORITY,1);
        orr.addEffect(AbilityEffect.TRADE,1);
        CardAbilityMapper.addAbility("Trading Post", orr);
        scrap = new Ability(AbilityType.SCRAP, "Damage");
        scrap.addEffect(AbilityEffect.DAMAGE,3);
        CardAbilityMapper.addAbility("Trading Post", scrap);
        CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.HEALTH, 4, "Base health"));

        // In registerCardAbilities():

// Supply Bot
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 2);
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Supply Bot", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Supply Bot", ally);

// Battle Mech
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 4);
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Battle Mech", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Battle Mech", ally);

// Machine Base
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DRAW, 1);
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Machine Base", main);
        CardAbilityMapper.addAbility("Machine Base", new Ability(AbilityEffect.HEALTH, 6, "Base health"));

// Imperial Frigate
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 4);
        main.addEffect(AbilityEffect.DISCARD_OP, 1);
        CardAbilityMapper.addAbility("Imperial Frigate", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Imperial Frigate", ally);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Imperial Frigate", scrap);

// Royal Redoubt
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 3);
        CardAbilityMapper.addAbility("Royal Redoubt", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DISCARD_OP, 1);
        CardAbilityMapper.addAbility("Royal Redoubt", ally);
        CardAbilityMapper.addAbility("Royal Redoubt", new Ability(AbilityEffect.HEALTH, 6, "Base health"));

// Dreadnaught
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 7);
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Dreadnaught", main);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.DAMAGE, 5);
        CardAbilityMapper.addAbility("Dreadnaught", scrap);

// War World
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 3);
        CardAbilityMapper.addAbility("War World", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 4);
        CardAbilityMapper.addAbility("War World", ally);
        CardAbilityMapper.addAbility("War World", new Ability(AbilityEffect.HEALTH, 4, "Base health"));

// Blob Destroyer
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 6);
        CardAbilityMapper.addAbility("Blob Destroyer", main);
        ally = new Ability(AbilityType.ALLY, "Ally: Destroy Base or Scrap Trade Row");
        ally.addEffect(AbilityEffect.DESTROY_BASE);
        ally.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Blob Destroyer", ally);

// Federation Shuttle
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 2);
        CardAbilityMapper.addAbility("Federation Shuttle", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.AUTHORITY, 4);
        CardAbilityMapper.addAbility("Federation Shuttle", ally);

        // In registerCardAbilities():

// Trade Escort
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 4);
        main.addEffect(AbilityEffect.AUTHORITY, 4);
        CardAbilityMapper.addAbility("Trade Escort", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Trade Escort", ally);

// Command Ship
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 4);
        main.addEffect(AbilityEffect.AUTHORITY, 5);
        main.addEffect(AbilityEffect.DRAW, 2);
        CardAbilityMapper.addAbility("Command Ship", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Command Ship", ally);

// Flagship
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 5);
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Flagship", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.AUTHORITY, 5);
        CardAbilityMapper.addAbility("Flagship", ally);

// Survey Ship
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 1);
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Survey Ship", main);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.DISCARD_OP, 1);
        CardAbilityMapper.addAbility("Survey Ship", scrap);

// Corvette
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 1);
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Corvette", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Corvette", ally);

// Battle Pod
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 4);
        main.addEffect(AbilityEffect.SCRAP, 1); // scrap a card in the trade row
        CardAbilityMapper.addAbility("Battle Pod", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Battle Pod", ally);

// Trade Pod
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 3);
        CardAbilityMapper.addAbility("Trade Pod", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Trade Pod", ally);

// Ram
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 5);
        CardAbilityMapper.addAbility("Ram", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Ram", ally);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.TRADE, 3);
        CardAbilityMapper.addAbility("Ram", scrap);

// In registerCardAbilities():

// Blob Wheel
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 1);
        CardAbilityMapper.addAbility("Blob Wheel", main);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.TRADE, 3);
        CardAbilityMapper.addAbility("Blob Wheel", scrap);
        CardAbilityMapper.addAbility("Blob Wheel", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// Blob World
// ORR here represents the "choose one" between flat combat or draw-per-blob
        orr = new Ability(AbilityType.ORR, "5 Combat OR Draw per Blob played");
        orr.addEffect(AbilityEffect.DAMAGE, 5);
        orr.addEffect(AbilityEffect.DRAW, 1); // engine should scale this by blob cards played this turn
        CardAbilityMapper.addAbility("Blob World", orr);
        CardAbilityMapper.addAbility("Blob World", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// The Hive
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 3);
        CardAbilityMapper.addAbility("The Hive", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("The Hive", ally);
        CardAbilityMapper.addAbility("The Hive", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// Trade Bot
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 1);
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Trade Bot", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Trade Bot", ally);

// Missile Bot
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 2);
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Missile Bot", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Missile Bot", ally);

// Patrol Mech
        orr = new Ability(AbilityType.ORR, "3 Trade OR 5 Combat");
        orr.addEffect(AbilityEffect.TRADE, 3);
        orr.addEffect(AbilityEffect.DAMAGE, 5);
        CardAbilityMapper.addAbility("Patrol Mech", orr);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Patrol Mech", ally);

// Neural Network
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Neural Network", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Neural Network", ally);
        CardAbilityMapper.addAbility("Neural Network", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// Cutter
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 2);
        main.addEffect(AbilityEffect.AUTHORITY, 4);
        CardAbilityMapper.addAbility("Cutter", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 4);
        CardAbilityMapper.addAbility("Cutter", ally);

// Central Office
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 2);
        main.addEffect(AbilityEffect.PlACE_TOP, 1);
        CardAbilityMapper.addAbility("Central Office", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.AUTHORITY, 3);
        CardAbilityMapper.addAbility("Central Office", ally);
        CardAbilityMapper.addAbility("Central Office", new Ability(AbilityEffect.HEALTH, 6, "Base health"));

        // In registerCardAbilities():

// Blob Carrier
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 7);
        CardAbilityMapper.addAbility("Blob Carrier", main);
        ally = new Ability(AbilityType.ALLY, "Ally: Acquire free ship to top of deck");
        ally.addEffect(AbilityEffect.ACQUIRE, 1);
        ally.addEffect(AbilityEffect.PlACE_TOP, 1);
        CardAbilityMapper.addAbility("Blob Carrier", ally);

// Mothership
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 6);
        main.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Mothership", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Mothership", ally);

// Brain World
// Engine should allow player to scrap 0, 1, or 2 cards and draw equal to scrapped count
        main = new Ability(AbilityType.MAIN, "Main: Scrap up to 2, draw per scrapped");
        main.addEffect(AbilityEffect.SCRAP, 2);
        main.addEffect(AbilityEffect.DRAW, 2); // engine should scale draw to match scrap count chosen
        CardAbilityMapper.addAbility("Brain World", main);
        CardAbilityMapper.addAbility("Brain World", new Ability(AbilityEffect.HEALTH, 6, "Base health"));

// Defense Center
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 3);
        CardAbilityMapper.addAbility("Defense Center", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.AUTHORITY, 2);
        CardAbilityMapper.addAbility("Defense Center", ally);
        CardAbilityMapper.addAbility("Defense Center", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// Junkyard
        main = new Ability(AbilityType.MAIN, "Main: Scrap a card from hand or discard");
        main.addEffect(AbilityEffect.SCRAP, 1);
        CardAbilityMapper.addAbility("Junkyard", main);
        CardAbilityMapper.addAbility("Junkyard", new Ability(AbilityEffect.HEALTH, 5, "Base health"));

// Space Station
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Space Station", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Space Station", ally);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.TRADE, 4);
        CardAbilityMapper.addAbility("Space Station", scrap);
        CardAbilityMapper.addAbility("Space Station", new Ability(AbilityEffect.HEALTH, 4, "Base health"));

// Recycling Station
// ORR between gaining trade or discarding/drawing up to 2
        orr = new Ability(AbilityType.ORR, "1 Trade OR Discard up to 2 then draw that many");
        orr.addEffect(AbilityEffect.TRADE, 1);
        orr.addEffect(AbilityEffect.DISCARD, 2); // engine should treat discard count as draw count too
        CardAbilityMapper.addAbility("Recycling Station", orr);
        CardAbilityMapper.addAbility("Recycling Station", new Ability(AbilityEffect.HEALTH, 4, "Base health"));

// Barter Ship
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 2);
        CardAbilityMapper.addAbility("Barter Ship", main);
        ally = new Ability(AbilityType.ALLY, "Ally");
        ally.addEffect(AbilityEffect.DAMAGE, 2);
        CardAbilityMapper.addAbility("Barter Ship", ally);
        scrap = new Ability(AbilityType.SCRAP, "Scrap");
        scrap.addEffect(AbilityEffect.AUTHORITY, 5);
        CardAbilityMapper.addAbility("Barter Ship", scrap);

// Port of Call
        main = new Ability(AbilityType.MAIN, "Main");
        main.addEffect(AbilityEffect.TRADE, 3);
        CardAbilityMapper.addAbility("Port of Call", main);
        scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw and Destroy Base");
        scrap.addEffect(AbilityEffect.DRAW, 1);
        scrap.addEffect(AbilityEffect.DESTROY_BASE);
        CardAbilityMapper.addAbility("Port of Call", scrap);
        CardAbilityMapper.addAbility("Port of Call", new Ability(AbilityEffect.HEALTH, 6, "Base health"));
    }
    private static void registerCardCosts() {
        CardCostMapper.registerCost("Battlecruiser", 6);
        CardCostMapper.registerCost("Mech World", 5);
        CardCostMapper.registerCost("Fleet HQ", 8);
        CardCostMapper.registerCost("Blob Fighter",1);
        CardCostMapper.registerCost("Embassy Yacht", 3);
        CardCostMapper.registerCost("Barter World", 4);
        CardCostMapper.registerCost("Missile Mech", 6);
        CardCostMapper.registerCost("Imperial Fighter", 1);
        CardCostMapper.registerCost("Trading Post", 3);
        CardCostMapper.registerCost("Supply Bot", 3);
        CardCostMapper.registerCost("Battle Mech", 5);
        CardCostMapper.registerCost("Machine Base", 7);
        CardCostMapper.registerCost("Imperial Frigate", 3);
        CardCostMapper.registerCost("Royal Redoubt", 6);
        CardCostMapper.registerCost("Dreadnaught", 7);
        CardCostMapper.registerCost("War World", 5);
        CardCostMapper.registerCost("Blob Destroyer", 4);
        CardCostMapper.registerCost("Federation Shuttle", 1);
        // In registerCardCosts():
        CardCostMapper.registerCost("Trade Escort", 5);
        CardCostMapper.registerCost("Command Ship", 8);
        CardCostMapper.registerCost("Flagship", 6);
        CardCostMapper.registerCost("Survey Ship", 3);
        CardCostMapper.registerCost("Corvette", 2);
        CardCostMapper.registerCost("Battle Pod", 2);
        CardCostMapper.registerCost("Trade Pod", 2);
        CardCostMapper.registerCost("Ram", 3);
        // In registerCardCosts():
        CardCostMapper.registerCost("Blob Wheel", 3);
        CardCostMapper.registerCost("Blob World", 8);
        CardCostMapper.registerCost("The Hive", 5);
        CardCostMapper.registerCost("Trade Bot", 1);
        CardCostMapper.registerCost("Missile Bot", 2);
        CardCostMapper.registerCost("Patrol Mech", 4);
        CardCostMapper.registerCost("Neural Network", 5);
        CardCostMapper.registerCost("Cutter", 2);
        CardCostMapper.registerCost("Central Office", 7);
        // In registerCardCosts():
        CardCostMapper.registerCost("Blob Carrier", 6);
        CardCostMapper.registerCost("Mothership", 5);
        CardCostMapper.registerCost("Brain World", 8);
        CardCostMapper.registerCost("Defense Center", 5);
        CardCostMapper.registerCost("Junkyard", 6);
        CardCostMapper.registerCost("Space Station", 4);
        CardCostMapper.registerCost("Recycling Station", 4);
        CardCostMapper.registerCost("Barter Ship", 4);
        CardCostMapper.registerCost("Port of Call", 6);


    }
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
    public static void printRegistryStatus() {
        System.out.println(getRegistryStatus());
    }
}
