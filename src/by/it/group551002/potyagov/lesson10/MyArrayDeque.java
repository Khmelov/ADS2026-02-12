package by.it.group551002.potyagov.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Object[] elements = new Object[DEFAULT_CAPACITY];

    private int head = 0;

    private int size = 0;

    private int slot(int logical) {
        int index = head + logical;
        if (index >= elements.length) {
            index -= elements.length;
        }
        return index;
    }

    private void ensureCapacity() {
        if (size < elements.length) {
            return;
        }
        Object[] bigger = new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = elements[slot(i)];
        }
        elements = bigger;
        head = 0;
    }

    private void deleteAt(int logical) {
        for (int i = logical; i < size - 1; i++) {
            elements[slot(i)] = elements[slot(i + 1)];
        }
        elements[slot(size - 1)] = null;
        size--;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[slot(i)]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public void addFirst(E e) {
        if (e == null) {
            throw new NullPointerException();
        }
        ensureCapacity();
        head = (head == 0) ? elements.length - 1 : head - 1;
        elements[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) {
            throw new NullPointerException();
        }
        ensureCapacity();
        elements[slot(size)] = e;
        size++;
    }

    @Override
    public E getFirst() {
        E result = peekFirst();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E getLast() {
        E result = peekLast();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) {
            return null;
        }
        E result = (E) elements[head];
        elements[head] = null;
        head++;
        if (head == elements.length) {
            head = 0;
        }
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }
        int index = slot(size - 1);
        E result = (E) elements[index];
        elements[index] = null;
        size--;
        return result;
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
        E result = pollFirst();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E removeLast() {
        E result = pollLast();
        if (result == null) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : (E) elements[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : (E) elements[slot(size - 1)];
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
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        if (o == null) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[slot(i)])) {
                deleteAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        if (o == null) {
            return false;
        }
        for (int i = size - 1; i >= 0; i--) {
            if (o.equals(elements[slot(i)])) {
                deleteAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[slot(i)] = null;
        }
        head = 0;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[slot(i)])) {
                return true;
            }
        }
        return false;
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
        boolean modified = false;
        for (E e : c) {
            add(e);
            modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        return bulkRemove(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException();
        }
        return bulkRemove(c, true);
    }

    private boolean bulkRemove(Collection<?> c, boolean keepFound) {
        boolean modified = false;
        int write = 0;
        for (int i = 0; i < size; i++) {
            Object e = elements[slot(i)];
            if (c.contains(e) == keepFound) {
                elements[slot(write++)] = e;
            } else {
                modified = true;
            }
        }
        for (int i = write; i < size; i++) {
            elements[slot(i)] = null;
        }
        size = write;
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[slot(i)];
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        T[] target = a;
        if (a.length < size) {
            target = (T[]) new Object[size];
        }
        for (int i = 0; i < size; i++) {
            target[i] = (T) elements[slot(i)];
        }
        if (a.length > size) {
            a[size] = null;
        }
        return target;
    }

    @Override
    public Iterator<E> iterator() {
        return new Itr();
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new DescItr();
    }

    private class Itr implements Iterator<E> {
        private int cursor = 0;
        private int lastRet = -1;

        @Override
        public boolean hasNext() {
            return cursor < size;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return (E) elements[slot(lastRet = cursor++)];
        }

        @Override
        public void remove() {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            deleteAt(lastRet);
            cursor--;
            lastRet = -1;
        }
    }

    private class DescItr implements Iterator<E> {
        private int cursor = size - 1;
        private int lastRet = -1;

        @Override
        public boolean hasNext() {
            return cursor >= 0;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            return (E) elements[slot(lastRet = cursor--)];
        }

        @Override
        public void remove() {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            deleteAt(lastRet);
            lastRet = -1;
        }
    }
}
