package behavioural.state;

public class Idle implements StateInterface {
    @Override
    public StateInterface insertCoin() {
        System.out.println("Coin Inserted");
        return new HasCoin();
    }

    @Override
    public StateInterface select() {
        System.out.println("Nothing to Remove");
        return this;
    }

    @Override
    public String name() {
        return "Idle";
    }
}
