package creational.abstractfactory;

public class Factory {
    public void main(String[] args) {
        Checkout c = new Checkout(new RazorFactory());
        c.payAndRefund();
    }
}
