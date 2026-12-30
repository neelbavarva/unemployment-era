package creational.factorymethod;

public class EmailNotifier implements Notifier {
    public void send() {
        System.out.println("Email send");
    }
}
