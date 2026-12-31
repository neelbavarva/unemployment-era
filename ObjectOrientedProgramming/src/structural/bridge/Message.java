package structural.bridge;

public abstract class Message {
    protected final Channel channel;

    protected Message(Channel channel) {
        this.channel = channel;
    }

    abstract String send();
}
