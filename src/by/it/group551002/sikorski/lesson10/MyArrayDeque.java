package by.it.group551002.sikorski.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Двусторонняя очередь на кольцевом массиве.
 */
public class MyArrayDeque<E> implements Deque<E> {

    private Object[] items = new Object[16]; // размер всегда степень двойки
    private int head = 0;
    private int size = 0;

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private int index(int i) {
        return (head + i) & (items.length - 1);
    }

    private void grow() {
        Object[] copy = new Object[items.length << 1];
        for (int i = 0; i < size; i++)
            copy[i] = items[index(i)];
        items = copy;
        head = 0;
    }

    private void checkNotEmpty() {
        if (size == 0)
            throw new NoSuchElementException();
    }

    private void removeAt(int i) {
        if (i < 0 || i >= size)
            throw new IndexOutOfBoundsException("index: " + i + ", size: " + size);
        if (i == 0) {
            removeFirst();
        } else if (i == size - 1) {
            removeLast();
        } else if (i < (size >> 1)) {
            for (int k = i; k > 0; k--)
                items[index(k)] = items[index(k - 1)];
            items[head] = null;
            head = (head + 1) & (items.length - 1);
            size--;
        } else {
            for (int k = i; k < size - 1; k++)
                items[index(k)] = items[index(k + 1)];
            items[index(size - 1)] = null;
            size--;
        }
    }

    private int indexOf(Object o) {
        for (int i = 0; i < size; i++)
            if (eq(items[index(i)], o))
                return i;
        return -1;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0)
                out.append(", ");
            out.append(items[index(i)]);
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
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public void addFirst(E e) {
        if (size == items.length)
            grow();
        head = (head - 1) & (items.length - 1);
        items[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (size == items.length)
            grow();
        items[index(size)] = e;
        size++;
    }

    @Override
    public boolean offer(E e) {
        addLast(e);
        return true;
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
    public E remove() {
        return removeFirst();
    }

    @Override
    public E removeFirst() {
        checkNotEmpty();
        E result = (E) items[head];
        items[head] = null;
        head = (head + 1) & (items.length - 1);
        size--;
        return result;
    }

    @Override
    public E removeLast() {
        checkNotEmpty();
        int last = index(size - 1);
        E result = (E) items[last];
        items[last] = null;
        size--;
        return result;
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        int i = indexOf(o);
        if (i < 0)
            return false;
        removeAt(i);
        return true;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            if (eq(items[index(i)], o)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        return size == 0 ? null : removeFirst();
    }

    @Override
    public E pollLast() {
        return size == 0 ? null : removeLast();
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        checkNotEmpty();
        return (E) items[head];
    }

    @Override
    public E getLast() {
        checkNotEmpty();
        return (E) items[index(size - 1)];
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : (E) items[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : (E) items[index(size - 1)];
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
    public void clear() {
        for (int i = 0; i < size; i++)
            items[index(i)] = null;
        head = 0;
        size = 0;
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
        boolean changed = false;
        for (E e : c) {
            addLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (c.contains(items[index(i)])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (!c.contains(items[index(i)])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++)
            result[i] = items[index(i)];
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        for (int i = 0; i < size; i++)
            a[i] = (T) items[index(i)];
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
                return (E) items[index(cursor++)];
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

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private int cursor = size - 1;
            private int lastRet = -1;

            @Override
            public boolean hasNext() {
                return cursor >= 0;
            }

            @Override
            public E next() {
                if (cursor < 0)
                    throw new NoSuchElementException();
                lastRet = cursor;
                return (E) items[index(cursor--)];
            }

            @Override
            public void remove() {
                if (lastRet < 0)
                    throw new IllegalStateException();
                removeAt(lastRet);
                lastRet = -1;
            }
        };
    }
}
