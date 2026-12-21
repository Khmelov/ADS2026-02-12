package by.it.group551004.khalyavkina.lesson10;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {
    private E[] elements;
    private int head;
    private int size;
    private int modCount;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[8];
    }

    // Перевод логического индекса в индекс кольцевого массива.
    private int index(int i) {
        return (head + i) % elements.length;
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            E[] enlarged = (E[]) new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                enlarged[i] = elements[index(i)];
            }
            elements = enlarged;
            head = 0;
        }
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
    public void addFirst(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity();
        head = (head + elements.length - 1) % elements.length;
        elements[head] = element;
        size++;
        modCount++;
    }

    @Override
    public void addLast(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity();
        elements[index(size)] = element;
        size++;
        modCount++;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public boolean offerFirst(E element) {
        addFirst(element);
        return true;
    }

    @Override
    public boolean offerLast(E element) {
        addLast(element);
        return true;
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : elements[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : elements[index(size - 1)];
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return elements[index(size - 1)];
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E value = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        if (size == 0) head = 0;
        modCount++;
        return value;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        int last = index(size - 1);
        E value = elements[last];
        elements[last] = null;
        size--;
        if (size == 0) head = 0;
        modCount++;
        return value;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E removeFirst() {
        if (size == 0) throw new NoSuchElementException();
        return pollFirst();
    }

    @Override
    public E removeLast() {
        if (size == 0) throw new NoSuchElementException();
        return pollLast();
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public void push(E element) {
        addFirst(element);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    private E removeAt(int position) {
        E value = elements[index(position)];
        for (int i = position; i < size - 1; i++) {
            elements[index(i)] = elements[index(i + 1)];
        }
        elements[index(size - 1)] = null;
        size--;
        if (size == 0) head = 0;
        modCount++;
        return value;
    }

    @Override
    public boolean removeFirstOccurrence(Object value) {
        if (value == null) return false;
        for (int i = 0; i < size; i++) {
            if (value.equals(elements[index(i)])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object value) {
        if (value == null) return false;
        for (int i = size - 1; i >= 0; i--) {
            if (value.equals(elements[index(i)])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remove(Object value) {
        return removeFirstOccurrence(value);
    }

    @Override
    public boolean contains(Object value) {
        if (value == null) return false;
        for (int i = 0; i < size; i++) {
            if (value.equals(elements[index(i)])) return true;
        }
        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[index(i)] = null;
        head = 0;
        size = 0;
        modCount++;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        for (Object value : c) if (!contains(value)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        if (c == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E value : c) {
            addLast(value);
            changed = true;
        }
        return changed;
    }

    private boolean filter(Collection<?> c, boolean retain) {
        if (c == null) throw new NullPointerException();
        if (c == this) {
            if (retain || isEmpty()) return false;
            clear();
            return true;
        }
        int write = 0;
        int oldSize = size;
        for (int i = 0; i < oldSize; i++) {
            E value = elements[index(i)];
            if (c.contains(value) == retain) {
                elements[index(write++)] = value;
            }
        }
        for (int i = write; i < oldSize; i++) elements[index(i)] = null;
        size = write;
        if (size == 0) head = 0;
        if (oldSize != size) modCount++;
        return oldSize != size;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[index(i)];
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        }
        // Присваивание через Object[] сохраняет проверку типа массива JVM.
        Object[] result = a;
        for (int i = 0; i < size; i++) result[i] = elements[index(i)];
        if (a.length > size) a[size] = null;
        return a;
    }

    private Iterator<E> makeIterator(boolean forward) {
        return new Iterator<E>() {
            private int cursor = forward ? 0 : size - 1;
            private int last = -1;
            private int expected = modCount;

            private void check() {
                if (expected != modCount) throw new ConcurrentModificationException();
            }

            @Override
            public boolean hasNext() {
                return forward ? cursor < size : cursor >= 0;
            }

            @Override
            public E next() {
                check();
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                E value = elements[index(cursor)];
                cursor += forward ? 1 : -1;
                return value;
            }

            @Override
            public void remove() {
                check();
                if (last == -1) throw new IllegalStateException();
                removeAt(last);
                if (forward) cursor--;
                last = -1;
                expected = modCount;
            }
        };
    }

    @Override
    public Iterator<E> iterator() {
        return makeIterator(true);
    }

    @Override
    public Iterator<E> descendingIterator() {
        return makeIterator(false);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i != 0) result.append(", ");
            E value = elements[index(i)];
            if (value == this) result.append("(this Collection)");
            else result.append(value);
        }
        return result.append(']').toString();
    }
}
