package structural.bridge;

public class Bridge {
    public void main(String[] args) {
        Channel channel = new EmailChannel();
        Message message = new OtpMessage(channel);
        System.out.println(message.send());
    }
}
