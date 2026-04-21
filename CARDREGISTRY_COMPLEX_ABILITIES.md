# CardRegistry.java - Complex Abilities Setup Guide

This shows how to use the enhanced ability system in `CardRegistry.java` to create cards with scrap abilities, ally bonuses, and multiple effects.

---

## Port of Call Example

**Card Description:**
- Main ability: +1 Trade
- Scrap ability: Draw a card AND destroy opponent base

**Code:**
```java
private static void registerCardAbilities() {
    // Port of Call - Main ability
    CardAbilityMapper.addAbility("Port of Call", 
        new Ability(AbilityEffect.TRADE, 1, "Trade value"));
    
    // Port of Call - Scrap ability with multiple effects
    Ability portScrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
    portScrap.addEffect(AbilityEffect.DRAW, 1);
    portScrap.addEffect(AbilityEffect.DESTROY_BASE, 1);
    CardAbilityMapper.addAbility("Port of Call", portScrap);
}
```

---

## Blob Destroyer Example

**Card Description:**
- Main ability: 6 Damage
- Ally bonus: Scrap a card AND destroy opponent base

**Code:**
```java
private static void registerCardAbilities() {
    // Blob Destroyer - Main ability
    CardAbilityMapper.addAbility("Blob Destroyer", 
        new Ability(AbilityEffect.DAMAGE, 6, "Direct attack"));
    
    // Blob Destroyer - Ally bonus with multiple effects
    Ability blobAlly = new Ability(AbilityType.ALLY, "Ally: Scrap + Destroy base");
    blobAlly.addEffect(AbilityEffect.SCRAP, 1);
    blobAlly.addEffect(AbilityEffect.DESTROY_BASE, 1);
    blobAlly.setAbilityType(AbilityType.ALLY);  // Explicitly mark as ally
    CardAbilityMapper.addAbility("Blob Destroyer", blobAlly);
}
```

---

## Trading Hub Example

**Card Description:**
- Main ability: +2 Trade
- Scrap ability: +1 Authority AND Draw a card

**Code:**
```java
private static void registerCardAbilities() {
    // Trading Hub - Main ability
    CardAbilityMapper.addAbility("Trading Hub", 
        new Ability(AbilityEffect.TRADE, 2, "Extra trade"));
    
    // Trading Hub - Scrap ability
    Ability hubScrap = new Ability(AbilityType.SCRAP, "Scrap: Authority + Draw");
    hubScrap.addEffect(AbilityEffect.AUTHORITY, 1);
    hubScrap.addEffect(AbilityEffect.DRAW, 1);
    CardAbilityMapper.addAbility("Trading Hub", hubScrap);
}
```

---

## Complete CardRegistry Setup

```java
public class CardRegistry {

    public static void initializeAll() {
        registerCardClassifications();
        registerCardAbilities();
        registerCardCosts();
    }

    private static void registerCardClassifications() {
        // Ships
        CardClassifier.registerCard("Port of Call", Card.CardType.SHIP);
        CardClassifier.registerCard("Blob Destroyer", Card.CardType.SHIP);
        CardClassifier.registerCard("Trading Hub", Card.CardType.SHIP);
        CardClassifier.registerCard("Fighter", Card.CardType.SHIP);
        
        // Bases
        CardClassifier.registerCard("Battle Fortress", Card.CardType.BASE);
        CardClassifier.registerCard("Central Office", Card.CardType.BASE);
    }

    private static void registerCardAbilities() {
        // ===== SIMPLE SHIPS =====
        CardAbilityMapper.addAbility("Fighter", 
            new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
        
        // ===== COMPLEX SHIPS WITH SCRAP ABILITIES =====
        
        // Port of Call
        CardAbilityMapper.addAbility("Port of Call", 
            new Ability(AbilityEffect.TRADE, 1, "Trade value"));
        
        Ability portScrap = new Ability(AbilityType.SCRAP, "Scrap: Draw + Destroy base");
        portScrap.addEffect(AbilityEffect.DRAW, 1);
        portScrap.addEffect(AbilityEffect.DESTROY_BASE, 1);
        CardAbilityMapper.addAbility("Port of Call", portScrap);
        
        // Trading Hub
        CardAbilityMapper.addAbility("Trading Hub", 
            new Ability(AbilityEffect.TRADE, 2, "Extra trade"));
        
        Ability hubScrap = new Ability(AbilityType.SCRAP, "Scrap: Authority + Draw");
        hubScrap.addEffect(AbilityEffect.AUTHORITY, 1);
        hubScrap.addEffect(AbilityEffect.DRAW, 1);
        CardAbilityMapper.addAbility("Trading Hub", hubScrap);
        
        // ===== ALLY CARDS =====
        
        // Blob Destroyer
        CardAbilityMapper.addAbility("Blob Destroyer", 
            new Ability(AbilityEffect.DAMAGE, 6, "Direct attack"));
        
        Ability blobAlly = new Ability(AbilityType.ALLY, "Ally: Scrap + Destroy base");
        blobAlly.addEffect(AbilityEffect.SCRAP, 1);
        blobAlly.addEffect(AbilityEffect.DESTROY_BASE, 1);
        CardAbilityMapper.addAbility("Blob Destroyer", blobAlly);
        
        // ===== BASES =====
        
        // Battle Fortress
        CardAbilityMapper.addAbility("Battle Fortress", 
            new Ability(AbilityEffect.AUTHORITY, 4, "Defense"));
        
        // Central Office
        CardAbilityMapper.addAbility("Central Office", 
            new Ability(AbilityEffect.AUTHORITY, 6, "Base defense"));
        
        CardAbilityMapper.addAbility("Central Office", 
            new Ability(AbilityEffect.TRADE, 2, "Trade value"));
    }

    private static void registerCardCosts() {
        // TODO: Add card costs if needed
    }
}
```

