import java.io.Serializable;

/**
 * A serializable action the client sends to the server (or the host applies
 * locally through the same code path) to mutate the GameState.
 *
 * The server is authoritative: it applies the action to its GameState and then
 * broadcasts the updated state to all clients.
 */
public class GameAction implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        PLAY_CARD,    // play a single card from hand
        PLAY_ALL,     // play every card remaining in hand
        BUY_CARD,     // buy from trade row (or explorer)
        END_TURN      // end current turn
    }

    private final Type type;
    private final String playerName;
    private final String cardName;        // identifies which card (by name)
    private final boolean isExplorer;     // true if BUY_CARD targeted the explorer pile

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
        return type + " by " + playerName + (cardName != null ? " (" + cardName + ")" : "");
    }
}
