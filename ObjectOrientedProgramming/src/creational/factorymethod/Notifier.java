package creational.factorymethod;

public interface Notifier {
    void send();

    abstract class FactoryMethod {

        abstract Notifier createNotifier();

        public final void send() {
            Notifier n = createNotifier();
            n.send();
        }
    }

    class EmailFactory extends FactoryMethod {

        @Override
        Notifier createNotifier() {
            return new EmailNotifier();
        }
    }
}