---

## Query Examples

Once you've registered cards, you can query them:

```java
// Get all cards with scrap abilities
Set<String> scrapCards = CardAbilityMapper.getScrapCards();
// Returns: [Port of Call, Trading Hub]

// Get all cards with ally bonuses
Set<String> allyCards = CardAbilityMapper.getAllyCards();
// Returns: [Blob Destroyer]

// Get scrap abilities for Port of Call
List<Ability> portScrapAbilities = CardAbilityMapper.getScrapAbilities("Port of Call");
Ability scrapAbility = portScrapAbilities.get(0);
// scrapAbility.isComplex() == true (has 2 effects)
// scrapAbility.getEffectCount() == 2
// scrapAbility.hasEffect(AbilityEffect.DRAW) == true
// scrapAbility.getValueForEffect(AbilityEffect.DRAW) == 1

// Find all cards with DRAW effect (searches all effects)
Set<String> drawCards = CardAbilityMapper.getCardsByEffect(AbilityEffect.DRAW);
// Returns: [Port of Call, Trading Hub]

// Find complex ability cards
Set<String> complexCards = CardAbilityMapper.getComplexAbilityCards();
// Returns: [Port of Call, Trading Hub, Blob Destroyer]
```

---

## Step-by-Step Setup

### Step 1: Copy the template above into `CardRegistry.java`

### Step 2: Replace placeholder cards with your actual cards

### Step 3: Verify by running GameState

The abilities will automatically be registered when the game starts.

### Step 4: Query in game code

Example in GameBoardFrame or ServerBoardFrame:
```java
// Check if a card has scrap ability
if (CardAbilityMapper.hasScrapAbility(cardName)) {
    // Show scrap button or trigger scrap logic
}

// Get all scrap effects
List<Ability> scrapAbilities = CardAbilityMapper.getScrapAbilities(cardName);
for (Ability ability : scrapAbilities) {
    for (AbilityEffectValue effect : ability.getEffects()) {
        // Process each effect: DRAW, DESTROY_BASE, etc.
    }
}
```

---

## Common Patterns

### Pattern 1: Scrap Ability with Two Effects
```java
Ability scrap = new Ability(AbilityType.SCRAP, "Scrap effect");
scrap.addEffect(AbilityEffect.EFFECT1, value1);
scrap.addEffect(AbilityEffect.EFFECT2, value2);
CardAbilityMapper.addAbility("Card Name", scrap);
```

### Pattern 2: Card with Main + Scrap Abilities
```java
// Main
CardAbilityMapper.addAbility("Card Name", 
    new Ability(AbilityEffect.MAIN_EFFECT, mainValue, "Main"));

// Scrap
Ability scrap = new Ability(AbilityType.SCRAP, "Scrap");
scrap.addEffect(AbilityEffect.SCRAP_EFFECT1, value1);
scrap.addEffect(AbilityEffect.SCRAP_EFFECT2, value2);
CardAbilityMapper.addAbility("Card Name", scrap);
```

### Pattern 3: Ally Bonus with Multiple Effects
```java
Ability ally = new Ability(AbilityType.ALLY, "Ally bonus");
ally.addEffect(AbilityEffect.EFFECT1, value1);
ally.addEffect(AbilityEffect.EFFECT2, value2);
CardAbilityMapper.addAbility("Card Name", ally);
```
