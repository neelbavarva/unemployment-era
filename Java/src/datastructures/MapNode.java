package datastructures;

import java.util.Objects;

public class MapNode<K, V> {
    K key;
    V value;
    MapNode next;

    MapNode(K key, V value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof MapNode<?, ?> other)) return false;
        return Objects.equals(this.key, other.key) && Objects.equals(this.value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(key);
    }
}
