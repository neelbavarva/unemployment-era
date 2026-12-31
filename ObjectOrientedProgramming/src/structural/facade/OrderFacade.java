package structural.facade;

public class OrderFacade {
    private final Inventory inventory = new Inventory();
    private final Payments payments = new Payments();
    private final Shipping shipping = new Shipping();

    public void makeOrder(String product, int amount) {
        if (!inventory.reserve(product)) {
            throw new IllegalStateException("out of stock");
        }
        payments.charge(amount);
        shipping.ship(product);
    }
}
