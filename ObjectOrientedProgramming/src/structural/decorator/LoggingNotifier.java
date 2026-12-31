package structural.decorator;

public class LoggingNotifier implements Notifier {

    private final Notifier notifier;

    public LoggingNotifier(Notifier notifier) {
        this.notifier = notifier;
    }

    @Override
    public String send(String message) {
        System.out.println("Logging Called");
        return notifier.send(message);
    }
}
