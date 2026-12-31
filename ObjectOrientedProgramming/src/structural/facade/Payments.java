package structural.facade;

public class Payments {
    String charge(int amount) {
        System.out.println("charged " + amount);
        return "P-1";
    }
}
