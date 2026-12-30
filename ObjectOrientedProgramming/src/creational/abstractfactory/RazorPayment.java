package creational.abstractfactory;

public class RazorPayment implements Payment{
    @Override
    public void pay() {
        System.out.println("Razor Payment");
    }
}
