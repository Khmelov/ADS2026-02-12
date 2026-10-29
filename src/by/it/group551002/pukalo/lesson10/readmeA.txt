package by.it.group551002.pukalo.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {
    private E[] data;
    private int head;   // индекс первого элемента
    private int tail;   // индекс СЛЕДУЮЩЕГО за последним
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        data = (E[]) new Object[8];
    }

    private void ensureCapacity(int needed) {
        if (needed <= data.length) return;
        int newCap = data.length * 2;
        while (newCap < needed) newCap *= 2;
        @SuppressWarnings("unchecked")
        E[] nd = (E[]) new Object[newCap];
        for (int i = 0; i < size; i++) {
            nd[i] = data[(head + i) % data.length];
        }
        data = nd;
        head = 0;
        tail = size;
    }

    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity(size + 1);
        head = (head - 1 + data.length) % data.length;
        data[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity(size + 1);
        data[tail] = e;
        tail = (tail + 1) % data.length;
        size++;
    }

    @Override
    public boolean add(E e) { addLast(e); return true; }

    @Override
    public boolean offer(E e) { addLast(e); return true; }

    @Override
    public boolean offerFirst(E e) { addFirst(e); return true; }

    @Override
    public boolean offerLast(E e) { addLast(e); return true; }

    @Override
    public E removeFirst() {
        E e = pollFirst();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E removeLast() {
        E e = pollLast();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E e = data[head];
        data[head] = null;
        head = (head + 1) % data.length;
        size--;
        return e;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        tail = (tail - 1 + data.length) % data.length;
        E e = data[tail];
        data[tail] = null;
        size--;
        return e;
    }

    @Override
    public E remove() { return removeFirst(); }

    @Override
    public E poll() { return pollFirst(); }

    @Override
    public E element() { return getFirst(); }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return data[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return data[(tail - 1 + data.length) % data.length];
    }

    @Override
    public E peek() { return peekFirst(); }

    @Override
    public E peekFirst() { return size == 0 ? null : data[head]; }

    @Override
    public E peekLast() { return size == 0 ? null : data[(tail - 1 + data.length) % data.length]; }

    @Override
    public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public boolean remove(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public int size() { return size; }
    @Override
    public boolean isEmpty() { return size == 0; }
    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override
    public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override
    public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public void clear() {
        for (int i = 0; i < data.length; i++) data[i] = null;
        head = tail = size = 0;
    }
    @Override
    public void push(E e) { addFirst(e); }
    @Override
    public E pop() { return removeFirst(); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[(head + i) % data.length]);
        }
        return sb.append("]").toString();
    }
}