import java.io.Serializable;


public class GameAction implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        PLAY_CARD,
        PLAY_ALL,
        BUY_CARD,
        END_TURN,
        // Attack an opponent base or outpost (cardName = base/outpost name to target)
        ATTACK_BASE,
        // Attack the opponent player directly (no card target)
        ATTACK_PLAYER
    }

    private final Type type;
    private final String playerName;
    private final String cardName;
    private final boolean isExplorer;

    public GameAction(Type type, String playerName) {
        this(type, playerName, null, false);
    }

    public GameAction(Type type, String playerName, String cardName) {
        this(type, playerName, cardName, false);
    }

    public GameAction(Type type, String playerName, String cardName, boolean isExplorer) {
        this.type = type;
        this.playerName = playerName;
        this.cardName = cardName;
        this.isExplorer = isExplorer;
    }

    public Type getType() { return type; }
    public String getPlayerName() { return playerName; }
    public String getCardName() { return cardName; }
    public boolean isExplorer() { return isExplorer; }

    @Override
    public String toString() {
        switch (type) {
            case ATTACK_PLAYER:
                return playerName + " attacks opponent";
            case ATTACK_BASE:
                return playerName + " attacks " + (cardName != null ? cardName : "base");
            default:
                return type + " by " + playerName + (cardName != null ? " (" + cardName + ")" : "");
        }
    }
}
