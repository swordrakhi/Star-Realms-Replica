# Enhanced Ability System - User Guide

## Overview

The enhanced ability system allows you to create **complex abilities** that:
- Have **multiple effects** (e.g., draw a card AND destroy opponent base)
- Are categorized by **ability type** (Main, Scrap, Ally Bonus, etc.)
- Are **easy to query** (find all scrap abilities, find all ally bonuses, etc.)

---

## Ability Types

```java
AbilityType.MAIN         // Regular ability (default)
AbilityType.SCRAP        // Ability triggered when scrapping
AbilityType.ALLY         // Bonus when ally condition is met
AbilityType.RECURRING    // Ability that applies every turn
AbilityType.OUTPOST_ABILITY  // Special ability when card is a base
AbilityType.DESTROY_BASE // Triggered when destroying bases
AbilityType.DRAW_TRIGGER // Triggered when drawing cards
AbilityType.CUSTOM       // Custom ability type
```

---

## Creating Complex Abilities

### Example 1: Port of Call (Scrap Ability with Multiple Effects)

**Description:** "Scrap: Draw a card and destroy opponent base"

**Old Way (Limited - one effect only):**
```java
// ❌ Can't represent both DRAW and DESTROY_BASE
CardAbilityMapper.addAbility("Port of Call", 
    new Ability(AbilityEffect.DRAW, 1, "Scrap: Draw a card"));
```

**New Way (Complex - multiple effects):**
```java
// ✅ Can represent both effects in one ability
Ability scrapAbility = new Ability(AbilityType.SCRAP, "Scrap: Draw card + Destroy base");
scrapAbility.addEffect(AbilityEffect.DRAW, 1);
scrapAbility.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Port of Call", scrapAbility);
```

### Example 2: Trading Hub (Multiple Abilities - Some Main, Some Scrap)

**Description:**
- Main ability: +2 Trade
- Scrap ability: +1 Authority and draw a card

```java
// Main ability
Ability mainAbility = new Ability(AbilityEffect.TRADE, 2, "Trade value");
CardAbilityMapper.addAbility("Trading Hub", mainAbility);

// Scrap ability with multiple effects
Ability scrapAbility = new Ability(AbilityType.SCRAP, "Scrap: Gain authority + Draw");
scrapAbility.addEffect(AbilityEffect.AUTHORITY, 1);
scrapAbility.addEffect(AbilityEffect.DRAW, 1);
CardAbilityMapper.addAbility("Trading Hub", scrapAbility);
```

### Example 3: Blob Destroyer (Ally Bonuses)

**Description:**
- Main: 6 Attack
- Ally bonus: Scrap a card + Destroy opponent base

```java
// Main ability
Ability mainAttack = new Ability(AbilityEffect.DAMAGE, 6, "Direct attack");
CardAbilityMapper.addAbility("Blob Destroyer", mainAttack);

// Ally bonus with multiple effects
Ability allyBonus = new Ability(AbilityType.ALLY, "Ally: Scrap + Destroy base");
allyBonus.addEffect(AbilityEffect.SCRAP, 1);
allyBonus.addEffect(AbilityEffect.DESTROY_BASE, 1);
allyBonus.setAbilityType(AbilityType.ALLY);
CardAbilityMapper.addAbility("Blob Destroyer", allyBonus);
```

---

## Backward Compatibility

**Old code still works!**

```java
// These still work exactly as before:
CardAbilityMapper.addAbility("Fighter", 
    new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));

CardAbilityMapper.addAbility("Corvette", 
    new Ability(AbilityEffect.TRADE, 1, Faction.TRADE_FEDERATION, "Ally bonus"));
```

---

## Querying Abilities

### Find All Cards with Specific Ability Type

```java
// Get all cards with scrap abilities
Set<String> scrapCards = CardAbilityMapper.getCardsByAbilityType(AbilityType.SCRAP);
Set<String> scrapCards = CardAbilityMapper.getScrapCards();  // Shorthand

// Get all cards with ally bonuses
Set<String> allyCards = CardAbilityMapper.getCardsByAbilityType(AbilityType.ALLY);
Set<String> allyCards = CardAbilityMapper.getAllyCards();  // Shorthand

// Get all cards with complex abilities (multiple effects)
Set<String> complexCards = CardAbilityMapper.getComplexAbilityCards();
```

### Check if Specific Card Has Certain Ability Type

```java
// Check if Port of Call has a scrap ability
boolean hasScrap = CardAbilityMapper.hasScrapAbility("Port of Call");

// Check if Corvette has ally bonuses
boolean hasAlly = CardAbilityMapper.hasAllyAbility("Corvette");
```

### Get Specific Ability Types from a Card

