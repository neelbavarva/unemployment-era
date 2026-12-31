package structural.adapter;

public class PaytmAdapter implements PaymentGateway {
    private final PaytmSdk paytmSdk;

    public PaytmAdapter(PaytmSdk paytmSdk) {
        this.paytmSdk = paytmSdk;
    }

    @Override
    public void pay(long rupees, String currency) {
        paytmSdk.makePayment(rupees, currency);
    }
}
