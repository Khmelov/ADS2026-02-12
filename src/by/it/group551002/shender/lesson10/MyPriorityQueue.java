package by.it.group551002.shender.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {
    private E[] queue;
    private int size = 0;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        queue = (E[]) new Object[11];
    }

    @SuppressWarnings("unchecked")
    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, queue[i]);
        }
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) queue[i] = null;
        size = 0;
    }

    @Override
    public boolean offer(E e) {
        if (e == null) throw new NullPointerException();
        if (size >= queue.length) grow();
        int i = size;
        size = i + 1;
        if (i == 0) queue[0] = e;
        else siftUp(i, e);
        return true;
    }

    @Override
    public boolean add(E e) { return offer(e); }

    @Override
    public E peek() { return (size == 0) ? null : queue[0]; }

    @Override
    public E element() {
        E x = peek();
        if (x != null) return x; else throw new NoSuchElementException();
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        int s = --size;
        E result = queue[0];
        E x = queue[s];
        queue[s] = null;
        if (s != 0) siftDown(0, x);
        return result;
    }

    @Override
    public E remove() {
        E x = poll();
        if (x != null) return x;
        throw new NoSuchElementException();
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++)
                if (o.equals(queue[i])) return i;
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private void siftUp(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            E e = queue[parent];
            if (key.compareTo(e) >= 0) break;
            queue[k] = e;
            k = parent;
        }
        queue[k] = x;
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        int half = size >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            E c = queue[child];
            int right = child + 1;
            if (right < size && ((Comparable<? super E>) c).compareTo(queue[right]) > 0)
                c = queue[child = right];
            if (key.compareTo(c) <= 0) break;
            queue[k] = c;
            k = child;
        }
        queue[k] = x;
    }

    private void grow() {
        @SuppressWarnings("unchecked")
        E[] newQ = (E[]) new Object[queue.length * 2];
        System.arraycopy(queue, 0, newQ, 0, size);
        queue = newQ;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) if (!contains(e)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) if (add(e)) modified = true;
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (!c.contains(queue[i])) {
                queue[newSize++] = queue[i];
            }
        }
        if (newSize != size) {
            for (int i = newSize; i < size; i++) queue[i] = null; // Очищаем хвост
            size = newSize;
            heapify();
            return true;
        }
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(queue[i])) {
                queue[newSize++] = queue[i];
            }
        }
        if (newSize != size) {
            for (int i = newSize; i < size; i++) queue[i] = null; // Очищаем хвост
            size = newSize;
            heapify();
            return true;
        }
        return false;
    }

    private void removeAt(int i) {
        int s = --size;
        if (s == i) queue[i] = null;
        else {
            E moved = queue[s];
            queue[s] = null;
            siftDown(i, moved);
            if (queue[i] == moved) {
                siftUp(i, moved);
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(queue[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
    @Override public boolean remove(Object o) {
        int i = indexOf(o);
        if (i == -1) return false;
        removeAt(i);
        return true;
    }
}