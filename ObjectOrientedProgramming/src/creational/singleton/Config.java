package creational.singleton;

public class Config {
    private int timeout = 30;

    private Config() {
        System.out.println("Constructor Created");
    }

    private static class Holder {
        static final Config INSTANCE = new Config();
    }

    public static Config getInstance() {
        return Holder.INSTANCE;
    }
}
