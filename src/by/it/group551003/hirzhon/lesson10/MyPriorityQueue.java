package by.it.group551003.hirzhon.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Object[] heap = new Object[DEFAULT_CAPACITY];
    private int count = 0;

    @SuppressWarnings("unchecked")
    private int cmp(Object a, Object b) {
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    private void ensureCapacity(int minCap) {
        if (minCap <= heap.length) return;
        int nextCap = heap.length + (heap.length >> 1) + 2;
        if (nextCap < minCap) nextCap = minCap;
        Object[] bigger = new Object[nextCap];
        System.arraycopy(heap, 0, bigger, 0, count);
        heap = bigger;
    }

    private void bubbleUp(int pos, Object item) {
        while (pos > 0) {
            int parent = (pos - 1) >>> 1;
            Object parentVal = heap[parent];
            if (cmp(item, parentVal) >= 0) break;
            heap[pos] = parentVal;
            pos = parent;
        }
        heap[pos] = item;
    }

    private void bubbleDown(int pos, Object item) {
        int half = count >>> 1;
        while (pos < half) {
            int child = (pos << 1) + 1;
            Object smallest = heap[child];
            int right = child + 1;
            if (right < count && cmp(smallest, heap[right]) > 0) {
                child = right;
                smallest = heap[right];
            }
            if (cmp(item, smallest) <= 0) break;
            heap[pos] = smallest;
            pos = child;
        }
        heap[pos] = item;
    }

    private void rebuildHeap() {
        for (int i = (count >>> 1) - 1; i >= 0; i--) {
            bubbleDown(i, heap[i]);
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            heap[i] = null;
        }
        count = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public boolean offer(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity(count + 1);
        int idx = count++;
        if (idx == 0) {
            heap[0] = element;
        } else {
            bubbleUp(idx, element);
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (count == 0) return null;
        E top = (E) heap[0];
        int lastIdx = --count;
        Object tail = heap[lastIdx];
        heap[lastIdx] = null;
        if (lastIdx > 0) bubbleDown(0, tail);
        return top;
    }

    @Override
    public E remove() {
        if (count == 0) throw new NoSuchElementException();
        return poll();
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        return count == 0 ? null : (E) heap[0];
    }

    @Override
    public E element() {
        if (count == 0) throw new NoSuchElementException();
        return peek();
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean contains(Object element) {
        if (element == null) return false;
        for (int i = 0; i < count; i++) {
            if (element.equals(heap[i])) return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E item : c) {
            if (offer(item)) changed = true;
        }
        return changed;
    }

    private boolean filterInPlace(Collection<?> c, boolean keepMatching) {
        if (c == null) throw new NullPointerException();
        int dst = 0;
        for (int src = 0; src < count; src++) {
            boolean found = c.contains(heap[src]);
            if (found == keepMatching) heap[dst++] = heap[src];
        }
        if (dst == count) return false;
        for (int i = dst; i < count; i++) {
            heap[i] = null;
        }
        count = dst;
        rebuildHeap();
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filterInPlace(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filterInPlace(c, true);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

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
}
