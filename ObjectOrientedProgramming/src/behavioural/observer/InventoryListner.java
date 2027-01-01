package behavioural.observer;

public class InventoryListner implements OrderListner {
    @Override
    public void placeOrder(String id) {
        System.out.println("Inventory -> " + id);
    }
}