```java
// Get all scrap abilities for a card
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities("Port of Call");

// Get all ally bonuses for a card
List<Ability> allyBonuses = CardAbilityMapper.getAllyAbilities("Blob Destroyer");

// Get all main abilities for a card
List<Ability> mainAbilities = CardAbilityMapper.getMainAbilities("Trading Hub");
```

### Find Cards with Specific Effects

```java
// Find all cards that have DRAW effect (searches all effects, not just primary)
Set<String> drawCards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW);

// Find all cards that have DESTROY_BASE effect
Set<String> destroyBaseCards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DESTROY_BASE);
```

---

## Working with Individual Ability Objects

### Checking Ability Properties

```java
Ability ability = // ... get an ability somehow
Ability ability = CardAbilityMapper.getAbilities("Port of Call").get(0);

// Check type
if (ability.isScrapAbility()) {
    System.out.println("This is a scrap ability!");
}

// Check if complex (has multiple effects)
if (ability.isComplex()) {
    System.out.println("This ability has multiple effects");
}

// Get number of effects
int effectCount = ability.getEffectCount();  // Returns 2 for Port of Call

// Check if ability has specific effect
if (ability.hasEffect(AbilityEffect.DRAW)) {
    System.out.println("This ability includes drawing cards");
}

// Get value for specific effect
int drawValue = ability.getValueForEffect(AbilityEffect.DRAW);  // Returns 1
int destroyValue = ability.getValueForEffect(AbilityEffect.DESTROY_BASE);  // Returns 1
```

### Iterating Through All Effects

```java
Ability ability = CardAbilityMapper.getAbilities("Port of Call").get(0);

for (AbilityEffectValue effect : ability.getEffects()) {
    System.out.println("Effect: " + effect.getEffect().getDisplayName());
    System.out.println("Value: " + effect.getValue());
}

// Output:
// Effect: Draw
// Value: 1
// Effect: Destroy Base
// Value: 1
```

---

## Complete Example: Setting Up Multiple Cards

```java
// 1. BASIC SHIP - Fighter
Ability fighterAttack = new Ability(AbilityEffect.DAMAGE, 1, "Basic attack");
CardAbilityMapper.addAbility("Fighter", fighterAttack);

// 2. TRADING SHIP - Scout
Ability scoutTrade = new Ability(AbilityEffect.TRADE, 1, "Trade value");
CardAbilityMapper.addAbility("Scout", scoutTrade);

// 3. COMPLEX CARD - Port of Call
// Main: +1 Trade
Ability portMain = new Ability(AbilityEffect.TRADE, 1, "Trade value");
CardAbilityMapper.addAbility("Port of Call", portMain);

// Scrap: Draw card + Destroy opponent base
Ability portScrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
portScrap.addEffect(AbilityEffect.DRAW, 1);
portScrap.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Port of Call", portScrap);

// 4. ALLY CARD - Blob Destroyer
// Main: 6 Attack
Ability blobMain = new Ability(AbilityEffect.DAMAGE, 6, "Attack");
CardAbilityMapper.addAbility("Blob Destroyer", blobMain);

// Ally: Scrap + Destroy base
Ability blobAlly = new Ability(AbilityType.ALLY, "Ally: Scrap + Destroy base");
blobAlly.addEffect(AbilityEffect.SCRAP, 1);
blobAlly.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Blob Destroyer", blobAlly);

// 5. QUERY EXAMPLES
System.out.println("All scrap cards: " + CardAbilityMapper.getScrapCards());
System.out.println("All ally cards: " + CardAbilityMapper.getAllyCards());
System.out.println("Cards with draw effect: " + CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW));
System.out.println("Complex ability cards: " + CardAbilityMapper.getComplexAbilityCards());
```

---

## Summary

| Task | Code |
|------|------|
| Create scrap ability with multiple effects | `new Ability(AbilityType.SCRAP, "..."); ability.addEffect(...);` |
| Create ally ability with multiple effects | `new Ability(AbilityType.ALLY, "..."); ability.addEffect(...);` |
| Check if card has scrap abilities | `CardAbilityMapper.hasScrapAbility("Card Name")` |
| Get all scrap abilities for card | `CardAbilityMapper.getScrapAbilities("Card Name")` |
| Find all cards with scrap | `CardAbilityMapper.getScrapCards()` |
| Find all cards with ally | `CardAbilityMapper.getAllyCards()` |
| Check if ability is complex | `ability.isComplex()` |
| Get all effects from ability | `ability.getEffects()` |
| Check if ability has specific effect | `ability.hasEffect(AbilityEffect.DRAW)` |
| Get value for specific effect | `ability.getValueForEffect(AbilityEffect.DRAW)` |
