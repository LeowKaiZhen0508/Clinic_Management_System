/**
 * Author: Leow Kai Zhen, Liew Wai Kit, Janice Teh Li Qian
 * Date: 2025-08-29
 * Description: Implementation of a custom generic collection ADT with key-value storage.
 *              Supports basic operations like put, get, remove, size, keys, and sorting.
 */

package customizeADT;

import customizeADT.CustomizeADTInterface;
import java.util.Comparator;
import java.util.Objects;
import java.io.Serializable;

public class CustomizeADT<K, V, T> implements CustomizeADTInterface<K, V, T>  {

    private class Node {
        T data;
        Node next;
        Node(T data) { this.data = data; }
    }

    // Inside CustomizeADT class
    private class MapEntry {
        private K key;
        private V value;

        public MapEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }

        public V getValue() {
            return value;
        }

        public void setValue(V value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    
    @SuppressWarnings("unchecked")
    public CustomizeADT() {
        queueArray = (T[]) new Object[100];
        mapEntries = (MapEntry[]) new CustomizeADT.MapEntry[100];
        head = tail = null;
        size = 0;
        queueSize = 0;
        front = 0;
        rear = -1;
        mapSize = 0;
    }
    
    private T[] queueArray;
    private int front = 0;
    private int rear = -1;
    private int queueSize = 0;

    private Node head, tail;
    private int size;
    private MapEntry[] mapEntries;
    private int mapSize;

    // ======================
    // Queue operations
    // ======================
    @Override
    public void enqueue(T item) {
        if (queueSize == queueArray.length) {
            growQueueArray();
        }
        rear = (rear + 1) % queueArray.length;
        queueArray[rear] = item;
        queueSize++;
        size++;  // maintain overall ADT size
    }

    @SuppressWarnings("unchecked")
    private void growQueueArray() {
        T[] bigger = (T[]) new Object[queueArray.length * 2];
        for (int i = 0; i < queueSize; i++) {
            bigger[i] = queueArray[(front + i) % queueArray.length];
        }
        queueArray = bigger;
        front = 0;
        rear = queueSize - 1;
    }


    @Override
    public T dequeue() {
        if (queueSize == 0) return null;
        T item = queueArray[front];
        queueArray[front] = null;
        front = (front + 1) % queueArray.length;
        queueSize--;
        size--;  // maintain overall ADT size
        return item;
    }


    @Override
    public T peekQueue() {
        return queueSize == 0 ? null : queueArray[front];
    }


    // ======================
    // Stack operations
    // ======================
    @Override
    public void push(T item) {
        Node newNode = new Node(item);
        newNode.next = head;
        head = newNode;
        if (tail == null) tail = head;
        size++;
    }

    @Override
    public T pop() {
        if (head == null) return null;
        T data = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return data;
    }

    @Override
    public T peekStack() {
        return head == null ? null : head.data;
    }

    // ======================
    // List operations
    // ======================
    @Override
    public void add(T item) {
        Node newNode = new Node(item);
        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    @Override
    public void add(int index, T item) {
        if (index < 0 || index > size) return;
        Node newNode = new Node(item);
        if (index == 0) {
            newNode.next = head;
            head = newNode;
            if (tail == null) tail = head;
        } else {
            Node current = head;
            for (int i = 0; i < index - 1; i++) current = current.next;
            newNode.next = current.next;
            current.next = newNode;
            if (newNode.next == null) tail = newNode;
        }
        size++;
    }

    @Override
    public T get(int index) {
        if (index < 0 || index >= size) return null;
        Node current = head;
        for (int i = 0; i < index; i++) current = current.next;
        return current.data;
    }

    @Override
    public T remove(int index) {
        if (index < 0 || index >= size) return null;
        T removed;
        if (index == 0) {
            removed = head.data;
            head = head.next;
            if (head == null) tail = null;
        } else {
            Node current = head;
            for (int i = 0; i < index - 1; i++) current = current.next;
            removed = current.next.data;
            current.next = current.next.next;
            if (current.next == null) tail = current;
        }
        size--;
        return removed;
    }

    @Override
    public int indexOf(T item) {
        Node current = head;
        for (int i = 0; current != null; i++, current = current.next)
            if (Objects.equals(current.data, item)) return i;
        return -1;
    }

    @Override
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    @Override
    public void set(int index, T item) {
        if (index < 0 || index >= size) return;
        Node current = head;
        for (int i = 0; i < index; i++) current = current.next;
        current.data = item;
    }

    @Override
    public int lastIndexOf(T item) {
        int lastIndex = -1;
        Node current = head;
        for (int i = 0; current != null; i++, current = current.next)
            if (Objects.equals(current.data, item)) lastIndex = i;
        return lastIndex;
    }

    // ======================
    // Map operations
    // ======================
    @Override
    public void put(K key, V value) {
        for (int i = 0; i < mapSize; i++) {
            if (mapEntries[i].getKey().equals(key)) {
                mapEntries[i].setValue(value);
                return; // Existing key — no need to increase size
            }
        }
        if (mapSize == mapEntries.length) {
            growMapEntries();
        }
        mapEntries[mapSize++] = new MapEntry(key, value);
        size++;
    }

    @SuppressWarnings("unchecked")
    private void growMapEntries() {
        MapEntry[] bigger = (MapEntry[]) new CustomizeADT.MapEntry[mapEntries.length * 2];
        System.arraycopy(mapEntries, 0, bigger, 0, mapSize);
        mapEntries = bigger;
    }

    @Override
    public V get(K key) {
        for (int i = 0; i < mapSize; i++)
            if (mapEntries[i].key.equals(key)) return mapEntries[i].value;
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        for (int i = 0; i < mapSize; i++)
            if (mapEntries[i].key.equals(key)) return true;
        return false;
    }

    @Override
    public boolean containsValue(V value) {
        for (int i = 0; i < mapSize; i++)
            if (Objects.equals(mapEntries[i].value, value)) return true;
        return false;
    }

    @Override
    public V remove(K key) {
        for (int i = 0; i < mapSize; i++) {
            if (mapEntries[i].getKey().equals(key)) {
                V removedValue = mapEntries[i].getValue();
                // Shift remaining entries
                for (int j = i; j < mapSize - 1; j++) {
                    mapEntries[j] = mapEntries[j + 1];
                }
                mapEntries[--mapSize] = null;
                size--; // ✅ Key was removed — decrease size
                return removedValue;
            }
        }
        return null; // Key not found — nothing to remove
    }

    // NOTE: due to Java generic-array erasure, the returned array's real runtime
    // type is Object[], not K[]. Assign the result to Object[], never to K[]
    // (e.g. String[]) or a ClassCastException will occur at the assignment.
    @SuppressWarnings("unchecked")
    @Override
    public K[] keys() {
        Object[] result = new Object[mapSize];
        for (int i = 0; i < mapSize; i++) result[i] = mapEntries[i].getKey();
        return (K[]) result; // Safe cast
    }

    @SuppressWarnings("unchecked")
    @Override
    public V[] values() {
        Object[] result = new Object[mapSize];
        for (int i = 0; i < mapSize; i++) result[i] = mapEntries[i].getValue();
        return (V[]) result;
    }

    // ======================
    // Common utility
    // ======================
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        head = tail = null;
        size = 0;
        front = 0;
        rear = -1;
        queueSize = 0;
        mapSize = 0;
        for (int i = 0; i < queueArray.length; i++) queueArray[i] = null;
        for (int i = 0; i < mapEntries.length; i++) mapEntries[i] = null;
    }

    // ======================
    // Optional general methods
    // ======================
    @Override
    public T peek() {
        // This ADT is shared by queue, stack, and list usage; fall back
        // to whichever underlying structure actually holds data.
        if (queueSize != 0) return peekQueue();
        return peekStack();
    }

    @Override
    @SuppressWarnings("unchecked")
    public T[] toArray() {
        if (size == 0) {
            return (T[]) new Object[0];
        }

        T[] arr = (T[]) new Object[size];
        int index = 0;

        // If using linked list
        Node current = head;
        while (current != null) {
            arr[index++] = current.data;
            current = current.next;
        }

        // If using queue
        for (int i = 0; i < queueSize; i++) {
            int pos = (front + i) % queueArray.length;
            if (queueArray[pos] != null) {
                arr[index++] = queueArray[pos];
            }
        }

        // If using map
        for (int i = 0; i < mapSize; i++) {
            if (mapEntries[i] != null && mapEntries[i].getValue() != null) {
                arr[index++] = (T) mapEntries[i].getValue();
            }
        }

        return arr;
    }



    @Override
    public void reverse() {
        Node prev = null, current = head;
        tail = head;
        while (current != null) {
            Node next = current.next;
            current.next = prev;
            prev = current;
            current = next;
        }
        head = prev;
    }

    // ======================
    // Debugging and representation
    // ======================
    @Override
    public void printAll() {
        Node current = head;
        while (current != null) {
            System.out.print(current.data + " -> ");
            current = current.next;
        }
        System.out.println("null");
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) sb.append(", ");
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }

