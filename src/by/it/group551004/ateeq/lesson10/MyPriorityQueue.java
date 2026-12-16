package by.it.group551004.ateeq.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    @SuppressWarnings("unchecked")
    private E[] heap = (E[]) new Object[11];
    private int size = 0;

    @SuppressWarnings("unchecked")
    private void grow() {
        int oldCap = heap.length;
        int newCap = oldCap < 64 ? oldCap + 2 : oldCap + (oldCap >> 1);
        E[] newHeap = (E[]) new Object[newCap];
        System.arraycopy(heap, 0, newHeap, 0, size);
        heap = newHeap;
    }

    @SuppressWarnings("unchecked")
    private void siftUpComparable(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        boolean done = false;
        while (k > 0 && !done) {
            int parent = (k - 1) >>> 1;
            Object e = heap[parent];
            if (key.compareTo((E) e) >= 0) {
                done = true;
            } else {
                heap[k] = (E) e;
                k = parent;
            }
        }
        heap[k] = (E) key;
    }

    @SuppressWarnings("unchecked")
    private void siftDownComparable(int k, E x) {
        Comparable<? super E> key = (Comparable<? super E>) x;
        int half = size >>> 1;
        boolean done = false;
        while (k < half && !done) {
            int child = (k << 1) + 1;
            Object c = heap[child];
            int right = child + 1;
            if (right < size && ((Comparable<? super E>) c).compareTo((E) heap[right]) > 0) {
                child = right;
                c = heap[child];
            }
            if (key.compareTo((E) c) <= 0) {
                done = true;
            } else {
                heap[k] = (E) c;
                k = child;
            }
        }
        heap[k] = (E) key;
    }

    @SuppressWarnings("unchecked")
    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDownComparable(i, heap[i]);
        }
    }

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++) {
                if (o.equals(heap[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(heap[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public E remove() {
        E x = poll();
        if (x == null) {
            throw new NoSuchElementException();
        }
        return x;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size >= heap.length) {
            grow();
        }
        siftUpComparable(size, element);
        size++;
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        E result = heap[0];
        int s = --size;
        E moved = heap[s];
        heap[s] = null;
        if (s != 0) {
            siftDownComparable(0, moved);
        }
        return result;
    }

    @Override
    public E peek() {
        if (size == 0) {
            return null;
        }
        return heap[0];
    }

    @Override
    public E element() {
        E x = peek();
        if (x == null) {
            throw new NoSuchElementException();
        }
        return x;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        if (c == this) {
            throw new IllegalArgumentException();
        }
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        boolean modified = false;
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (!c.contains(heap[readIndex])) {
                heap[writeIndex++] = heap[readIndex];
            } else {
                modified = true;
            }
        }
        for (int i = writeIndex; i < size; i++) {
            heap[i] = null;
        }
        size = writeIndex;
        if (modified) {
            heapify();
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        boolean modified = false;
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (c.contains(heap[readIndex])) {
                heap[writeIndex++] = heap[readIndex];
            } else {
                modified = true;
            }
        }
        for (int i = writeIndex; i < size; i++) {
            heap[i] = null;
        }
        size = writeIndex;
        if (modified) {
            heapify();
        }
        return modified;
    }

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i == -1) {
            return false;
        }
        int s = --size;
        if (s == i) {
            heap[i] = null;
        } else {
            E moved = heap[s];
            heap[s] = null;
            siftDownComparable(i, moved);
            if (heap[i] == moved) {
                siftUpComparable(i, moved);
            }
        }
        return true;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        Object[] res = new Object[size];
        System.arraycopy(heap, 0, res, 0, size);
        return res;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }
}
