package structural.proxy;

public class RemotePrice implements PriceService {

    @Override
    public int getPrice(int id) {
        System.out.println("Remote call");
        return id * 10;
    }
}
