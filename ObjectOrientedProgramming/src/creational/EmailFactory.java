package creational;

public class EmailFactory extends FactoryMethod {

    @Override
    Notifier createNotifier() {
        return new EmailNotifier();
    }
}
