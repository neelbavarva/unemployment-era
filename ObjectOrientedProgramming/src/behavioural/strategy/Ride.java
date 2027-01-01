package behavioural.strategy;

public class Ride {
    private FareStrategy fareStrategy;

    public Ride(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    public void setFareStrategy(FareStrategy fareStrategy) {
        this.fareStrategy = fareStrategy;
    }

    public int fare(int km) {
        return fareStrategy.fare(km);
    }
}
