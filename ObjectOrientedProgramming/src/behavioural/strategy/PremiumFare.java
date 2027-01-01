package behavioural.strategy;

public class PremiumFare implements FareStrategy {
    @Override
    public int fare(int km) {
        return 20 * km;
    }
}
