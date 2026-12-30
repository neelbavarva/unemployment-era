package creational.abstractfactory;

public class RazorRefund implements Refund {

    @Override
    public void refund() {
        System.out.println("Razor Refund");
    }
}
