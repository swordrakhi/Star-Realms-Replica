public class CardFactory {

    public static Ship createViper() {
        Ship viper = new Ship("Viper", 1, Faction.TRADE_FEDERATION, 1, 0,
                "Basic Trade Federation attack ship", "public/Star Realms Cards/Viper/viper.png");
        viper.addAbility(new Ability(AbilityEffect.DAMAGE, 1, "Basic attack"));
        viper.addTrait("Corvette");
        return viper;
    }
    public static Card createScout() {
        Card scout = new Card("Scout", 0, Card.CardType.EXPLORER, 
                "Basic Trade Federation trader", "public/Star Realms Cards/Scout/scout.png");
        scout.addAbility(new Ability(AbilityEffect.TRADE, 1, "Trade value"));
        return scout;
    }
    public static Ship createExplorer() {
        Ship explorer = new Ship("Explorer", 2, Faction.TRADE_FEDERATION, 1, 1,
                "Mid-tier Trade Federation ship", "public/Star Realms Cards/Explorer/explorer.png");
        explorer.addAbility(new Ability(AbilityEffect.TRADE, 2, "Trade bonus"));
        explorer.addAbility(new Ability(AbilityEffect.DAMAGE, 1, "", Faction.TRADE_FEDERATION, "Ally bonus damage"));
        explorer.addTrait("Corvette");
        return explorer;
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
