package creational.prototype;

public class Square implements Shape {
    private final int side;

    Square(int side) {
        this.side = side;
    }

    @Override
    public Shape copy() {
        return new Square(side);
    }

    @Override
    public void describe() {
        System.out.println("Square of side - " + side);
    }
}
