package creational.abstractfactory;

public class RazorFactory implements AbstractFactory {
    @Override
    public Payment getPayment() {
        return new RazorPayment();
    }

    @Override
    public Refund getRefund() {
        return new RazorRefund();
    }
}
