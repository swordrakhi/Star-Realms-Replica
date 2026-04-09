import java.io.Serializable;

public class Message implements Serializable {

    public enum Type {
        JOIN_REQUEST,
        JOIN_ACCEPTED,
        JOIN_REJECTED,
        PLAYER_JOINED,
        CHAT
    }

    private final Type type;
    private final String content;

    public Message(Type type, String content) {
        this.type = type;
        this.content = content;
    }

    public Type getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "[" + type + "] " + content;
    }
}
