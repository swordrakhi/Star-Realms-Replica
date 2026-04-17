# Card Classification and Ability System - Setup Complete ✓

## What Was Created

I've built a complete system to classify cards as SHIP/BASE and map abilities to each card. Here's what's new:

### New Files

1. **CardClassifier.java** - Determines if a card is a SHIP, BASE, or other type
2. **CardAbilityMapper.java** - Maps card names to their abilities
3. **CardRegistry.java** - Centralized configuration file (where YOU add your data)
4. **CARD_SYSTEM_README.md** - Complete documentation with examples

### Updated Files

- **GameState.java** - Now uses CardClassifier and CardAbilityMapper during card initialization

## How the System Works

```
Game Startup
    ↓
GameState.initializeGame() called
    ↓
CardRegistry.initializeAll() called
    ↓
├─ registerCardClassifications() - Loads SHIP/BASE classifications
└─ registerCardAbilities() - Loads abilities for each card
    ↓
initializeTradeDeck() creates cards
    ↓
├─ For each card:
│  ├─ Get type from CardClassifier (SHIP/BASE/etc)
│  ├─ Create Card with correct type
│  └─ Apply abilities from CardAbilityMapper
└─ Card is ready to use!
```

## Quick Start - Manual Card Mapping

### Step 1: Open CardRegistry.java
Find the `registerCardClassifications()` and `registerCardAbilities()` methods.

### Step 2: Add Your Cards

**Example - Classify Ships and Bases:**
```java
private static void registerCardClassifications() {
    // Ships - modify based on your actual card names
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
    
    // Bases
    CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Station", Card.CardType.BASE);
}
```

**Example - Add Abilities:**
```java
private static void registerCardAbilities() {
    // Fighter: basic attack
    CardAbilityMapper.addAbility("Fighter", 
        new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
    
    // Corvette: attack + trade
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Battle Fortress: defense
    CardAbilityMapper.addAbility("Battle Fortress", 
        new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
}
```

### Step 3: Verify Your Setup

Add this line temporarily in GameState or main to test:
```java
CardRegistry.printRegistryStatus();
```

This will print something like:
```
=== Card Registry Status ===
Cards with classifications: 5
Cards with abilities: 5

Ships:
  - Fighter (1 abilities)
  - Corvette (2 abilities)
  - Dreadnought (0 abilities)

Bases:
  - Battle Fortress (1 abilities)
  - Trading Station (0 abilities)
```

## Card Names to Use

To find the correct card names:
1. Look at your card image files in `StarRealms/public/SRCards/Ships/`
2. Check GameState's `extractCardName()` method - it removes the ".png" extension
3. Use those EXACT names (case-sensitive!) in CardRegistry

## Available Ability Effects

When creating abilities, use these AbilityEffect values:

- `DAMAGE` - Deal damage to opponent
- `AUTHORITY` - Gain defense points  
- `TRADE` - Gain trade value for purchases
- `DRAW` - Draw additional cards
- `SCRAP` - Remove cards from the game
- `ACQUIRE` - Purchase cards from trade row
- `DISCARD` - Discard cards
- `ALLY` - Bonus when cards of same faction are played
- `DESTROY_BASE` - Reduce opponent's bases
- `TRANSFER` - Transfer cards between zones

## Next Steps

1. **Identify all cards** in your game
2. **Classify each as SHIP or BASE** (or other type)
3. **List abilities for each card**
4. **Add to CardRegistry.java** using the pattern above
5. **Test** using CardRegistry.printRegistryStatus()
6. **Play** - cards will now have proper types and abilities!

## Features Already Built

✓ Card Classifier System
✓ Card Ability Mapper System  
✓ CardRegistry Configuration System
✓ Integration with GameState
✓ Utility methods for querying cards by type or ability
✓ Documentation and examples
✓ Default behavior (defaults to SHIP type if not registered)

## Everything Still To Do (For You)

- [ ] Identify card names from your image files
- [ ] Determine which cards are SHIP vs BASE
- [ ] Document what abilities each card has
- [ ] Add classifications to CardRegistry.registerCardClassifications()
- [ ] Add abilities to CardRegistry.registerCardAbilities()
- [ ] Test with CardRegistry.printRegistryStatus()
- [ ] Remove test print statements
- [ ] Play!

## Key Points

- **Card names are case-sensitive** - use exact names from your images
- **System defaults to SHIP** if a card isn't registered
- **No compilation errors** - system is ready to use
- **All card data in one place** - CardRegistry.java
- **Easy to update** - just edit CardRegistry and reload

## Help & Debugging

If cards aren't working:
1. Print registry status: `CardRegistry.printRegistryStatus()`
2. Check spelling of card names - must match exactly
3. Verify CardType enum values are correct
4. Make sure AbilityEffect values exist

See CARD_SYSTEM_README.md for complete documentation with more examples.

Good luck with your game! 🎮
