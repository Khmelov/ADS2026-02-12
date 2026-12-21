package by.it.group510901.derebchinskii.lesson11;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyTreeSet<E> implements SetOperations<E> {
    private Object[] elements = new Object[8];
    private int size;

    @SuppressWarnings("unchecked")
    private int search(Object key) {
        Comparable<Object> comparable = (Comparable<Object>) Objects.requireNonNull(key);
        int start = 0;
        int end = size;
        while (start < end) {
            int middle = (start + end) >>> 1;
            int order = comparable.compareTo(elements[middle]);
            if (order < 0) end = middle;
            else if (order > 0) start = middle + 1;
            else return middle;
        }
        return -start - 1;
    }

    @Override public int size() { return size; }
    @Override public boolean contains(Object key) { return search(key) >= 0; }

    @Override public boolean add(E value) {
        int index = search(value);
        if (index >= 0) return false;
        index = -index - 1;
        if (size == elements.length) {
            Object[] larger = new Object[size * 2];
            System.arraycopy(elements, 0, larger, 0, size);
            elements = larger;
        }
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = value;
        size++;
        return true;
    }

    @Override public boolean remove(Object key) {
        int index = search(key);
        if (index < 0) return false;
        removeAt(index);
        return true;
    }

    private void removeAt(int index) {
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[--size] = null;
    }

    @Override public void clear() { while (size > 0) elements[--size] = null; }

    @Override public Iterator<E> iterator() {
        return new Iterator<>() {
            private int index;
            private boolean canRemove;

            public boolean hasNext() { return index < size; }

            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                canRemove = true;
                return (E) elements[index++];
            }

            public void remove() {
                if (!canRemove) throw new IllegalStateException();
                removeAt(--index);
                canRemove = false;
            }
        };
    }

    @Override public String toString() { return format(); }
    @Override public boolean equals(Object other) { return sameElements(other); }
    @Override public int hashCode() { return elementHash(); }
}
