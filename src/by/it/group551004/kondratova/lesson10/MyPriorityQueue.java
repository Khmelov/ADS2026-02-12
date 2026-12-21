package by.it.group551004.kondratova.lesson10;

import java.util.Queue;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyPriorityQueue<E extends Comparable<E>> implements Queue<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private E[] heap;
    private int size;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        heap = (E[]) new Comparable[DEFAULT_CAPACITY];
        size = 0;
    }

    // ==================== Вспомогательные ====================

    private int parent(int i) { return (i - 1) / 2; }
    private int leftChild(int i) { return 2 * i + 1; }
    private int rightChild(int i) { return 2 * i + 2; }

    private void swap(int i, int j) {
        E tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == heap.length) {
            E[] newHeap = (E[]) new Comparable[heap.length * 2];
            for (int i = 0; i < size; i++) newHeap[i] = heap[i];
            heap = newHeap;
        }
    }

    private void siftUp(int i) {
        while (i > 0 && heap[i].compareTo(heap[parent(i)]) < 0) {
            swap(i, parent(i));
            i = parent(i);
        }
    }

    private void siftDown(int i) {
        int smallest = i;
        int l = leftChild(i);
        int r = rightChild(i);

        if (l < size && heap[l].compareTo(heap[smallest]) < 0) smallest = l;
        if (r < size && heap[r].compareTo(heap[smallest]) < 0) smallest = r;

        if (smallest != i) {
            swap(i, smallest);
            siftDown(smallest);
        }
    }

    @SuppressWarnings("unchecked")
    private void rebuildHeap() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    // ==================== toString / size / clear ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(heap[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    // ==================== Добавление ====================

    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity();
        heap[size] = element;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    // ==================== Просмотр ====================

    @Override
    public E peek() {
        return size == 0 ? null : heap[0];
    }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException("Queue is empty");
        return heap[0];
    }

    // ==================== Удаление ====================

    @Override
    public E poll() {
        if (size == 0) return null;
        E result = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        if (size > 0) siftDown(0);
        return result;
    }

    @Override
    public E remove() {
        if (size == 0) throw new NoSuchElementException("Queue is empty");
        return poll();
    }

    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) {
                heap[i] = heap[size - 1];
                heap[size - 1] = null;
                size--;
                if (i < size) {
                    siftDown(i);
                    siftUp(i);
                }
                return true;
            }
        }
        return false;
    }

    // ==================== Поиск ====================

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) return true;
        }
        return false;
    }

    // ==================== Массовые операции ====================

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        @SuppressWarnings("unchecked")
        E[] newHeap = (E[]) new Comparable[heap.length];
        int newSize = 0;

        // Оставляем только те, которых НЕТ в c
        for (int i = 0; i < size; i++) {
            if (!c.contains(heap[i])) {
                newHeap[newSize++] = heap[i];
            }
        }

        boolean changed = (newSize != size);

        for (int i = 0; i < size; i++) heap[i] = null;

        heap = newHeap;
        size = newSize;

        rebuildHeap();

        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        @SuppressWarnings("unchecked")
        E[] newHeap = (E[]) new Comparable[heap.length];
        int newSize = 0;

        // Оставляем только те, что есть в c
        for (int i = 0; i < size; i++) {
            if (c.contains(heap[i])) {
                newHeap[newSize++] = heap[i];
            }
        }

        boolean changed = (newSize != size);

        for (int i = 0; i < size; i++) heap[i] = null;

        heap = newHeap;
        size = newSize;

        rebuildHeap();

        return changed;
    }

    // ==================== Заглушки ====================

    @Override
    public Iterator<E> iterator() { return null; }

    @Override
    public Object[] toArray() { return new Object[0]; }

    @Override
    public <T> T[] toArray(T[] a) { return a; }
}