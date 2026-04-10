import java.io.Serializable;
public enum Faction implements Serializable {
    MACHINE("Machine", new java.awt.Color(100, 100, 100)),
    TRADE_FEDERATION("Trade Federation", new java.awt.Color(50, 100, 150)),
    STAR_EMPIRE("Star Empire", new java.awt.Color(200, 50, 50)),
    BLOB("Blob", new java.awt.Color(100, 150, 50));

    private final String displayName;
    private final java.awt.Color color;

    Faction(String displayName, java.awt.Color color) {
        this.displayName = displayName;
        this.color = color;
    }

    public String getDisplayName() {
        return displayName;
    }

    public java.awt.Color getColor() {
        return color;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
