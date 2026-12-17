package by.it.group551004.kapusta.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private E[] elements;
    private int head;
    private int tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[16];
    }

    private int inc(int i) {
        i++;
        return (i == elements.length) ? 0 : i;
    }

    private int dec(int i) {
        i--;
        return (i < 0) ? elements.length - 1 : i;
    }

    private int indexAt(int logicalIndex) {
        int idx = head + logicalIndex;
        if (idx >= elements.length) idx -= elements.length;
        return idx;
    }

    private void requireNonNull(E e) {
        if (e == null) throw new NullPointerException();
    }

    private void ensureCapacity(int needed) {
        if (needed <= elements.length) return;

        int newCap = elements.length * 2;
        if (newCap < needed) newCap = needed;

        @SuppressWarnings("unchecked")
        E[] newArr = (E[]) new Object[newCap];

        for (int i = 0; i < size; i++) {
            newArr[i] = elements[indexAt(i)];
        }
        elements = newArr;
        head = 0;
        tail = size;
    }

    private void removeAtRealIndex(int pos) {
        int cap = elements.length;

        int frontDist = pos - head;
        if (frontDist < 0) frontDist += cap;
        int backDist = size - frontDist - 1;

        if (frontDist < backDist) {
            int i = pos;
            while (i != head) {
                int prev = dec(i);
                elements[i] = elements[prev];
                i = prev;
            }
            elements[head] = null;
            head = inc(head);
        } else {
            int last = dec(tail);
            int i = pos;
            while (i != last) {
                int next = inc(i);
                elements[i] = elements[next];
                i = next;
            }
            tail = dec(tail);
            elements[tail] = null;
        }
        size--;
    }



    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        requireNonNull(element);
        ensureCapacity(size + 1);
        head = dec(head);
        elements[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        requireNonNull(element);
        ensureCapacity(size + 1);
        elements[tail] = element;
        tail = inc(tail);
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return elements[dec(tail)];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E res = elements[head];
        elements[head] = null;
        head = inc(head);
        size--;
        return res;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        tail = dec(tail);
        E res = elements[tail];
        elements[tail] = null;
        size--;
        return res;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(String.valueOf(elements[indexAt(i)]));
        }
        sb.append(']');
        return sb.toString();
    }


    @Override public boolean isEmpty() { return size == 0; }

    @Override public boolean offer(E e) { return offerLast(e); }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }

    @Override public E remove() { E x = pollFirst(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E removeFirst() { E x = pollFirst(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E removeLast() { E x = pollLast(); if (x == null) throw new NoSuchElementException(); return x; }

    @Override public E peek() { return peekFirst(); }
    @Override public E peekFirst() { return size == 0 ? null : elements[head]; }
    @Override public E peekLast() { return size == 0 ? null : elements[dec(tail)]; }

    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            E v = elements[indexAt(i)];
            if (o == null ? v == null : o.equals(v)) return true;
        }
        return false;
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < size; i++) {
            int idx = indexAt(i);
            E v = elements[idx];
            if (o == null ? v == null : o.equals(v)) {
                removeAtRealIndex(idx);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            int idx = indexAt(i);
            E v = elements[idx];
            if (o == null ? v == null : o.equals(v)) {
                removeAtRealIndex(idx);
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[indexAt(i)] = null;
        head = 0;
        tail = 0;
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int i = 0;
            @Override public boolean hasNext() { return i < size; }
            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return elements[indexAt(i++)];
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            int i = size - 1;
            @Override public boolean hasNext() { return i >= 0; }
            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return elements[indexAt(i--)];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        for (int i = 0; i < size; i++) a[i] = elements[indexAt(i)];
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            @SuppressWarnings("unchecked")
            T[] b = (T[]) new Object[size];
            a = b;
        }
        for (int i = 0; i < size; i++) a[i] = (T) elements[indexAt(i)];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { addLast(e); changed = true; }
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        int n = size;
        boolean changed = false;
        for (int i = 0; i < n; i++) {
            E x = pollFirst();
            if (!c.contains(x)) addLast(x);
            else changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        int n = size;
        boolean changed = false;
        for (int i = 0; i < n; i++) {
            E x = pollFirst();
            if (c.contains(x)) addLast(x);
            else changed = true;
        }
        return changed;
    }
}