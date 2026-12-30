package creational.objectpool;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class Pool {
    private final BlockingQueue<Connection> queue;

    Pool(int size) {
        queue = new ArrayBlockingQueue<>(size);
        for (int i = 1; i <= size; i++) {
            queue.add(new Connection(i));
        }
    }

    public Connection borrow() throws InterruptedException {
        Connection connection = queue.poll(5, TimeUnit.MILLISECONDS);
        if (connection == null) {
            throw new IllegalStateException("Pool Exhausted");
        }

        return connection;
    }

    public void giveBack(Connection connection) {
        queue.add(connection);
    }
}
