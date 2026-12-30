package creational.factorymethod;

public class SMSNotifier implements Notifier {
    public void send() {
        System.out.println("SMS send");
    }

    public static class SMSFactory extends FactoryMethod {
        @Override
        Notifier createNotifier() {
            return new SMSNotifier();
        }
    }
}
