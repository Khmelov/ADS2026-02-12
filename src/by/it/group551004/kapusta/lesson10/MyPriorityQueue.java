package by.it.group551004.kapusta.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private E[] queue;
    private int size;

    public MyPriorityQueue() {
        queue = (E[]) new Object[11];
    }



    private void requireNonNull(E e) {
        if (e == null) throw new NullPointerException();
    }

    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private void ensureCapacity(int needed) {
        if (needed <= queue.length) return;
        int newCap = queue.length * 2;
        if (newCap < needed) newCap = needed;

        @SuppressWarnings("unchecked")
        E[] newArr = (E[]) new Object[newCap];
        for (int i = 0; i < size; i++) newArr[i] = queue[i];
        queue = newArr;
    }

    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) >>> 1;
            E e = queue[parent];
            if (compare(x, e) >= 0) break;
            queue[k] = e;
            k = parent;
        }
        queue[k] = x;
    }

    private void siftDown(int k, E x) {
        int half = size >>> 1; // узлы ниже half - листья
        while (k < half) {
            int child = (k << 1) + 1;
            E c = queue[child];
            int right = child + 1;
            if (right < size && compare(queue[right], c) < 0) {
                child = right;
                c = queue[child];
            }
            if (compare(x, c) <= 0) break;
            queue[k] = c;
            k = child;
        }
        queue[k] = x;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            E x = queue[i];
            siftDown(i, x);
        }
    }

    private int indexOf(Object o) {
        if (o == null) return -1;
        for (int i = 0; i < size; i++) {
            if (o.equals(queue[i])) return i;
        }
        return -1;
    }

    private void removeAt(int i) {
        int s = --size;
        if (s == i) {
            queue[i] = null;
            return;
        }
        E moved = queue[s];
        queue[s] = null;
        queue[i] = moved;

        siftDown(i, moved);
        if (queue[i] == moved) {
            siftUp(i, moved);
        }
    }

    private boolean bulkRemove(Collection<?> c, boolean complement) {
        int w = 0;
        for (int r = 0; r < size; r++) {
            E e = queue[r];
            if (c.contains(e) == complement) {
                queue[w++] = e;
            }
        }
        if (w == size) return false;

        for (int i = w; i < size; i++) queue[i] = null;
        size = w;
        heapify();
        return true;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) queue[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public E remove() {
        E x = poll();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean offer(E e) {
        requireNonNull(e);
        ensureCapacity(size + 1);
        int i = size;
        size = i + 1;
        if (i == 0) queue[0] = e;
        else siftUp(i, e);
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        E result = queue[0];
        int s = --size;
        E x = queue[s];
        queue[s] = null;
        if (s != 0) siftDown(0, x);
        return result;
    }

    @Override
    public E peek() {
        return (size == 0) ? null : queue[0];
    }

    @Override
    public E element() {
        E x = peek();
        if (x == null) throw new NoSuchElementException();
        return x;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { offer(e); changed = true; }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        return bulkRemove(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        return bulkRemove(c, true);
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(String.valueOf(queue[i]));
        }
        sb.append(']');
        return sb.toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int i = 0;
            @Override public boolean hasNext() { return i < size; }
            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return queue[i++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        for (int i = 0; i < size; i++) a[i] = queue[i];
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            @SuppressWarnings("unchecked")
            T[] b = (T[]) new Object[size];
            a = b;
        }
        for (int i = 0; i < size; i++) a[i] = (T) queue[i];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0) return false;
        removeAt(i);
        return true;
    }
}