    // ======================
    // Object methods
    // ======================
    @SuppressWarnings("unchecked")
    @Override
    public CustomizeADT<K, V, T> clone() {
        CustomizeADT<K, V, T> copy = new CustomizeADT<>();

        Node current = head;
        while (current != null) {
            copy.add(current.data); // reuses your add(T) method
            current = current.next;
        }

        for (int i = 0; i < mapSize; i++) {
            copy.put((K) mapEntries[i].getKey(), (V) mapEntries[i].getValue());
        }

        for (int i = 0; i < queueSize; i++) {
            int index = (front + i) % queueArray.length;
            copy.enqueue(queueArray[index]);
        }

        return copy;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean equals(Object obj) {
        if (!(obj instanceof CustomizeADT)) return false;
        CustomizeADT<K, V, T> other = (CustomizeADT<K, V, T>) obj;
        if (this.size != other.size || this.mapSize != other.mapSize || this.queueSize != other.queueSize) {
            return false;
        }
        Node curr1 = this.head, curr2 = other.head;
        while (curr1 != null && curr2 != null) {
            if (!Objects.equals(curr1.data, curr2.data)) return false;
            curr1 = curr1.next;
            curr2 = curr2.next;
        }
        if (curr1 != null || curr2 != null) return false;
        for (int i = 0; i < mapSize; i++) {
            V val1 = mapEntries[i].value;
            V val2 = other.get(mapEntries[i].key);
            if (!Objects.equals(val1, val2)) return false;
        }
        for (int i = 0; i < queueSize; i++) {
            T val1 = this.queueArray[(this.front + i) % this.queueArray.length];
            T val2 = other.queueArray[(other.front + i) % other.queueArray.length];
            if (!Objects.equals(val1, val2)) return false;
        }
        return true;
    }

    // Required alongside equals(): must be consistent with the fields equals() compares.
    @Override
    public int hashCode() {
        int result = Objects.hash(size, mapSize, queueSize);
        for (Node current = head; current != null; current = current.next) {
            result = 31 * result + Objects.hashCode(current.data);
        }
        for (int i = 0; i < mapSize; i++) {
            result = 31 * result + Objects.hashCode(mapEntries[i].key) + Objects.hashCode(mapEntries[i].value);
        }
        for (int i = 0; i < queueSize; i++) {
            result = 31 * result + Objects.hashCode(queueArray[(front + i) % queueArray.length]);
        }
        return result;
    }
    
    // Public method to sort the linked list part
    @Override
    public void sortList(Comparator<T> comparator) {
        head = mergeSortList(head, comparator);

        // Update tail
        tail = head;
        if (tail != null) {
            while (tail.next != null) tail = tail.next;
        }
    }

    // Recursive merge sort for linked list
    private Node mergeSortList(Node node, Comparator<T> cmp) {
        if (node == null || node.next == null) return node;

        Node middle = getMiddle(node);
        Node nextOfMiddle = middle.next;
        middle.next = null;

        Node left = mergeSortList(node, cmp);
        Node right = mergeSortList(nextOfMiddle, cmp);

        return mergeList(left, right, cmp);
    }

    // Merge two sorted linked lists
    private Node mergeList(Node a, Node b, Comparator<T> cmp) {
        if (a == null) return b;
        if (b == null) return a;

        Node result;
        if (cmp.compare(a.data, b.data) <= 0) {
            result = a;
            result.next = mergeList(a.next, b, cmp);
        } else {
            result = b;
            result.next = mergeList(a, b.next, cmp);
        }
        return result;
    }

    // Find middle node of linked list
    private Node getMiddle(Node node) {
        if (node == null) return node;
        Node slow = node, fast = node.next;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }
    
    @Override
    public void sortQueue(Comparator<T> comparator) {
        if (queueSize <= 1) return;

        // Copy elements to temporary array
        T[] temp = (T[]) new Object[queueSize];
        for (int i = 0; i < queueSize; i++) {
            int pos = (front + i) % queueArray.length;
            temp[i] = queueArray[pos];
        }

        // Sort temporary array
        mergeSortArray(temp, 0, temp.length - 1, comparator);

        // Copy back to queueArray
        for (int i = 0; i < queueSize; i++) {
            int pos = (front + i) % queueArray.length;
            queueArray[pos] = temp[i];
        }
    }

    // Merge sort for array
    private void mergeSortArray(T[] arr, int left, int right, Comparator<T> cmp) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortArray(arr, left, mid, cmp);
        mergeSortArray(arr, mid + 1, right, cmp);
        mergeArray(arr, left, mid, right, cmp);
    }

