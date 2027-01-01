package behavioural.strategy;

public class NormalFare implements FareStrategy {
    @Override
    public int fare(int km) {
        return 10 * km;
    }
}
