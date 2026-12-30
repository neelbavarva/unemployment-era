package creational.abstractfactory;

public class Checkout {
    private Payment payment;
    private Refund refund;

    Checkout(AbstractFactory abstractFactory) {
        this.payment = abstractFactory.getPayment();
        this.refund = abstractFactory.getRefund();
    }

    public void payAndRefund() {
        payment.pay();
        refund.refund();
    }
}
