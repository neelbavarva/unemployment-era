package basics;

public class Basics {
    public void main(String[] args) {
        CarOwner shubham = new Shubham(new Slavia());
        CarOwner archit = new Archit(new Scorpio());
        shubham.printCarName();
        archit.printCarName();
    }
}
