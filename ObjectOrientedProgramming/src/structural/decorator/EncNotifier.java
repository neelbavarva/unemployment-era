package structural.decorator;

public class EncNotifier implements Notifier {
    private final Notifier notifier;

    public EncNotifier(Notifier notifier) {
        this.notifier = notifier;
    }

    @Override
    public String send(String message) {
        return notifier.send("###" + message + "###");
    }
}
