package structural.adapter;

public class StripeSdk {
    void makePayment(long paise, String currency) {
        System.out.println("charged Rs " + paise / 100.0 + " " + currency + " via StripeSDK");
    }
}
