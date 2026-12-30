package creational.abstractfactory;

public interface AbstractFactory {
    Payment getPayment();

    Refund getRefund();
}
