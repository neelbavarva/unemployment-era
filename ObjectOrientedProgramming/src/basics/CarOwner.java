package basics;

abstract class CarOwner {
    private Car car;

    CarOwner(Car car) {
        this.car = car;
    }

    public void printCarName() {
        car.printCarName();
    }
}
