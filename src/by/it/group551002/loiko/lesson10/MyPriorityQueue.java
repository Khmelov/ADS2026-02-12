package by.it.group551002.loiko.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

@SuppressWarnings("unchecked")
public class MyPriorityQueue<E> implements Queue<E> {

    private E[] heap;
    private int size;
    private final java.util.Comparator<? super E> comparator;

    public MyPriorityQueue() {
        this(null);
    }

    public MyPriorityQueue(java.util.Comparator<? super E> comparator) {
        this.heap = (E[]) new Object[11];
        this.size = 0;
        this.comparator = comparator;
    }

    private int compare(E a, E b) {
        if (comparator != null) return comparator.compare(a, b);
        return ((Comparable<? super E>) a).compareTo(b);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    private void grow() {
        if (size == heap.length) {
            E[] n = (E[]) new Object[heap.length + (heap.length >> 1) + 1];
            System.arraycopy(heap, 0, n, 0, size);
            heap = n;
        }
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) >>> 1;
            if (compare(heap[i], heap[p]) >= 0) break;
            E t = heap[i]; heap[i] = heap[p]; heap[p] = t;
            i = p;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int l = i * 2 + 1;
            int r = l + 1;
            int smallest = i;
            if (l < size && compare(heap[l], heap[smallest]) < 0) smallest = l;
            if (r < size && compare(heap[r], heap[smallest]) < 0) smallest = r;
            if (smallest == i) break;
            E t = heap[i]; heap[i] = heap[smallest]; heap[smallest] = t;
            i = smallest;
        }
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        if (e == null) throw new NullPointerException();
        grow();
        heap[size] = e;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public E peek() { return size == 0 ? null : heap[0]; }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return heap[0];
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        E r = heap[0];
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        if (size > 0) siftDown(0);
        return r;
    }

    @Override
    public E remove() {
        if (size == 0) throw new NoSuchElementException();
        return poll();
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexOf(o);
        if (idx < 0) return false;
        size--;
        heap[idx] = heap[size];
        heap[size] = null;
        if (idx < size) {
            siftDown(idx);
            siftUp(idx);
        }
        return true;
    }

    private int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) return i;
        }
        return -1;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { offer(e); changed = true; }
        return changed;
    }

    // O(n) с сохранением структуры кучи (heapify)
    private void rebuild(E[] kept, int count) {
        heap = kept;
        size = count;
        for (int i = (size >>> 1) - 1; i >= 0; i--) siftDown(i);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (size == 0) return false;
        E[] kept = (E[]) new Object[heap.length];
        int count = 0;
        boolean changed = false;
        for (int i = 0; i < size; i++) {
            if (!c.contains(heap[i])) {
                kept[count++] = heap[i];
            } else {
                changed = true;
            }
        }
        if (changed) rebuild(kept, count);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (size == 0) return false;
        E[] kept = (E[]) new Object[heap.length];
        int count = 0;
        boolean changed = false;
        for (int i = 0; i < size; i++) {
            if (c.contains(heap[i])) {
                kept[count++] = heap[i];
            } else {
                changed = true;
            }
        }
        if (changed) rebuild(kept, count);
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        System.arraycopy(heap, 0, arr, 0, size);
        return arr;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        System.arraycopy(heap, 0, a, 0, size);
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int idx = 0;
            @Override public boolean hasNext() { return idx < size; }
            @Override public E next() {
                if (idx >= size) throw new NoSuchElementException();
                return heap[idx++];
            }
        };
    }
}