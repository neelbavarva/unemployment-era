package behavioural.template;

public abstract class BaseNotifier {
    protected final void notify(String from, String to) {
        validate(from, to);
        authorize(from, to);
        send(from, to);
    }

    private final void validate(String from, String to) {
        System.out.println("Validate");
    }

    private final void authorize(String from, String to) {
        System.out.println("Authorize");
    }

    protected abstract void send(String from, String to);
}
