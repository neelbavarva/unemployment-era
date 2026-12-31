package structural.adapter;

public class StripeAdapter implements PaymentGateway {
    private final StripeSdk stripeSdk;

    public StripeAdapter(StripeSdk stripeSdk) {
        this.stripeSdk = stripeSdk;
    }

    @Override
    public void pay(long rupees, String currency) {
        stripeSdk.makePayment(rupees * 100, currency);
    }
}
