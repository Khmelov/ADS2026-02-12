package by.it.group551002.sikorski.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

/**
 * Очередь с приоритетом на основе двоичной кучи в массиве.
 */
public class MyPriorityQueue<E> implements Queue<E> {

    private Object[] heap = new Object[11];
    private int size = 0;

    private void grow() {
        int newCapacity = heap.length < 64
                ? (heap.length << 1) + 2
                : heap.length + (heap.length >> 1);
        Object[] copy = new Object[newCapacity];
        for (int i = 0; i < size; i++)
            copy[i] = heap[i];
        heap = copy;
    }
//рост
    private void siftUp(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            Object e = heap[parent];
            if (key.compareTo((E) e) >= 0)
                break;
            heap[k] = e;
            k = parent;
        }
        heap[k] = key;
    }

    private void siftDown(int k, E x, int n) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        int half = n >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            Object c = heap[child];
            int right = child + 1;
            if (right < n && ((Comparable<? super E>) c).compareTo((E) heap[right]) > 0)
                c = heap[child = right];
            if (key.compareTo((E) c) <= 0)
                break;
            heap[k] = c;
            k = child;
        }
        heap[k] = key;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--)
            siftDown(i, (E) heap[i], size);
    }

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++)
                if (o.equals(heap[i]))
                    return i;
        }
        return -1;
    }

    private E removeAt(int i) {
        int s = --size;
        if (s == i) {
            heap[i] = null;
        } else {
            E moved = (E) heap[s];
            heap[s] = null;
            siftDown(i, moved, size);
            if (heap[i] == moved) {
                siftUp(i, moved);
                if (heap[i] != moved)
                    return moved;
            }
        }
        return null;
    }

    private boolean bulkRemove(java.util.function.Predicate<? super E> filter) {
        final int end = size;
        int i;
        for (i = 0; i < end && !filter.test((E) heap[i]); i++)
            ;
        if (i >= end)
            return false;
        final int beg = i;
        final boolean[] deathRow = new boolean[end - beg];
        deathRow[0] = true;
        for (i = beg + 1; i < end; i++)
            if (filter.test((E) heap[i]))
                deathRow[i - beg] = true;
        int write = beg;
        for (i = beg; i < end; i++)
            if (!deathRow[i - beg])
                heap[write++] = heap[i];
        for (i = write; i < end; i++)
            heap[i] = null;
        size = write;
        heapify();
        return true;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0)
                out.append(", ");
            out.append(heap[i]);
        }
        return out.append("]").toString();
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
        for (int i = 0; i < size; i++)
            heap[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        if (e == null)
            throw new NullPointerException();
        if (size >= heap.length)
            grow();
        siftUp(size, e);
        size++;
        return true;
    }

    @Override
    public E remove() {
        E result = poll();
        if (result == null)
            throw new NoSuchElementException();
        return result;
    }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0)
            return false;
        removeAt(i);
        return true;
    }
// извлечение
    @Override
    public E poll() {
        final Object[] es = heap;
        final E result = (E) es[0];
        if (result != null) {
            final int n = --size;
            final E x = (E) es[n];
            es[n] = null;
            if (n > 0)
                siftDown(0, x, n);
        }
        return result;
    }

    @Override
    public E element() {
        E result = peek();
        if (result == null)
            throw new NoSuchElementException();
        return result;
    }

    @Override
    public E peek() {
        return (E) heap[0];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o))
                return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null)
            throw new NullPointerException();
        if (c == this)
            throw new IllegalArgumentException();
        boolean modified = false;
        for (E e : c)
            if (add(e))
                modified = true;
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return bulkRemove(e -> c.contains(e));
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return bulkRemove(e -> !c.contains(e));
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++)
            result[i] = heap[i];
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        for (int i = 0; i < size; i++)
            a[i] = (T) heap[i];
        if (a.length > size)
            a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;
            private int lastRet = -1;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (cursor >= size)
                    throw new NoSuchElementException();
                lastRet = cursor;
                return (E) heap[cursor++];
            }

            @Override
            public void remove() {
                if (lastRet < 0)
                    throw new IllegalStateException();
                removeAt(lastRet);
                cursor = lastRet;
                lastRet = -1;
            }
        };
    }
}
