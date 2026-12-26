package datastructures;

import java.util.Objects;

public class ListNode<E> {
    E value;
    ListNode next;

    ListNode(E value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ListNode<?> other)) return false;
        return Objects.equals(this.value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
