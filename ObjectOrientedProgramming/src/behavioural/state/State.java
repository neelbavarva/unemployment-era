package behavioural.state;

public class State {
    public void main(String[] args) {
        VendingMachine vendingMachine = new VendingMachine();
        vendingMachine.addCoin();
        vendingMachine.addCoin();
        vendingMachine.select();
        vendingMachine.select();
    }
}
