package basics;

public class Scorpio implements Car {
    @Override
    public void printCarName() {
        System.out.println("OOPs.Scorpio");
    }

    @Override
    public void brake() {
        System.out.println("SUV Brakes");
    }

    @Override
    public void acc() {
        System.out.println("SUV Acc");
    }
}
