package structural.facade;

public class Shipping {
    String ship(String product) {
        System.out.println("shipped " + product);
        return "TRK-9";
    }
}
