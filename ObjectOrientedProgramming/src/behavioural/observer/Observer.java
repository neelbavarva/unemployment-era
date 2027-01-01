package behavioural.observer;

public class Observer {
    public void main(String[] args) {
        OrderService orderService = new OrderService();
        orderService.subscribe(new EmailListner());
        orderService.subscribe(new InventoryListner());
        orderService.place("274893");
    }
}
