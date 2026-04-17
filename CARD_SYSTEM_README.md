# Card Classification and Ability Mapping System

## Overview

This system manages:
1. **Card Classification** - Determining whether a card is a SHIP, BASE, OUTPOST, etc.
2. **Card Ability Mapping** - Associating abilities with specific card names

## Components

### 1. CardClassifier
Classifies each card in the trade row by type.

**Key Methods:**
- `CardClassifier.registerCard(cardName, cardType)` - Register a card's type
- `CardClassifier.getCardType(cardName)` - Get the type of a card
- `CardClassifier.isShip(cardName)` - Check if a card is a SHIP
- `CardClassifier.isBase(cardName)` - Check if a card is a BASE
- `CardClassifier.getCardsByType(type)` - Get all cards of a specific type

### 2. CardAbilityMapper
Maps card names to their abilities.

**Key Methods:**
- `CardAbilityMapper.addAbility(cardName, ability)` - Add an ability to a card
- `CardAbilityMapper.addAbilities(cardName, abilityList)` - Add multiple abilities
- `CardAbilityMapper.getAbilities(cardName)` - Get all abilities for a card
- `CardAbilityMapper.applyAbilitiesToCard(card)` - Apply mapped abilities to a card
- `CardAbilityMapper.getCardsByAbilityEffect(effect)` - Find cards with specific effect

### 3. CardRegistry
Centralized configuration file where you manually add all card data.

**Methods:**
- `CardRegistry.initializeAll()` - Initialize all card data (called automatically by GameState)
- `CardRegistry.getRegistryStatus()` - Get a summary of registered cards
- `CardRegistry.printRegistryStatus()` - Print status to console

## How to Use

### Step 1: Populate CardRegistry

Edit `CardRegistry.java` and add your card classifications and abilities:

```java
private static void registerCardClassifications() {
    // Ships
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
    
    // Bases
    CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
}

private static void registerCardAbilities() {
    // Fighter abilities
    CardAbilityMapper.addAbility("Fighter", new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
    
    // Corvette abilities
    CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
    CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Dreadnought abilities
    CardAbilityMapper.addAbility("Dreadnought", new Ability(AbilityEffect.DAMAGE, 3, "Attack"));
    CardAbilityMapper.addAbility("Dreadnought", new Ability(AbilityEffect.DRAW, 1, "Draw a card"));
    
    // Battle Fortress abilities
    CardAbilityMapper.addAbility("Battle Fortress", new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
    CardAbilityMapper.addAbility("Battle Fortress", new Ability(AbilityEffect.DRAW, 1, "Draw a card"));
    
    // Trading Post abilities
    CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.TRADE, 2, "Trade value"));
    CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.AUTHORITY, 2, "Defense"));
}
```

### Step 2: Available Ability Effects

Use these when creating abilities:

- `AbilityEffect.DAMAGE` - Deal damage to opponent
- `AbilityEffect.AUTHORITY` - Gain defense points
- `AbilityEffect.TRADE` - Gain trade value for purchases
- `AbilityEffect.DRAW` - Draw additional cards
- `AbilityEffect.SCRAP` - Remove cards from the game
- `AbilityEffect.ACQUIRE` - Purchase cards from trade row
- `AbilityEffect.DISCARD` - Discard cards
- `AbilityEffect.ALLY` - Bonus when cards of same faction are played
- `AbilityEffect.DESTROY_BASE` - Reduce opponent's bases
- `AbilityEffect.TRANSFER` - Transfer cards between zones

### Step 3: Faction-Based Abilities (Optional)

When creating abilities with faction bonuses:

```java
// Add an ability with a faction bonus
CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.ALLY, 2, Faction.TRADE_FEDERATION, "Ally bonus"));
```

### Step 4: Verify Configuration

After populating the registry, check the status:

```java
CardRegistry.printRegistryStatus();
```

This will print:
```
=== Card Registry Status ===
Cards with classifications: 5
Cards with abilities: 5

Ships:
  - Fighter (1 abilities)
  - Corvette (2 abilities)
  - Dreadnought (2 abilities)

Bases:
  - Battle Fortress (2 abilities)
  - Trading Post (2 abilities)
```

## Workflow

1. **Find card names** - Look at the card image files or game documentation
2. **Classify each card** - Determine if it's a SHIP or BASE
3. **List abilities** - Document what each card does
4. **Add to CardRegistry** - Populate the registration methods
5. **Test** - Run CardRegistry.printRegistryStatus() to verify
6. **Game startup** - GameState automatically calls CardRegistry.initializeAll()
7. **Play** - Cards in the trade row will have proper types and abilities

## Default Behavior

If a card is not registered:
- **Type** - Defaults to SHIP
- **Abilities** - None (no abilities are applied)

## Tips

- Card names must match exactly (case-sensitive) between CardClassifier and CardAbilityMapper
- You can add abilities in any order - each `addAbility()` call adds to the card
- Use meaningful descriptions for abilities - these help with debugging and documentation
- Test early by running `CardRegistry.printRegistryStatus()` to catch naming issues

## Debugging

If cards aren't getting classified or abilities aren't appearing:

1. Check spelling of card names - must match exactly
2. Verify `CardRegistry.initializeAll()` is being called
3. Print registry status to see what's registered
4. Check that you're using the correct CardType enum values
5. Ensure AbilityEffect enum values are correct

## Example: Complete Setup

```java
private static void registerCardClassifications() {
    // Trade Federation Ships
    CardClassifier.registerCard("Scout", Card.CardType.SHIP);
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    
    // Trade Federation Bases
    CardClassifier.registerCard("Trading Station", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Post", Card.CardType.BASE);
}

private static void registerCardAbilities() {
    // Scout
    CardAbilityMapper.addAbility("Scout", new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Fighter
    CardAbilityMapper.addAbility("Fighter", new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
    
    // Corvette
    CardAbilityMapper.addAbility("Corvette", new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.ALLY, 1, Faction.TRADE_FEDERATION, "Ally bonus"));
    
    // Trading Station
    CardAbilityMapper.addAbility("Trading Station", new Ability(AbilityEffect.AUTHORITY, 3, "Defense"));
    CardAbilityMapper.addAbility("Trading Station", new Ability(AbilityEffect.TRADE, 1, "Trade"));
    
    // Trading Post
    CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
    CardAbilityMapper.addAbility("Trading Post", new Ability(AbilityEffect.TRADE, 2, "Trade"));
}
```
