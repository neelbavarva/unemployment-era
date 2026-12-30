package creational.simplefactory;

import creational.factorymethod.Notifier;

public class Factory {
    public void main(String[] args) {

        // Simple Factory
        Notifier n = SimpleFactory.create("EMAIL");
        n.send();

        // Simple Lambda
        Notifier nL = SimpleLambdaFactory.create("EMAIL");
        nL.send();
    }
}
