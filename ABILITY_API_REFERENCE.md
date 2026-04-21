# Enhanced Ability System - API Reference

## New Classes

### AbilityType (Enum)
Defines the trigger/category type of an ability.

```java
// Values:
AbilityType.MAIN              // Regular ability
AbilityType.SCRAP             // Triggered when scrapping
AbilityType.ALLY              // Ally bonus
AbilityType.RECURRING         // Applies every turn
AbilityType.OUTPOST_ABILITY   // Outpost/base ability
AbilityType.DESTROY_BASE      // When destroying bases
AbilityType.DRAW_TRIGGER      // When drawing cards
AbilityType.CUSTOM            // Custom type

// Methods:
String displayName = AbilityType.SCRAP.getDisplayName();     // "Scrap Ability"
String description = AbilityType.SCRAP.getDescription();     // Full description
```

### AbilityEffectValue
Represents a single effect and its value within a complex ability.

```java
// Constructor:
AbilityEffectValue effect = new AbilityEffectValue(AbilityEffect.DRAW, 1);

// Methods:
AbilityEffect type = effect.getEffect();      // Get effect type
int value = effect.getValue();                 // Get value
effect.setValue(2);                            // Set new value
String str = effect.toString();                // "Draw +1"
```

---

## Enhanced Ability Class

### New Constructors

```java
// Create scrap ability (no effects yet)
Ability scrap = new Ability(AbilityType.SCRAP, "Description");

// Create with multiple effects
List<AbilityEffectValue> effects = new ArrayList<>();
effects.add(new AbilityEffectValue(AbilityEffect.DRAW, 1));
effects.add(new AbilityEffectValue(AbilityEffect.DESTROY_BASE, 1));
Ability complex = new Ability(AbilityType.SCRAP, effects, "Description");

// Create ally ability with explicit type
Ability ally = new Ability(AbilityType.ALLY, AbilityEffect.DAMAGE, 1, 
                          Faction.BLOB, "Ally damage");
```

### New Methods

```java
// Get/Set ability type
AbilityType type = ability.getAbilityType();
ability.setAbilityType(AbilityType.SCRAP);

// Type checking
boolean isScrap = ability.isScrapAbility();
boolean isAlly = ability.isAllyAbility();
boolean isMain = ability.isMainAbility();

// Effect management
ability.addEffect(AbilityEffect.DRAW, 1);           // Add single effect
ability.addEffect(AbilityEffect.DRAW);              // Add effect without value
List<AbilityEffectValue> effects = ability.getEffects();  // Get all effects
int count = ability.getEffectCount();               // Number of effects

// Effect queries
boolean has = ability.hasEffect(AbilityEffect.DRAW);         // Check for effect
int value = ability.getValueForEffect(AbilityEffect.DRAW);   // Get effect value
boolean complex = ability.isComplex();              // Multiple effects?
```

---

## Enhanced CardAbilityMapper Methods

### Query by Ability Type

```java
// Get cards by ability type
Set<String> cards = CardAbilityMapper.getCardsByAbilityType(AbilityType.SCRAP);

// Convenience methods
Set<String> scrapCards = CardAbilityMapper.getScrapCards();
Set<String> allyCards = CardAbilityMapper.getAllyCards();
```

### Check Individual Cards

```java
// Check if card has specific ability type
boolean hasScrap = CardAbilityMapper.hasScrapAbility("Port of Call");
boolean hasAlly = CardAbilityMapper.hasAllyAbility("Blob Destroyer");
```

### Get Abilities by Type from Card

```java
// Get scrap abilities from a card
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities("Port of Call");

// Get ally abilities from a card
List<Ability> allyAbilities = CardAbilityMapper.getAllyAbilities("Blob Destroyer");

// Get main abilities from a card
List<Ability> mainAbilities = CardAbilityMapper.getMainAbilities("Any Card");
```

### Query by Effect (Improved)

```java
// Find all cards with specific effect (searches all effect types)
Set<String> drawCards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW);

// OLD METHOD - still works but only checks primary effect
Set<String> oldMethod = CardAbilityMapper.getCardsByAbilityEffect(AbilityEffect.DRAW);

// Find complex ability cards
Set<String> complexCards = CardAbilityMapper.getComplexAbilityCards();
```

---

## Usage Pattern: Defining a Complex Card

```java
// Step 1: Add main ability
Ability main = new Ability(AbilityEffect.TRADE, 2, "Trade value");
CardAbilityMapper.addAbility("Card Name", main);

// Step 2: Add scrap ability (with multiple effects)
Ability scrap = new Ability(AbilityType.SCRAP, "Scrap: Multiple effects");
scrap.addEffect(AbilityEffect.DRAW, 1);
scrap.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Card Name", scrap);

// Step 3: Query to verify
boolean hasScrap = CardAbilityMapper.hasScrapAbility("Card Name");  // true
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities("Card Name");
Ability firstScrap = scrapAbilities.get(0);
boolean isComplex = firstScrap.isComplex();  // true
int effectCount = firstScrap.getEffectCount();  // 2
```

---

## Backward Compatibility

**All old code still works:**

```java
// Old style constructors - still valid
new Ability(AbilityEffect.DAMAGE, 1, "Description")
new Ability(AbilityEffect.DAMAGE, 1, Faction.BLOB, "Description")
new Ability(AbilityEffect.DAMAGE, "Description")

// Old methods - still valid
ability.getEffect();
ability.getValue();
ability.hasAllyBonus();
CardAbilityMapper.getCardsByAbilityEffect(AbilityEffect.DRAW);
```

---

## Migration Guide: Old to New

### Change 1: Express Scrap Abilities Explicitly

**Before:**
```java
// ❌ Unclear this is a scrap ability
CardAbilityMapper.addAbility("Port of Call", 
    new Ability(AbilityEffect.DRAW, 1, "Draw a card"));
```

**After:**
```java
// ✅ Clear scrap ability marker
Ability scrapAbility = new Ability(AbilityType.SCRAP, "Draw a card");
scrapAbility.addEffect(AbilityEffect.DRAW, 1);
CardAbilityMapper.addAbility("Port of Call", scrapAbility);
```

### Change 2: Multiple Effects

**Before:**
```java
// ❌ Can only represent one effect per ability
CardAbilityMapper.addAbility("Card", 
    new Ability(AbilityEffect.DRAW, 1, "First effect only"));
```

**After:**
```java
// ✅ Multiple effects in one ability
Ability ability = new Ability(AbilityType.SCRAP, "Multiple effects");
ability.addEffect(AbilityEffect.DRAW, 1);
ability.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Card", ability);
```

### Change 3: Querying

**Before:**
```java
// Only searched primary effect
Set<String> cards = CardAbilityMapper.getCardsByAbilityEffect(AbilityEffect.DRAW);
```

**After:**
```java
// Searches all effects, including in complex abilities
Set<String> cards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW);

// Or find scrap cards specifically
Set<String> scrapCards = CardAbilityMapper.getScrapCards();
```
