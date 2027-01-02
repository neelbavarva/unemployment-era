package behavioural.template;

public class Template {
    public void main(String[] args) {
        BaseNotifier notifier = new EmailNotifier();
        notifier.notify("Neel", "Bav");
        // notifier.send("Neel", "Bav");
        // Hide this method by placing Notifier in different package, this should not be accessible to users
    }
}
