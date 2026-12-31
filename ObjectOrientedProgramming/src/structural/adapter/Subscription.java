package structural.adapter;

public class Subscription {
    private final PaymentGateway paymentGateway;

    public Subscription(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public void makeSubscription(long rupees, String currency) {
        paymentGateway.pay(rupees, currency);
    }
}
