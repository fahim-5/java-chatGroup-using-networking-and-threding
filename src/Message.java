import java.io.Serializable;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String from;
    private final String to;
    private final String text;
    private final String type;

    public Message(String from, String to, String text, String type) {
        this.from = from;
        this.to = to;
        this.text = text;
        this.type = type;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public String getText() {
        return text;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Message{" +
                "from='" + from + '\'' +
                ", to='" + to + '\'' +
                ", text='" + (text.length() > 50 ? text.substring(0, 50) + "..." : text) + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
