package creational;

public class Factory {
    public void main(String[] args) {

        // Simple Factory
        Notifier n = SimpleFactory.create("EMAIL");
        n.send();

        // Factory Method
        FactoryMethod f = new EmailFactory();
        f.send();

        // Simple Lambda
        Notifier nL = SimpleLambdaFactory.create("EMAIL");
        nL.send();
    }
}
