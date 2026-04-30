import java.util.List;

/**
 * Builds Card / Ship instances. The createFromRegistry method is the canonical
 * way to create any card whose data lives in CardRegistry — it pulls the type,
 * faction, cost, abilities, and image path together into a single Card object.
 */
public class CardFactory {

    // Where the card art lives. The current project keeps every named card
    // (ships, bases, outposts) inside this single folder, named "<Name>.png".
    private static final String SHIPS_DIR = "StarRealms/public/SRCards/Ships/";

    public static Ship createViper() {
        Ship viper = new Ship("Viper", 1, Faction.TRADE_FEDERATION, 1, 0,
                "Basic Trade Federation attack ship", "StarRealms/public/SRCards/Viper/viper.png");
        viper.addAbility(new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
        viper.addTrait("Corvette");
        return viper;
    }

    public static Card createScout() {
        Card scout = new Card("Scout", 0, Card.CardType.EXPLORER,
                "Basic Trade Federation trader", "StarRealms/public/SRCards/Scout/scout.png");
        scout.addAbility(new Ability(AbilityEffect.TRADE, 1, "Trade value"));
        return scout;
    }

    public static Ship createExplorer() {
        Ship explorer = new Ship("Explorer", 2, Faction.TRADE_FEDERATION, 1, 1,
                "Mid-tier Trade Federation ship", "StarRealms/public/SRCards/Explorer/explorer.png");
        explorer.addAbility(new Ability(AbilityEffect.TRADE, 2, "Trade bonus"));
        explorer.addAbility(new Ability(AbilityEffect.DAMAGE, 1, Faction.TRADE_FEDERATION, "Ally bonus damage"));
        explorer.addTrait("Corvette");
        return explorer;
    }

    /**
     * Build a Card (or Ship) for any name registered in the CardRegistry.
     * Pulls type from CardClassifier, abilities from CardAbilityMapper,
     * cost from CardCostMapper, and assembles a fresh instance.
     */
    public static Card createFromRegistry(String cardName) {
        if (!CardClassifier.isCardRegistered(cardName)) {
            return null;
        }
        Card.CardType type = CardClassifier.getCardType(cardName);
        int cost = CardCostMapper.getCost(cardName);
        String imagePath = SHIPS_DIR + cardName + ".png";

        Card card;
        if (type == Card.CardType.SHIP) {
            // Ships are built as Ship instances so combat stats are tracked.
            card = new Ship(cardName, cost, Faction.TRADE_FEDERATION, 0, 0,
                    cardName, imagePath);
            // The faction info is stored on the Ship class — overwrite via
            // a fresh Ship when we know more (best-effort: we don't have a
            // setter, but the abilities themselves carry faction info).
        } else {
            card = new Card(cardName, cost, type, cardName, imagePath);
        }

        List<Ability> abilities = CardAbilityMapper.getAbilities(cardName);
        for (Ability a : abilities) {
            card.addAbility(a);
        }
        return card;
    }

    public static Ship createCustomShip(String name, int cost, Faction faction,
                                        int attack, int defense, String imagePath) {
        return new Ship(name, cost, faction, attack, defense, "Custom ship", imagePath);
    }

    public static Card createCustomCard(String name, int cost, Card.CardType type,
                                       String description, String imagePath) {
        return new Card(name, cost, type, description, imagePath);
    }
}
