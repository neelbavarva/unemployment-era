package behavioural.template;

public class SmsNotifier extends BaseNotifier {
    @Override
    protected void send(String from, String to) {
        System.out.println("Send sms to " + to + " from " + from);
    }
}
