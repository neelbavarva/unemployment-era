package behavioural.observer;

public class EmailListner implements OrderListner {
    @Override
    public void placeOrder(String id) {
        System.out.println("Email -> " + id);
    }
}
