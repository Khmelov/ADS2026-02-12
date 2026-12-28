package by.it.group551003.hirzhon.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private static final int INITIAL_CAP = 16;

    @SuppressWarnings("unchecked")
    private E[] ring = (E[]) new Object[INITIAL_CAP];
    private int headIdx = 0;
    private int len = 0;

    @SuppressWarnings("unchecked")
    private void expand() {
        int oldCap = ring.length;
        int newCap = oldCap << 1;
        E[] nextRing = (E[]) new Object[newCap];
        for (int i = 0; i < len; i++) {
            nextRing[i] = ring[(headIdx + i) % oldCap];
        }
        ring = nextRing;
        headIdx = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (len == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        int cap = ring.length;
        for (int i = 0; i < len; i++) {
            if (i > 0) sb.append(", ");
            sb.append(ring[(headIdx + i) % cap]);
        }
        return sb.append(']').toString();
    }

    @Override
    public int size() {
        return len;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        if (element == null) throw new NullPointerException();
        if (len == ring.length) expand();
        headIdx = (headIdx - 1 + ring.length) % ring.length;
        ring[headIdx] = element;
        len++;
    }

    @Override
    public void addLast(E element) {
        if (element == null) throw new NullPointerException();
        if (len == ring.length) expand();
        int tailPos = (headIdx + len) % ring.length;
        ring[tailPos] = element;
        len++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (len == 0) throw new NoSuchElementException();
        return ring[headIdx];
    }

    @Override
    public E getLast() {
        if (len == 0) throw new NoSuchElementException();
        int lastPos = (headIdx + len - 1) % ring.length;
        return ring[lastPos];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (len == 0) return null;
        E value = ring[headIdx];
        ring[headIdx] = null;
        headIdx = (headIdx + 1) % ring.length;
        len--;
        return value;
    }

    @Override
    public E pollLast() {
        if (len == 0) return null;
        int lastPos = (headIdx + len - 1) % ring.length;
        E value = ring[lastPos];
        ring[lastPos] = null;
        len--;
        return value;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean isEmpty() {
        return len == 0;
    }

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E removeFirst() {
        if (len == 0) throw new NoSuchElementException();
        return pollFirst();
    }

    @Override
    public E removeLast() {
        if (len == 0) throw new NoSuchElementException();
        return pollLast();
    }

    @Override
    public E peekFirst() {
        return len == 0 ? null : ring[headIdx];
    }

    @Override
    public E peekLast() {
        return len == 0 ? null : ring[(headIdx + len - 1) % ring.length];
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) {
            addLast(x);
            changed = true;
        }
        return changed;
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean remove(Object o) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        int cap = ring.length;
        for (int i = 0; i < len; i++) {
            if (o.equals(ring[(headIdx + i) % cap])) return true;
        }
        return false;
    }

    @Override
    public void clear() {
        int cap = ring.length;
        for (int i = 0; i < len; i++) {
            ring[(headIdx + i) % cap] = null;
        }
        headIdx = 0;
        len = 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> descendingIterator() {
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
