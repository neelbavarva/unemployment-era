package structural.adapter;

public class PaytmSdk {
    void makePayment(long rupees, String currency) {
        System.out.println("charged Rs " + rupees + " " + currency + " via PaytmSDK");
    }
}
