package datastructures;

public interface MapClass<K, V> {
    V get(K key);

    void put(K key, V value);

    void remove(K key);

    boolean containsKey(K key);

    boolean containsValue(V value);

    void print();

    boolean isEmpty();

    void clear();

    void putIfAbsent(K key, V value);

    int size();
}
