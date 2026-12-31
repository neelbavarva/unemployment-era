package structural.bridge;

public class AlertMessage extends Message {
    protected AlertMessage(Channel channel) {
        super(channel);
    }

    @Override
    String send() {
        return channel.deliver("Alert Message");
    }
}
