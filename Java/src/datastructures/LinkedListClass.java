package datastructures;

import java.util.Objects;

public class LinkedListClass<E> implements ListClass<E> {
    private ListNode head;
    private int size;

    public LinkedListClass() {
        head = null;
    }

    private boolean isIndexValid(int index) {
        return !(index < 0 || index >= size);
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        if (!isIndexValid(index)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        ListNode curr = head;
        while (curr != null && index-- > 0) {
            curr = curr.next;
        }
        return Objects.nonNull(curr) ? (E) curr.value : null;
    }

    @Override
    public void remove(int index) {
        if (!isIndexValid(index)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        ListNode curr = head;
        ListNode prev = null;
        size--;
        while (curr != null && index-- > 0) {
            prev = curr;
            curr = curr.next;
        }

        if (Objects.nonNull(prev)) {
            prev.next = curr.next;
        } else {
            head = head.next;
        }

    }

    @Override
    public void replaceAll(E oldElement, E newElement) {
        ListNode curr = head;
        while (curr != null) {
            if (Objects.equals(oldElement, curr.value)) {
                curr.value = newElement;
            }
            curr = curr.next;
        }
    }

    @Override
    public void set(int index, E element) {
        if (!isIndexValid(index)) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        ListNode curr = head;
        while (curr != null && index-- > 0) {
            curr = curr.next;
        }

        if (Objects.nonNull(curr)) {
            curr.value = element;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void add(E element) {
        size++;
        ListNode curr = head;
        ListNode prev = null;
        while (Objects.nonNull(curr)) {
            prev = curr;
            curr = curr.next;
        }

        if (Objects.nonNull(prev)) {
            prev.next = new ListNode(element);
        } else {
            head = new ListNode(element);
        }
    }

    @Override
    public void remove(E element) {
        ListNode curr = head;
        ListNode prev = null;
        while (curr != null && !Objects.equals(curr.value, element)) {
            prev = curr;
            curr = curr.next;
        }

        if (Objects.nonNull(curr)) {
            if (Objects.nonNull(prev)) {
                prev.next = curr.next;
            } else {
                head = head.next;
            }
            size--;
        }
    }

    @Override
    public boolean contains(E element) {
        ListNode curr = head;
        while (Objects.nonNull(curr)) {
            if (Objects.equals(element, curr.value)) {
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return Objects.isNull(head);
    }

    @Override
    public void clear() {
        head = null;
        size = 0;
    }
}
