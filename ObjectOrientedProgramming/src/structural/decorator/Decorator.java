package structural.decorator;

public class Decorator {
    public void main(String[] args) {
        Notifier n = new EncNotifier(new LoggingNotifier(new BasicNotifier()));
        System.out.println(n.send("Test Message"));
    }
}
