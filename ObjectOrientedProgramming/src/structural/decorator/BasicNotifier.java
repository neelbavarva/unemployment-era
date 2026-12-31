package structural.decorator;

public class BasicNotifier implements Notifier {
    @Override
    public String send(String message) {
        return ("Basic Notifier - " + message);
    }
}
