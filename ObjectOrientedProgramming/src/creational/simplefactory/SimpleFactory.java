package creational.simplefactory;

import creational.factorymethod.EmailNotifier;
import creational.factorymethod.Notifier;
import creational.factorymethod.SMSNotifier;

public class SimpleFactory {
    static Notifier create(String channel) {
        return switch (channel) {
            case "EMAIL" -> new EmailNotifier();
            case "SMS" -> new SMSNotifier();
            default -> throw new IllegalArgumentException("Unknown Channel " + channel);
        };
    }
}
