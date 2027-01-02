package behavioural.template;

public class EmailNotifier extends BaseNotifier {
    @Override
    protected void send(String from, String to) {
        System.out.println("Emailed to " + to + " from " + from);
    }
}
