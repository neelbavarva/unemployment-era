package creational;

public class SimpleFactory {
    static Notifier create(String channel) {
        return switch (channel) {
            case "EMAIL" -> new EmailNotifier();
            case "SMS" -> new SMSNotifier();
            default -> throw new IllegalArgumentException("Unknown Channel " + channel);
        };
    }
}
