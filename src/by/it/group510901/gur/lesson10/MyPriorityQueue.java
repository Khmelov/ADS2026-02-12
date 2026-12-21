package by.it.group510901.gur.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private Object[] heap = new Object[10];
    private int size = 0;

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }


    private int compare(Object a, Object b) {
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > heap.length) {
            int newCapacity = heap.length * 2 + 1;
            if (newCapacity < minCapacity) newCapacity = minCapacity;
            Object[] newHeap = new Object[newCapacity];
            for (int i = 0; i < size; i++) newHeap[i] = heap[i];
            heap = newHeap;
        }
    }


    private void siftUp(int k, Object key) {
        while (k > 0) {
            int parent = (k - 1) / 2;
            Object e = heap[parent];
            if (compare(key, e) >= 0) break;
            heap[k] = e;
            k = parent;
        }
        heap[k] = key;
    }

    private void siftDown(int k, Object key) {
        int half = size / 2;
        while (k < half) {
            int child = 2 * k + 1;
            Object c = heap[child];
            int right = child + 1;
            if (right < size && compare(c, heap[right]) > 0) {
                c = heap[child = right];
            }
            if (compare(key, c) <= 0) break;
            heap[k] = c;
            k = child;
        }
        heap[k] = key;
    }


    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    private int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (eq(heap[i], o)) return i;
        }
        return -1;
    }

    private E removeAt(int i) {
        E oldValue = (E) heap[i];
        int s = --size;
        if (s == i) {
            heap[i] = null;
        } else {
            Object moved = heap[s];
            heap[s] = null;
            siftDown(i, moved);
            if (heap[i] == moved) {
                siftUp(i, moved);
            }
        }
        return oldValue;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) return "[]";
        String result = "[";
        for (int i = 0; i < size; i++) {
            result += heap[i];
            if (i < size - 1) result += ", ";
        }
        return result + "]";
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public E remove() {
        if (size == 0) throw new IndexOutOfBoundsException("Queue is empty");
        return removeAt(0);
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean offer(E element) {
        ensureCapacity(size + 1);
        siftUp(size, element);
        size++;
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        return removeAt(0);
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        if (size == 0) return null;
        return (E) heap[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E element() {
        if (size == 0) throw new IndexOutOfBoundsException("Queue is empty");
        return (E) heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            offer(e);
            modified = true;
        }
        return modified;
    }

    // compaction + heapify, как в JDK
    @Override
    public boolean removeAll(Collection<?> c) {
        int w = 0;
        for (int r = 0; r < size; r++) {
            if (!c.contains(heap[r])) {
                heap[w++] = heap[r];
            }
        }
        if (w == size) return false;
        for (int i = w; i < size; i++) heap[i] = null;
        size = w;
        heapify();
        return true;
    }

    // compaction + heapify, как в JDK
    @Override
    public boolean retainAll(Collection<?> c) {
        int w = 0;
        for (int r = 0; r < size; r++) {
            if (c.contains(heap[r])) {
                heap[w++] = heap[r];
            }
        }
        if (w == size) return false;
        for (int i = w; i < size; i++) heap[i] = null;
        size = w;
        heapify();
        return true;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы Queue — заглушки (не обязательны)   ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index < 0) return false;
        removeAt(index);
        return true;
    }
}