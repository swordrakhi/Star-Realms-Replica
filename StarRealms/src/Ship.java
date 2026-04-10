import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
public class Ship extends Card implements Serializable {
    private static final long serialVersionUID = 1L;

    private Faction faction;
    private int baseAttack;
    private int baseDefense;
    private boolean isPermanent;
    private List<String> traits;
    public Ship(String name, int cost, Faction faction, int baseAttack, int baseDefense, 
                String description, String imagePath) {
        super(name, cost, CardType.SHIP, description, imagePath);
        this.faction = faction;
        this.baseAttack = baseAttack;
        this.baseDefense = baseDefense;
        this.isPermanent = false;
        this.traits = new ArrayList<>();
    }
    public Faction getFaction() {
        return faction;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getBaseDefense() {
        return baseDefense;
    }

    public boolean isPermanent() {
        return isPermanent;
    }

    public List<String> getTraits() {
        return new ArrayList<>(traits);
    }
    public void setBaseAttack(int baseAttack) {
        this.baseAttack = baseAttack;
    }

    public void setBaseDefense(int baseDefense) {
        this.baseDefense = baseDefense;
    }

    public void setPermanent(boolean permanent) {
        isPermanent = permanent;
    }
    public void addTrait(String trait) {
        if (trait != null && !trait.isEmpty() && !traits.contains(trait)) {
            traits.add(trait);
        }
    }

    public void removeTrait(String trait) {
        traits.remove(trait);
    }

    public boolean hasTrait(String trait) {
        return traits.contains(trait);
    }

    public int getTotalCombatPower() {
        return baseAttack + getTotalDamage();
    }
    public int getTotalDefense() {
        return baseDefense + getTotalAuthority();
    }
    public boolean wouldBeDestroyed(int incomingDamage) {
        return incomingDamage > getTotalDefense();
    }

    public ShipStats calculateStats() {
        return new ShipStats(getTotalCombatPower(), getTotalDefense(), getTotalTrade(), getDrawCount());
    }

    @Override
    public String toString() {
        String base = super.toString();
        return base + "\n" +
                "Faction: " + faction + "\n" +
                "Attack: " + getTotalCombatPower() + " (base: " + baseAttack + ")\n" +
                "Defense: " + getTotalDefense() + " (base: " + baseDefense + ")\n" +
                "Traits: " + (traits.isEmpty() ? "None" : String.join(", ", traits));
    }

    public static class ShipStats implements Serializable {
        private static final long serialVersionUID = 1L;

        private int combatPower;
        private int defense;
        private int trade;
        private int draw;

        public ShipStats(int combatPower, int defense, int trade, int draw) {
            this.combatPower = combatPower;
            this.defense = defense;
            this.trade = trade;
            this.draw = draw;
        }

        public int getCombatPower() {
            return combatPower;
        }

        public int getDefense() {
            return defense;
        }

        public int getTrade() {
            return trade;
        }

        public int getDraw() {
            return draw;
        }

        @Override
        public String toString() {
            return "Combat: " + combatPower + ", Defense: " + defense + 
                   ", Trade: " + trade + ", Draw: " + draw;
        }
    }
}
