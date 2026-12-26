package datastructures;

public class HashSetClass<E> implements SetClass<E> {
    private MapClass map;
    private final Object PRESENT = new Object();

    public HashSetClass() {
        map = new HashMapClass();
    }

    public HashSetClass(int capacity) {
        map = new HashMapClass(capacity);
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void add(E element) {
        map.putIfAbsent(element, PRESENT);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void remove(E element) {
        map.remove(element);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean contains(E element) {
        return map.containsKey(element);
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public void clear() {
        map.clear();
    }
}
