package structural.facade;

public class Facade {
    public void main(String[] args) {
        OrderFacade facade = new OrderFacade();
        facade.makeOrder("Product Name", 500);
    }
}
