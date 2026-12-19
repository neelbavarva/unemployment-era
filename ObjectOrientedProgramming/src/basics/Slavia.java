package basics;

public class Slavia implements Car {
    @Override
    public void printCarName() {
        System.out.println("OOPs.Slavia");
    }

    @Override
    public void brake() {
        System.out.println("Sedan Brakes");
    }

    @Override
    public void acc() {
        System.out.println("Sedan Acc");
    }
}