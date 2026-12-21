package by.it.group510901.derebchinskii.lesson10;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyArrayDeque<E> implements DequeOperations<E> {
    private E[] elements = newArray(8);
    private int head;
    private int size;

    @SuppressWarnings("unchecked")
    private E[] newArray(int length) { return (E[]) new Object[length]; }

    @Override public int size() { return size; }

    private int slot(int index) { return (head + index) & (elements.length - 1); }

    private void reserve() {
        if (size < elements.length) return;
        E[] larger = newArray(size * 2);
        for (int i = 0; i < size; i++) larger[i] = elements[slot(i)];
        elements = larger;
        head = 0;
    }

    @Override public void addFirst(E value) {
        Objects.requireNonNull(value);
        reserve();
        head = slot(-1);
        elements[head] = value;
        size++;
    }

    @Override public void addLast(E value) {
        Objects.requireNonNull(value);
        reserve();
        elements[slot(size)] = value;
        size++;
    }

    @Override public E peekFirst() { return size == 0 ? null : elements[head]; }
    @Override public E peekLast() { return size == 0 ? null : elements[slot(size - 1)]; }

    @Override public E pollFirst() {
        if (size == 0) return null;
        E value = elements[head];
        elements[head] = null;
        head = slot(1);
        size--;
        return value;
    }

    @Override public E pollLast() {
        if (size == 0) return null;
        int last = slot(--size);
        E value = elements[last];
        elements[last] = null;
        return value;
    }

    private void removeAt(int index) {
        for (int i = index; i < size - 1; i++) elements[slot(i)] = elements[slot(i + 1)];
        pollLast();
    }

    @Override public Iterator<E> iterator() { return cursor(false); }
    @Override public Iterator<E> descendingIterator() { return cursor(true); }

    private Iterator<E> cursor(boolean descending) {
        return new Iterator<>() {
            private int index = descending ? size - 1 : 0;
            private int returned = -1;

            public boolean hasNext() { return index >= 0 && index < size; }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                returned = index;
                index += descending ? -1 : 1;
                return elements[slot(returned)];
            }

            public void remove() {
                if (returned < 0) throw new IllegalStateException();
                removeAt(returned);
                if (!descending) index--;
                returned = -1;
            }
        };
    }

    @Override public String toString() { return format(); }
}
