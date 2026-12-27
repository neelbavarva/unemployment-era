package datastructures;

public interface CollectionClass<E> {
    int size();

    void add(E element);

    void remove(E element);

    boolean contains(E element);

    boolean isEmpty();

    void clear();

}
