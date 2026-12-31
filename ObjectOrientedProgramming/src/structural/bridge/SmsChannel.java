package structural.bridge;

public class SmsChannel implements Channel {
    @Override
    public String deliver(String message) {
        return ("Sms Channel " + message);
    }
}
