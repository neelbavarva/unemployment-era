import datastructures.HashMapClass;

public class Main {
    public void main(String[] args) {
        System.out.println("Hello rabbit hole");
        HashMapClass<String, Integer> map = new HashMapClass<>();

// 1. No collision
        map.put("A", 3);        // hash 65 → bucket 1
        map.put("B", 2);        // hash 66 → bucket 2

// 2. Different hash, same bucket
        map.put("Q", 10);       // hash 81 → bucket 1, chained with "A"
        map.put("a", 20);       // hash 97 → bucket 1, chain is now A, Q, a


// 3. Exactly the same hash, so they collide at ANY capacity
        map.put("Aa", 100);     // hash 2112 → bucket 0
        map.put("BB", 200);     // hash 2112 → bucket 0

// 4. Same key again: must overwrite, not add a node
        map.put("A", 99);
        map.put("Q", 11);                // overwrite in the middle of a chain
        map.put(new String("B"), 50);    // must overwrite too; adds a duplicate if you use ==

// 5. Null key and null value
        map.put(null, 7);       // usually bucket 0
        map.put("C", null);     // hash 67 → bucket 3
map.remove("BB");
        map.print();
//        System.out.println(map.get(null));
    }
}
