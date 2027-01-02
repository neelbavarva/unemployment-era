package structural.proxy;

public class Proxy {
    public void main(String[] args) {
        PriceService priceService = new CachePrice();
        System.out.println(priceService.getPrice(1));
        System.out.println(priceService.getPrice(1));
        System.out.println(priceService.getPrice(2));
        System.out.println(priceService.getPrice(1));
    }
}
