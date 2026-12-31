package structural.bridge;

public class OtpMessage extends Message {
    protected OtpMessage(Channel channel) {
        super(channel);
    }

    @Override
    String send() {
        return channel.deliver("Otp Message");
    }
}
