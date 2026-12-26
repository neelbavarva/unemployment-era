package datastructures;

public interface CollectionClass<E> {
    int size();

//    E get(int index);

    void add(E element);

//    void remove(int index);

    void remove(E element);

    boolean contains(E element);

    boolean isEmpty();

    void clear();

//    void replaceAll(E oldElement, E newElement);

//    void set(int index, E element);

}
