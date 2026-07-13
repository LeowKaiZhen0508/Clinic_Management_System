/**
 * Author: Leow Kai Zhen, Liew Wai Kit, Janice Teh Li Qian
 * Date: 2025-08-29
 * Description: Implementation of a custom generic collection ADT with key-value storage.
 *              Supports basic operations like put, get, remove, size, keys, and sorting.
 */


package customizeADT;

import java.util.Comparator;

public interface CustomizeADTInterface<K, V, T> {

    // ======================
    // Queue operations
    // ======================
    void enqueue(T item);
    T dequeue();
    T peekQueue();

    // ======================
    // Stack operations
    // ======================
    void push(T item);
    T pop();
    T peekStack();

    // ======================
    // List operations
    // ======================
    void add(T item);
    void add(int index, T item);
    T get(int index);
    T remove(int index);
    int indexOf(T item);
    int lastIndexOf(T item);
    boolean contains(T item);
    void set(int index, T item);

    // ======================
    // Map operations
    // ======================
    void put(K key, V value);
    V get(K key);
    boolean containsKey(K key);
    boolean containsValue(V value);
    V remove(K key);
    K[] keys();
    V[] values();

    // ======================
    // General utility
    // ======================
    boolean isEmpty();
    int size();
    void clear();
    T peek();
    T[] toArray();
    void reverse();

    // ======================
    // Debug / display
    // ======================
    void printAll();
    String toString();

    // ======================
    // Object overrides
    // ======================
    CustomizeADT<K, V, T> clone();
    boolean equals(Object obj);

    // ======================
    // Sorting methods
    // ======================
    void sortList(Comparator<T> comparator);
    void sortQueue(Comparator<T> comparator);
    void sortMapByValue(Comparator<V> comparator);
}
