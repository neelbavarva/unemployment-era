package structural.adapter;

public class Adapter {
    public void main(String[] args) {
        PaymentGateway paymentGateway = new StripeAdapter(new StripeSdk());
        Checkout checkout = new Checkout(paymentGateway);
        checkout.makeCheckout(1000, "INR");
    }

}
