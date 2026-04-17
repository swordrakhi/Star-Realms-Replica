# 🎮 Card Classification & Ability System - START HERE

## What Was Just Built

A complete system to classify cards as SHIP/BASE and map abilities to each card. Everything is ready—you just need to add your card data!

### The Good News ✓
- ✓ All code written and compiled
- ✓ System integrated into GameState
- ✓ Zero errors
- ✓ Just needs your card data

### The Task ✓
- Add card classifications (SHIP vs BASE)
- Add abilities for each card
- That's it!

---

## Where to Start - Pick One:

### Option A: "Just Show Me What to Edit" 
📄 Read: **CARDREGISTRY_TEMPLATE.md**
- Shows exactly what to change
- Copy-paste template included
- ~5 minute read

### Option B: "I Want the Full Picture"
📄 Read: **SETUP_COMPLETE.md**  
- Overview of entire system
- How it works
- Quick start guide

### Option C: "Give Me All the Details"
📄 Read: **CARD_SYSTEM_README.md**
- Complete technical documentation
- Workflow explanation
- All examples and patterns

### Option D: "I Just Need the API"
📄 Read: **API_QUICK_REFERENCE.md**
- Quick lookup for all methods
- Common patterns
- Copy-paste examples

---

## The Super Quick Version

### Edit One File: `src/CardRegistry.java`

**Add your ship classifications:**
```java
private static void registerCardClassifications() {
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    // Add more...
}
```

**Add your card abilities:**
```java
private static void registerCardAbilities() {
    CardAbilityMapper.addAbility("Fighter", 
        new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
    CardAbilityMapper.addAbility("Battle Fortress", 
        new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
    // Add more...
}
```

Done! ✓

---

## What Was Created

### Java Classes (3 new files)
- `src/CardClassifier.java` - Classifies cards as SHIP/BASE/etc
- `src/CardAbilityMapper.java` - Maps abilities to cards
- `src/CardRegistry.java` - Your configuration file (edit this!)

### Documentation (5 files - you're reading one now!)
- `CARDREGISTRY_TEMPLATE.md` ← **START HERE** (fill-in-the-blank template)
- `SETUP_COMPLETE.md` - Where to go next
- `CARD_SYSTEM_README.md` - Full technical docs
- `API_QUICK_REFERENCE.md` - Method reference
- `IMPLEMENTATION_SUMMARY.md` - What was changed

### Modified Files
- `src/GameState.java` - Now uses the new system automatically

---

## How It Works (30-second version)

1. **You edit** `CardRegistry.java` with your cards
2. **Game starts** and calls `CardRegistry.initializeAll()`
3. **Cards in trade row** get their type (SHIP/BASE) from CardClassifier
4. **Abilities** are automatically applied from CardAbilityMapper
5. **Game plays** with fully configured cards! ✓

---

## The System at a Glance

```
┌─────────────────────────────────┐
│   CardClassifier                │
│   (SHIP vs BASE types)          │
└──────────────┬──────────────────┘
               │
               ↓
┌─────────────────────────────────┐
│   Card Creation                 │
│   (with correct type)           │
└──────────────┬──────────────────┘
               │
               ↓
┌─────────────────────────────────┐
│   CardAbilityMapper             │
│   (apply abilities)             │
└──────────────┬──────────────────┘
               │
               ↓
┌─────────────────────────────────┐
│   Ready-to-Play Card with:      │
│   • Correct type (SHIP/BASE)    │
│   • All abilities               │
│   • Special effects             │
└─────────────────────────────────┘
```

---

## Next Steps (Pick One)

### Fast Track (10 minutes)
1. Read: `CARDREGISTRY_TEMPLATE.md`
2. Edit: `src/CardRegistry.java` 
3. Test: Run `CardRegistry.printRegistryStatus()`
4. Play! 🎮

### Thorough Approach (30 minutes)
1. Read: `SETUP_COMPLETE.md`
2. Read: `CARD_SYSTEM_README.md`
3. Review: `API_QUICK_REFERENCE.md`
4. Edit: `src/CardRegistry.java`
5. Test and play 🎮

### Deep Dive (1 hour)
1. Read all docs cover-to-cover
2. Study the three new Java classes
3. Add classifications and abilities
4. Test with `CardRegistry.printRegistryStatus()`
5. Understand how it integrates with GameState
6. Play and enjoy! 🎮

