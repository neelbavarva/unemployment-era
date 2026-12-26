package datastructures;

public interface ListClass<E> extends CollectionClass<E> {
    E get(int index);

    void remove(int index);

    void replaceAll(E oldElement, E newElement);

    void set(int index, E element);
}