    // Merge two subarrays
    private void mergeArray(T[] arr, int left, int mid, int right, Comparator<T> cmp) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        T[] L = (T[]) new Object[n1];
        T[] R = (T[]) new Object[n2];

        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (cmp.compare(L[i], R[j]) <= 0) arr[k++] = L[i++];
            else arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
    
    @Override
    public void sortMapByValue(Comparator<V> comparator) {
        if (mapSize <= 1) return;
        mergeSortMap(mapEntries, 0, mapSize - 1, comparator);
    }

    // Merge sort for MapEntry array
    private void mergeSortMap(MapEntry[] arr, int left, int right, Comparator<V> cmp) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortMap(arr, left, mid, cmp);
        mergeSortMap(arr, mid + 1, right, cmp);
        mergeMap(arr, left, mid, right, cmp);
    }

    // Merge two subarrays of MapEntry
    private void mergeMap(MapEntry[] arr, int left, int mid, int right, Comparator<V> cmp) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        @SuppressWarnings("unchecked")
        MapEntry[] L = (MapEntry[]) new CustomizeADT.MapEntry[n1];
        @SuppressWarnings("unchecked")
        MapEntry[] R = (MapEntry[]) new CustomizeADT.MapEntry[n2];


        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (cmp.compare(L[i].getValue(), R[j].getValue()) <= 0) arr[k++] = L[i++];
            else arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
    
}
