package creational.simplefactory;

import creational.factorymethod.Notifier;

public class SimpleLambdaFactory {
    static Notifier create(String channel) {
        return switch (channel) {
            case "EMAIL" -> () -> System.out.println("Email send");
            case "SMS" -> () -> System.out.println("SMS send");
            default -> throw new IllegalArgumentException("Unknown Channel " + channel);
        };
    }
}
