package creational;

public abstract class FactoryMethod {

    abstract Notifier createNotifier();

    public final void send() {
        Notifier n = createNotifier();
        n.send();
    }
}
