package creational.singleton;

public class Singleton {

    public void main(String[] args) throws InterruptedException {
        Runnable r = () -> {
            for (int i = 0; i < 1000000; i++) {
                Config.getInstance();
            }
        };

        Thread t1 = new Thread(r);
        Thread t2 = new Thread(r);
        t1.start();t2.start();
        t1.join();t2.join();
    }
}
