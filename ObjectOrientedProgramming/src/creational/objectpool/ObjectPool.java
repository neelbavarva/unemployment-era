package creational.objectpool;

public class ObjectPool {
    public void main(String[] args) throws InterruptedException {
        Pool p = new Pool(2);
        Connection c1 = p.borrow();
        Connection c2 = p.borrow();
        p.giveBack(c1);
        Connection c3 = p.borrow();
        System.out.println("Reused " + (c3 == c1));
        try {
            p.borrow();
            p.borrow();
            p.borrow();
            p.borrow();
        } catch (InterruptedException e) {

        }
    }
}
