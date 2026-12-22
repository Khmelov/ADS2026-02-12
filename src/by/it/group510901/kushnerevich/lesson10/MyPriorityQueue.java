package by.it.group510901.kushnerevich.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private static final int DEFAULT_CAPACITY = 10;
    private E[] heap;
    private int size;
    private final java.util.Comparator<? super E> cmp;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        heap = (E[]) new Object[DEFAULT_CAPACITY];
        size = 0;
        cmp = null;
    }

    @SuppressWarnings("unchecked")
    public MyPriorityQueue(java.util.Comparator<? super E> comparator) {
        heap = (E[]) new Object[DEFAULT_CAPACITY];
        size = 0;
        cmp = comparator;
    }

    // ---------- обязательные ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(heap[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override public int size() { return size; }


    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException("null не разрешён");
        ensureCapacity();
        heap[size] = element;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public E remove() {
        E e = poll();
        if (e == null) throw new NoSuchElementException("Очередь пуста");
        return e;
    }


    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(heap[i], o)) return true;
        }
        return false;
    }

    @Override public boolean offer(E element) { return add(element); }

    @Override
    public E poll() {
        if (size == 0) return null;
        E min = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) siftDown(0);
        return min;
    }

    @Override public E peek()   { return size == 0 ? null : heap[0]; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException("Очередь пуста");
        return heap[0];
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { add(e); changed = true; }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int j = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(heap[i])) heap[j++] = heap[i];
            else changed = true;
        }
        for (int i = j; i < size; i++) heap[i] = null;
        size = j;
        if (changed) heapify();
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int j = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(heap[i])) heap[j++] = heap[i];
            else changed = true;
        }
        for (int i = j; i < size; i++) heap[i] = null;
        size = j;
        if (changed) heapify();
        return changed;
    }

    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(heap[i], o)) {
                heap[i] = heap[size - 1];
                heap[size - 1] = null;
                size--;
                if (i < size) {
                    siftUp(i);
                    siftDown(i);
                }
                return true;
            }
        }
        return false;
    }

    // ---------- вспомогательные ----------

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size < heap.length) return;
        E[] bigger = (E[]) new Object[heap.length * 2];
        System.arraycopy(heap, 0, bigger, 0, size);
        heap = bigger;
    }

    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        if (cmp != null) return cmp.compare(a, b);
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (compare(heap[i], heap[parent]) >= 0) break;
            swap(i, parent);
            i = parent;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int smallest = i;
            if (left < size && compare(heap[left], heap[smallest]) < 0) smallest = left;
            if (right < size && compare(heap[right], heap[smallest]) < 0) smallest = right;
            if (smallest == i) break;
            swap(i, smallest);
            i = smallest;
        }
    }

    private void swap(int i, int j) {
        E tmp = heap[i]; heap[i] = heap[j]; heap[j] = tmp;
    }

    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) siftDown(i);
    }

    // ---------- остальное ----------

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int i = 0;
            public boolean hasNext() { return i < size; }
            public E next() {
                if (i >= size) throw new NoSuchElementException();
                return heap[i++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] r = new Object[size];
        System.arraycopy(heap, 0, r, 0, size);
        return r;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size)
            arr = (T[]) java.lang.reflect.Array.newInstance(
                    arr.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) arr[i] = (T) heap[i];
        if (arr.length > size) arr[size] = null;
        return arr;
    }
}