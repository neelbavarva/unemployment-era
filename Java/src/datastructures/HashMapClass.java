package datastructures;

import java.util.HashSet;
import java.util.Objects;

public class HashMapClass<K, V> implements MapClass<K, V> {

    private MapNode[] arr;
    private int size;
    private final double LOAD_FACTOR = 0.75;
    private final int MAX_CHAIN_LENGTH = 8;

    public HashMapClass() {
        this(16);
    }

    public HashMapClass(int capacity) {
        int cap = 16;
        while (cap < capacity) {
            cap *= 2;
        }
        arr = newTable(cap);
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private MapNode<K, V>[] newTable(int capacity) {
        return (MapNode<K, V>[]) new MapNode[capacity];
    }

    private int getIndex(K key) {
        int hashCode = Objects.hashCode(key);
        int h = hashCode ^ (hashCode >>> 16);
        return (h & ((arr.length) - 1));
    }

    public void put(K key, V value) {
        int index = getIndex(key);
        if (Objects.isNull(arr[index])) {
            arr[index] = new MapNode<>(key, value);
            size++;
            if (size > arr.length * LOAD_FACTOR) {
                resizeMap();
            }
        } else {
            MapNode curr = arr[index];
            MapNode prev = null;
            while (curr != null) {
                if (Objects.equals(curr.key, key)) {
                    curr.value = value;
                    return;
                }
                prev = curr;
                curr = curr.next;
            }

            if (!Objects.isNull(prev)) {
                prev.next = new MapNode(key, value);
                size++;
            }

            if (size > arr.length * LOAD_FACTOR) {
                resizeMap();
            }

        }
    }

    public void print() {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null) {
                MapNode curr = arr[i];
                while (curr != null) {
                    System.out.print(" [ " + curr.key + " : " + curr.value + " ] ");
                    System.out.print("->");
                    curr = curr.next;
                }
                System.out.println();
            }
        }
    }

    @SuppressWarnings("unchecked")
    public V get(K key) {
        int index = getIndex(key);
        MapNode curr = arr[index];
        while (Objects.nonNull(curr)) {
            if (Objects.equals(curr.key, key)) {
                return (V) curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resizeMap() {
        MapNode[] tempBucket = arr;
        arr = newTable(tempBucket.length * 2);
        size = 0;
        for (int i = 0; i < tempBucket.length; i++) {
            if (tempBucket[i] != null) {
                MapNode curr = tempBucket[i];
                while (curr != null) {
                    put((K) curr.key, (V) curr.value);
                    curr = curr.next;
                }
            }
        }
    }

    public int size() {
        return size;
    }

    public boolean containsKey(K key) {
        int index = getIndex(key);
        MapNode curr = arr[index];
        while (Objects.nonNull(curr)) {
            if (Objects.equals(curr.key, key)) {
                return true;
            }
            curr = curr.next;
        }

        return false;
    }

    public void remove(K key) {
        int index = getIndex(key);
        MapNode curr = arr[index];
        if (Objects.nonNull(curr) && Objects.equals(curr.key, key)) {
            arr[index] = curr.next;
            size--;
            return;
        }
        MapNode prev = null;
        while (Objects.nonNull(curr)) {
            if (Objects.equals(curr.key, key)) {
                prev.next = curr.next;
                size--;
                return;
            }
            prev = curr;
            curr = curr.next;
        }
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        arr = newTable(arr.length);
        size = 0;
    }

    public boolean containsValue(V value) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null) {
                MapNode curr = arr[i];
                while (curr != null) {
                    if (Objects.equals(value, curr.value)) {
                        return true;
                    }
                    curr = curr.next;
                }
            }
        }
        return false;
    }

    public void putIfAbsent(K key, V value) {
        int index = getIndex(key);
        MapNode curr = arr[index];
        MapNode prev = null;
        while (Objects.nonNull(curr)) {
            if (Objects.equals(curr.key, key)) {
                if (Objects.isNull(curr.value)) {
                    curr.value = value;
                }
                return;
            }
            prev = curr;
            curr = curr.next;
        }

        if (Objects.isNull(prev)) {
            arr[index] = new MapNode<>(key, value);
            size++;
        } else {
            prev.next = new MapNode<>(key, value);
            size++;
        }

        if (size > arr.length * LOAD_FACTOR) {
            resizeMap();
        }

    }

}
