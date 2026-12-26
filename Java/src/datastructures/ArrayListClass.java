package datastructures;

import java.util.Objects;

public class ArrayListClass<T> {
    private int index;
    private T[] arr;
    private static final double LOAD_FACTOR = 1.5;

    public ArrayListClass() {
        this(10);
    }

    @SuppressWarnings("unchecked")
    public ArrayListClass(int size) {
        if (size >= 0) {
            this.arr = (T[]) new Object[size];
            this.index = 0;
        } else {
            throw new IllegalArgumentException();
        }
    }

    private boolean isIndexValid(int index) {
        return 0 <= index && index < this.index;
    }

    public T get(int index) {
        if (isIndexValid(index)) {
            return arr[index];
        } else {
            throw new IndexOutOfBoundsException("Checked");
        }
    }

    public int size() {
        return index;
    }

    public void add(T element) {
        if (index < arr.length) {
            arr[index++] = element;
        } else {
            int newCapacity = (int) (arr.length * LOAD_FACTOR);
            resize(Math.max(newCapacity, 10));
            arr[index++] = element;
        }
    }

    public void remove(T element) {
        for (int i = 0; i < index; i++) {
            if (Objects.equals(element, arr[i])) {
                remove(i--);
            }
        }
    }

    public void set(int index, T element) {
        if (isIndexValid(index)) {
            arr[index] = element;
        } else {
            throw new IndexOutOfBoundsException();
        }
    }

    public void replaceAll(T oldElement, T newElement) {
        for (int i = 0; i < index; i++) {
            if (Objects.equals(oldElement, arr[i])) {
                arr[i] = newElement;
            }
        }
    }

    public void remove(int index) {
        if (!isIndexValid(index)) {
            throw new IndexOutOfBoundsException("Checked");
        }

        int toMove = this.index - index - 1;
        System.arraycopy(arr, index + 1, arr, index, toMove);
        arr[--this.index] = null;
        int newCapacity = (int) ((double) arr.length / LOAD_FACTOR);
        if (this.index < newCapacity) {
            resize(Math.max(newCapacity, 10));
        }
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        T[] bigger = (T[]) new Object[newCapacity];
        System.arraycopy(arr, 0, bigger, 0, index);
        arr = bigger;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < index; i++) {
            sb.append(arr[i]);
            sb.append(" ");
        }
        return sb.toString();
    }

    public boolean isEmpty() {
        return index == 0;
    }

    public boolean contains(T element) {
        return indexOf(element) != -1;
    }

    public int indexOf(T element) {
        for (int i = 0; i < index; i++) {
            if (Objects.equals(element, arr[i])) {
                return i;
            }
        }
        return -1;
    }
}
