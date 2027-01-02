package behavioural.state;

public class HasCoin implements StateInterface {
    @Override
    public StateInterface insertCoin() {
        System.out.println("Coin already Inserted");
        return this;
    }

    @Override
    public StateInterface select() {
        System.out.println("Coin Selected to Remove");
        return new Idle();
    }

    @Override
    public String name() {
        return "Has Coin";
    }
}