---

## What You Need to Know

### Card Names Must:
- Match your card image filenames (case-sensitive!)
- Be used consistently in both systems
- Example: `"Fighter"` not `"fighter"` not `"fighter.png"`

### Card Types Available:
- `Card.CardType.SHIP` - Combat units
- `Card.CardType.BASE` - Permanent structures
- `Card.CardType.OUTPOST` - Special bases
- `Card.CardType.EXPLORER` - Explorer cards
- `Card.CardType.FIGHTER` - Fighter ships

### Ability Effects Available:
- `DAMAGE` - Damage opponent
- `AUTHORITY` - Defense
- `TRADE` - Trade for purchases
- `DRAW` - Draw cards
- `SCRAP` - Remove from game
- `ALLY` - Faction bonus
- ... and 4 more (see docs)

---

## Example: Real Setup

Here's what your CardRegistry might look like:

```java
private static void registerCardClassifications() {
    // Ships
    CardClassifier.registerCard("Scout", Card.CardType.SHIP);
    CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
    CardClassifier.registerCard("Corvette", Card.CardType.SHIP);
    CardClassifier.registerCard("Dreadnought", Card.CardType.SHIP);
    
    // Bases
    CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
    CardClassifier.registerCard("Trading Station", Card.CardType.BASE);
}

private static void registerCardAbilities() {
    // Scout: basic trade
    CardAbilityMapper.addAbility("Scout", 
        new Ability(AbilityEffect.TRADE, 1, "Trade"));
    
    // Fighter: basic attack
    CardAbilityMapper.addAbility("Fighter", 
        new Ability(AbilityEffect.DAMAGE, 1, "Attack"));
    
    // Corvette: attack + trade
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.DAMAGE, 2, "Attack"));
    CardAbilityMapper.addAbility("Corvette", 
        new Ability(AbilityEffect.TRADE, 1, "Trade"));
    
    // Dreadnought: attack + draw
    CardAbilityMapper.addAbility("Dreadnought", 
        new Ability(AbilityEffect.DAMAGE, 3, "Attack"));
    CardAbilityMapper.addAbility("Dreadnought", 
        new Ability(AbilityEffect.DRAW, 1, "Draw"));
    
    // Battle Fortress: defense
    CardAbilityMapper.addAbility("Battle Fortress", 
        new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
    
    // Trading Station: trade + defense
    CardAbilityMapper.addAbility("Trading Station", 
        new Ability(AbilityEffect.TRADE, 2, "Trade"));
    CardAbilityMapper.addAbility("Trading Station", 
        new Ability(AbilityEffect.AUTHORITY, 2, "Defense"));
}
```

---

## Verification

After editing, verify it worked:

```java
// Add to your main or test method:
CardRegistry.printRegistryStatus();

// Output will show:
// === Card Registry Status ===
// Cards with classifications: 7
// Cards with abilities: 7
// 
// Ships:
//   - Scout (1 abilities)
//   - Fighter (1 abilities)
//   - Corvette (2 abilities)
//   - Dreadnought (2 abilities)
// 
// Bases:
//   - Battle Fortress (1 abilities)
//   - Trading Station (2 abilities)
```

---

## Key Points

📌 **Edit:** `src/CardRegistry.java` only
📌 **Follow:** The template in `CARDREGISTRY_TEMPLATE.md`
📌 **Test:** Run `CardRegistry.printRegistryStatus()`
📌 **Play:** Cards automatically use the system!

---

## You Got This! 🚀

The hard part is done. You just need to:
1. Identify your cards
2. Classify them (SHIP/BASE)
3. List their abilities
4. Add to CardRegistry

Everything else happens automatically!

---

## Need Help?

- **Don't know what to edit?** → Read `CARDREGISTRY_TEMPLATE.md`
- **Want the full story?** → Read `SETUP_COMPLETE.md`  
- **Need method reference?** → Read `API_QUICK_REFERENCE.md`
- **Want all details?** → Read `CARD_SYSTEM_README.md`

---

## Ready? 

👉 **Next:** Open `CARDREGISTRY_TEMPLATE.md` and start editing!

Good luck! 🎮✨
