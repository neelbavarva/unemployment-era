package creational.objectpool;

public class Connection {
    final int id;

    Connection(int id) {
        this.id = id;
        System.out.println("opened " + id);
    }
}
