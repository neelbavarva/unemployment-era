package behavioural.observer;

import java.util.ArrayList;
import java.util.List;

public class OrderService {
    private final List<OrderListner> orderListnerList;

    public OrderService() {
        this.orderListnerList = new ArrayList<>();
    }

    public void subscribe(OrderListner orderListner) {
        orderListnerList.add(orderListner);
    }

    public void unSubscribe(OrderListner orderListner) {
        // Unsubscribe listeners you no longer need, or they stay in memory
    }

    public void place(String id) {
        for (OrderListner ol : orderListnerList) {
            try {
                ol.placeOrder(id);
            } catch (Exception e) {

            }
        }
    }
}
