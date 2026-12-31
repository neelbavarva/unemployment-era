package structural.facade;

public class Inventory {
    boolean reserve(String sku) {
        System.out.println("reserved " + sku);
        return true;
    }
}
