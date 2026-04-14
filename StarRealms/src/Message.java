import java.io.Serializable;

public class Message implements Serializable {

    public enum Type {
        JOIN_REQUEST,
        JOIN_ACCEPTED,
        JOIN_REJECTED,
        PLAYER_JOINED,
        CHAT,
        GAME_START,
        GAME_STATE_UPDATE,
        TRADE_ROW_UPDATE,
        PLAYER_ACTION,
        TURN_END,
        ACTIVE_PLAYER_CHANGED
    }

    private final Type type;
    private final String content;
    private GameState gameState;
    private String actionDetails;

    public Message(Type type, String content) {
        this.type = type;
        this.content = content;
    }

    public Message(Type type, String content, GameState gameState) {
        this.type = type;
        this.content = content;
        this.gameState = gameState;
    }

    public Message(Type type, String content, String actionDetails) {
        this.type = type;
        this.content = content;
        this.actionDetails = actionDetails;
    }

    public Type getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public GameState getGameState() {
        return gameState;
    }

    public String getActionDetails() {
        return actionDetails;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + content;
    }
}
