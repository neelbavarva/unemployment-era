package structural.proxy;

import java.util.*;

public class CachePrice implements PriceService {
    private PriceService priceService;
    private Map<Integer, Integer> cache = new HashMap<>();

    @Override
    public int getPrice(int id) {
        if (Objects.isNull(priceService)) {
            priceService = new RemotePrice();
        }

        if (cache.containsKey(id)) {
            System.out.println("Cache call");
            return cache.get(id);
        }
        int getRemotePrice = priceService.getPrice(id);
        cache.put(id, getRemotePrice);
        return getRemotePrice;
    }
}
