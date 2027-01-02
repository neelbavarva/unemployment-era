package behavioural.state;

public class VendingMachine {
    private StateInterface state = new Idle();

    public void addCoin() {
        state = state.insertCoin();
    }

    public void select() {
        state = state.select();
    }
}
