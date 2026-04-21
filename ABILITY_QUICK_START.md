# Quick Start - Using the Enhanced Ability System

## What You Need to Know (30 seconds)

**Problem:** Old system: Each ability = ONE effect only  
**Solution:** New system: Each ability = MULTIPLE effects + type (SCRAP/ALLY/MAIN)

**Example:**
```java
// Scrap ability that does TWO things
Ability scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
scrap.addEffect(AbilityEffect.DRAW, 1);              // Effect 1: Draw card
scrap.addEffect(AbilityEffect.DESTROY_BASE, 1);     // Effect 2: Destroy base
CardAbilityMapper.addAbility("Port of Call", scrap);
```

---

## Import the New Classes

In your code files that use abilities, add:
```java
import AbilityType;
import AbilityEffectValue;
```

---

## Three Simple Patterns

### Pattern 1: Simple Card (No change needed)
```java
// Already works!
CardAbilityMapper.addAbility("Fighter", 
    new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
```

### Pattern 2: Card with Scrap Ability
```java
// Main ability
CardAbilityMapper.addAbility("Card Name", 
    new Ability(AbilityEffect.TRADE, 2, "Trade"));

// Scrap ability
Ability scrap = new Ability(AbilityType.SCRAP, "Scrap effect");
scrap.addEffect(AbilityEffect.DRAW, 1);
scrap.addEffect(AbilityEffect.AUTHORITY, 1);  // Can add as many as needed
CardAbilityMapper.addAbility("Card Name", scrap);
```

### Pattern 3: Ally Bonus
```java
// Old way - still works
CardAbilityMapper.addAbility("Blob Destroyer", 
    new Ability(AbilityEffect.DAMAGE, 1, Faction.BLOB, "Ally bonus"));

// New way - multiple effects in ally bonus
Ability ally = new Ability(AbilityType.ALLY, "Ally bonus");
ally.addEffect(AbilityEffect.SCRAP, 1);
ally.addEffect(AbilityEffect.DESTROY_BASE, 1);
CardAbilityMapper.addAbility("Blob Destroyer", ally);
```

---

## Query Examples

```java
// Find all cards with scrap abilities
Set<String> scrapCards = CardAbilityMapper.getScrapCards();

// Find all cards with ally bonuses
Set<String> allyCards = CardAbilityMapper.getAllyCards();

// Get scrap abilities from Port of Call
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities("Port of Call");

// Find all cards that have DRAW effect (searches all effects)
Set<String> drawCards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW);

// Check if card has scrap ability
if (CardAbilityMapper.hasScrapAbility("Port of Call")) {
    // Show scrap option
}
```

---

## Processing Complex Abilities in Your Game Code

When a player activates a scrap ability:
```java
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities(cardName);

for (Ability scrapAbility : scrapAbilities) {
    // Get all effects from this scrap ability
    for (AbilityEffectValue effect : scrapAbility.getEffects()) {
        AbilityEffect effectType = effect.getEffect();
        int value = effect.getValue();
        
        switch(effectType) {
            case DRAW:
                player.draw(value);
                break;
            case DESTROY_BASE:
                opponent.destroyBase(value);
                break;
            // ... handle other effects
        }
    }
}
```

---

## Cheat Sheet

| Task | Code |
|------|------|
| Create scrap ability | `new Ability(AbilityType.SCRAP, "desc")` |
| Add effect to ability | `ability.addEffect(AbilityEffect.DRAW, 1)` |
| Get all effects | `ability.getEffects()` |
| Check effect count | `ability.getEffectCount()` |
| Is it scrap? | `ability.isScrapAbility()` |
| Is it ally? | `ability.isAllyAbility()` |
| Get effect value | `ability.getValueForEffect(AbilityEffect.DRAW)` |
| Find scrap cards | `CardAbilityMapper.getScrapCards()` |
| Find ally cards | `CardAbilityMapper.getAllyCards()` |
| Get scrap abilities | `CardAbilityMapper.getScrapAbilities("Card Name")` |
| Has scrap? | `CardAbilityMapper.hasScrapAbility("Card Name")` |
| Find cards with effect | `CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW)` |

---

## Document Map

- **ABILITY_ENHANCEMENT_SUMMARY.md** - Read this first for overview
- **CARDREGISTRY_COMPLEX_ABILITIES.md** - Examples for CardRegistry
- **ENHANCED_ABILITY_SYSTEM.md** - Complete guide with all features
- **ABILITY_API_REFERENCE.md** - Detailed API documentation

---

## Common Issues

### Issue: "AbilityType not found"
**Solution:** Make sure `AbilityType.java` is in the same `src/` directory and compiled

### Issue: "Cannot add multiple effects"
**Solution:** Use the new constructor: `new Ability(AbilityType.SCRAP, "...")`

### Issue: "Old code breaking"
**Solution:** All old code is backward compatible - no changes needed!

---

## One More Example: Real Card Setup

```java
private static void registerCardAbilities() {
    // ===== PORT OF CALL =====
    
    // Main: +1 Trade
    CardAbilityMapper.addAbility("Port of Call", 
        new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Scrap: Draw + Destroy base
    Ability scrap = new Ability(AbilityType.SCRAP, "Scrap: Draw card, destroy base");
    scrap.addEffect(AbilityEffect.DRAW, 1);
    scrap.addEffect(AbilityEffect.DESTROY_BASE, 1);
    CardAbilityMapper.addAbility("Port of Call", scrap);
    
    // ===== BLOB DESTROYER =====
    
    // Main: 6 Attack
    CardAbilityMapper.addAbility("Blob Destroyer", 
        new Ability(AbilityEffect.DAMAGE, 6, "Attack"));
    
    // Ally: Scrap + Destroy base
    Ability ally = new Ability(AbilityType.ALLY, "Ally bonus: Scrap, destroy base");
    ally.addEffect(AbilityEffect.SCRAP, 1);
    ally.addEffect(AbilityEffect.DESTROY_BASE, 1);
    CardAbilityMapper.addAbility("Blob Destroyer", ally);
}
```

---

## You're Ready!

✅ Understand the concept  
✅ Know the patterns  
✅ Have examples  
✅ Can query abilities  

Start by reading `CARDREGISTRY_COMPLEX_ABILITIES.md` for your card setup!
