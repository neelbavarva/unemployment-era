package structural.adapter;

public interface PaymentGateway {
    void pay(long rupees, String currency);
}
