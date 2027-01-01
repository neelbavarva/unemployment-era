package behavioural.strategy;

public class Strategy {
    public void main(String[] args) {
        Ride ride = new Ride(new NormalFare());
        System.out.println(ride.fare(10));
        ride = new Ride(km -> 5 * km);
        System.out.println(ride.fare(5));
    }
}
