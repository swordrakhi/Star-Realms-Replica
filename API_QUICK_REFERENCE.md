# Card System API - Quick Reference

## CardClassifier - Quick Reference

### Registering Cards
```java
CardClassifier.registerCard("Card Name", Card.CardType.SHIP);
CardClassifier.registerCard("Card Name", Card.CardType.BASE);
```

### Checking Card Types
```java
Card.CardType type = CardClassifier.getCardType("Card Name");
boolean isShip = CardClassifier.isShip("Card Name");
boolean isBase = CardClassifier.isBase("Card Name");
```

### Querying
```java
Set<String> ships = CardClassifier.getCardsByType(Card.CardType.SHIP);
Set<String> bases = CardClassifier.getCardsByType(Card.CardType.BASE);
boolean registered = CardClassifier.isCardRegistered("Card Name");
int totalCards = CardClassifier.getRegisteredCardCount();
Set<String> allCards = CardClassifier.getRegisteredCards();
```

### Maintenance
```java
CardClassifier.clearAllClassifications();  // Nuclear option - removes everything
```

---

## CardAbilityMapper - Quick Reference

### Adding Abilities
```java
// Single ability
CardAbilityMapper.addAbility("Card Name", 
    new Ability(AbilityEffect.DAMAGE, 2, "Description"));

// Multiple abilities
List<Ability> abilities = new ArrayList<>();
abilities.add(new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
abilities.add(new Ability(AbilityEffect.TRADE, 1, "Trade"));
CardAbilityMapper.addAbilities("Card Name", abilities);

// With faction bonus
CardAbilityMapper.addAbility("Card Name", 
    new Ability(AbilityEffect.ALLY, 2, Faction.TRADE_FEDERATION, "Bonus"));
```

### Retrieving Abilities
```java
List<Ability> abilities = CardAbilityMapper.getAbilities("Card Name");
boolean hasAbilities = CardAbilityMapper.hasAbilities("Card Name");
int abilityCount = CardAbilityMapper.getAbilityCount("Card Name");
```

### Applying to Cards
```java
boolean applied = CardAbilityMapper.applyAbilitiesToCard(card);
// Returns true if abilities were found and applied, false otherwise
```

### Querying
```java
boolean registered = CardAbilityMapper.isCardRegistered("Card Name");
int totalRegistered = CardAbilityMapper.getRegisteredCardCount();
Set<String> allCards = CardAbilityMapper.getRegisteredCards();

// Advanced queries
Set<String> damageCards = CardAbilityMapper.getCardsByAbilityEffect(AbilityEffect.DAMAGE);
Set<String> tradeCards = CardAbilityMapper.getCardsByAbilityEffect(AbilityEffect.TRADE);
```

### Maintenance
```java
CardAbilityMapper.clearAbilities("Card Name");  // Clear for specific card
CardAbilityMapper.clearAllAbilities();          // Clear everything
```

---

## CardRegistry - Quick Reference

### Initialization
```java
true CardRegistry.initializeAll();  // Called automatically by GameState
```

### Status
```java
String status = CardRegistry.getRegistryStatus();  // Get as string
CardRegistry.printRegistryStatus();                 // Print to console
```

---

## Ability Constructor Options

### With Effect and Value
```java
new Ability(AbilityEffect.DAMAGE, 2, "Destroys ships")
```

### With Effect Only
```java
new Ability(AbilityEffect.SCRAP, "Removes card from game")
```

### With Effect, Value, and Faction
```java
new Ability(AbilityEffect.ALLY, 3, Faction.TRADE_FEDERATION, "Ally bonus")
```

---

## Card Types Available

```java
Card.CardType.SHIP        // Flying combat units
Card.CardType.BASE        // Permanent structures
Card.CardType.OUTPOST     // Special type of base
Card.CardType.FIGHTER     // Small combat unit
Card.CardType.EXPLORER    // Starting card
```

---

## Ability Effects Available

```java
AbilityEffect.DAMAGE         // Damage to opponent
AbilityEffect.AUTHORITY      // Defense points
AbilityEffect.TRADE          // Trade value for purchases
AbilityEffect.DRAW           // Draw additional cards
AbilityEffect.SCRAP          // Remove from game
AbilityEffect.ACQUIRE        // Purchase cards
AbilityEffect.DISCARD        // Discard cards
AbilityEffect.ALLY           // Faction bonus
AbilityEffect.DESTROY_BASE   // Remove opponent base
AbilityEffect.TRANSFER       // Move between zones
```

---

## Examples

### Example 1: Simple Ship with One Ability
```java
CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
CardAbilityMapper.addAbility("Fighter", 
    new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
```

### Example 2: Complex Ship with Multiple Abilities
```java
CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.DAMAGE, 2, "Attack power"));
CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.TRADE, 1, "Trade value"));
CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.ALLY, 1, Faction.TRADE_FEDERATION, "Ally bonus"));
```

### Example 3: Base with Defense
```java
CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
CardAbilityMapper.addAbility("Battle Fortress", 
    new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
CardAbilityMapper.addAbility("Battle Fortress", 
    new Ability(AbilityEffect.DRAW, 1, "Draw a card"));
```

### Example 4: Verify Everything Worked
```java
// Print status
CardRegistry.printRegistryStatus();

// Check specific card
List<Ability> corvAbilities = CardAbilityMapper.getAbilities("Corvette");
System.out.println("Corvette has " + corvAbilities.size() + " abilities");

// Find all ships
Set<String> allShips = CardClassifier.getCardsByType(Card.CardType.SHIP);
System.out.println("Total ships registered: " + allShips.size());
```

---

## Common Patterns

### Register Multiple Cards at Once
```java
String[] shipNames = {"Fighter", "Corvette", "Dreadnought"};
for (String name : shipNames) {
    CardClassifier.registerCard(name, Card.CardType.SHIP);
}

String[] baseNames = {"Battle Fortress", "Trading Station"};
for (String name : baseNames) {
    CardClassifier.registerCard(name, Card.CardType.BASE);
}
```

### Add Same Ability to Multiple Cards
```java
String[] allCards = {"Fighter", "Corvette", "Dreadnought"};
for (String card : allCards) {
    CardAbilityMapper.addAbility(card, 
        new Ability(AbilityEffect.DAMAGE, 1, "Base attack"));
}
```

### Check Registry Status
```java
System.out.println("Ships: " + CardClassifier.getCardsByType(Card.CardType.SHIP).size());
System.out.println("Bases: " + CardClassifier.getCardsByType(Card.CardType.BASE).size());
System.out.println("Total ability-mapped cards: " + CardAbilityMapper.getRegisteredCardCount());
```
