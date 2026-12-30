package creational.singleton;

public class DoubleCheckedConfig {
    private static volatile DoubleCheckedConfig INSTANCE;

    private DoubleCheckedConfig() {

    }

    public DoubleCheckedConfig get() {
        if (INSTANCE == null) {
            synchronized (DoubleCheckedConfig.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DoubleCheckedConfig();
                }
            }
        }

        return INSTANCE;
    }
}
