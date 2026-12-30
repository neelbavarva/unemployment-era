package creational.factorymethod;

public class Factory {
    public void main(String[] args) {

        // Factory Method
        Notifier.FactoryMethod f = new Notifier.EmailFactory();
        f.send();
    }
}
