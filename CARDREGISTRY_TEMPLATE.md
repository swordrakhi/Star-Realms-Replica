# CardRegistry.java - Fill-In-The-Blank Template

This file shows you exactly what to edit in `src/CardRegistry.java` to add your cards.

## What to Do

1. Open `src/CardRegistry.java`
2. Find the `registerCardClassifications()` method
3. Replace the TODO section with your card classifications (see STEP 1 below)
4. Find the `registerCardAbilities()` method
5. Replace the TODO section with your card abilities (see STEP 2 below)
6. Save the file
7. Done! Your cards are ready to use.

---

## STEP 1: Add Card Classifications

### Find This in CardRegistry.java:
```java
private static void registerCardClassifications() {
    // TODO: Add card classifications here
    // Format: CardClassifier.registerCard("Card Name", Card.CardType.TYPE);
    // 
    // Example classifications:
    // CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    // CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
    // CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    // CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
}
```

### Replace With (Your Cards):
```java
private static void registerCardClassifications() {
    // Ships
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
    
    // Bases
    CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Station", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
}
```

### Card Type Options:
- `Card.CardType.SHIP` - Combat vessels
- `Card.CardType.BASE` - Permanent structures
- `Card.CardType.OUTPOST` - Special bases
- `Card.CardType.EXPLORER` - Explorer cards
- `Card.CardType.FIGHTER` - Fighter ships

---

## STEP 2: Add Card Abilities

### Find This in CardRegistry.java:
```java
private static void registerCardAbilities() {
    // TODO: Add card abilities here
    // Format: CardAbilityMapper.addAbility("Card Name", new Ability(...));
    //
    // Example abilities:
    // CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.DAMAGE, 2, "Basic attack"));
    // CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    // CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.AUTHORITY, 3, "Defense"));
    // CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.TRADE, 2, "Extra trade"));
}
```

### Replace With (Your Abilities):
```java
private static void registerCardAbilities() {
    // Fighter
    CardAbilityMapper.addAbility("Fighter", 
        new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
    
    // Corvette
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Dreadnought
    CardAbilityMapper.addAbility("Dreadnought", 
        new Ability(AbilityEffect.DAMAGE, 3, "Heavy attack"));
    CardAbilityMapper.addAbility("Dreadnought", 
        new Ability(AbilityEffect.DRAW, 1, "Draw extra card"));
    
    // Battle Fortress
    CardAbilityMapper.addAbility("Battle Fortress", 
        new Ability(AbilityEffect.AUTHORITY, 4, "Strong defense"));
    
    // Trading Station
    CardAbilityMapper.addAbility("Trading Station", 
        new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    CardAbilityMapper.addAbility("Trading Station", 
        new Ability(AbilityEffect.AUTHORITY, 2, "Defense"));
    
    // Trading Post
    CardAbilityMapper.addAbility("Trading Post", 
        new Ability(AbilityEffect.TRADE, 2, "Trade value"));
    CardAbilityMapper.addAbility("Trading Post", 
        new Ability(AbilityEffect.AUTHORITY, 3, "Defense"));
}
```

---

## Finding Card Names

Your card names should match the files in your game. To find them:

1. Look in `StarRealms/public/SRCards/Ships/` directory
2. Game creates card names by removing `.png` from filenames
3. Use EXACTLY those names (case-sensitive!)
4. Example: If file is `Fighter.png`, card name is `Fighter`

---

## Ability Types Reference

```java
AbilityEffect.DAMAGE         // Deal damage
AbilityEffect.AUTHORITY      // Gain defense
AbilityEffect.TRADE          // Trade for purchases
AbilityEffect.DRAW           // Draw cards
AbilityEffect.SCRAP          // Remove from game
AbilityEffect.ACQUIRE        // Purchase cards
AbilityEffect.DISCARD        // Discard cards
AbilityEffect.ALLY           // Faction bonus (requires faction)
AbilityEffect.DESTROY_BASE   // Damage opponent base
AbilityEffect.TRANSFER       // Move cards between zones
```

---

## Examples with Different Effects

### Attack Ability
```java
CardAbilityMapper.addAbility("Fighter", 
    new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
```

### Defense Ability
```java
CardAbilityMapper.addAbility("Battle Fortress", 
    new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
```

### Trade Ability
```java
CardAbilityMapper.addAbility("Trading Post", 
    new Ability(AbilityEffect.TRADE, 2, "Trade value"));
```

### Draw Ability
```java
CardAbilityMapper.addAbility("Dreadnought", 
    new Ability(AbilityEffect.DRAW, 1, "Draw card"));
```

### Faction Bonus (with faction)
```java
CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.ALLY, 1, Faction.TRADE_FEDERATION, "Ally bonus"));
```

---

## Testing Your Changes

After editing CardRegistry.java:

1. **Compile:** `cd StarRealms && javac -d bin src/*.java`
2. **Check status:** Add to your main method:
   ```java
   CardRegistry.printRegistryStatus();
   ```
3. **Should see output like:**
   ```
   === Card Registry Status ===
   Cards with classifications: 6
   Cards with abilities: 6
   
   Ships:
     - Fighter (1 abilities)
     - Corvette (2 abilities)
     - Dreadnought (2 abilities)
   
   Bases:
     - Battle Fortress (1 abilities)
     - Trading Station (2 abilities)
     - Trading Post (2 abilities)
   ```

---

## Common Mistakes to Avoid

❌ **Wrong:** `CardClassifier.registerCard("fighter", ...)` (lowercase)
✓ **Right:** `CardClassifier.registerCard("Fighter", ...)` (matches filename)

❌ **Wrong:** `Card.CardType.BOAT`
✓ **Right:** `Card.CardType.SHIP` (use valid enum)

❌ **Wrong:** `AbilityEffect.ATTACKS`
✓ **Right:** `AbilityEffect.DAMAGE` (use valid enum)

❌ **Wrong:** Card names don't match between classifier and abilities
✓ **Right:** Use exact same names: `CardClassifier.registerCard("Fighter", ...)` then `CardAbilityMapper.addAbility("Fighter", ...)`

---

## That's It!

Once you've made these two edits, your card system is fully functional. The game will automatically:

1. Load your classifications when it starts
2. Load your abilities when it starts
3. Apply types and abilities to all cards in the trade row
4. Use them during gameplay

You're done! ✓
