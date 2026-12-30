package creational;

public class SMSFactory extends FactoryMethod {
    @Override
    Notifier createNotifier() {
        return new SMSNotifier();
    }
}
