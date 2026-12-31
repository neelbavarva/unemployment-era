package structural.adapter;

public class Checkout {
    private final PaymentGateway paymentGateway;

    public Checkout(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public void makeCheckout(long rupees, String currency) {
        paymentGateway.pay(rupees, currency);
    }
}
