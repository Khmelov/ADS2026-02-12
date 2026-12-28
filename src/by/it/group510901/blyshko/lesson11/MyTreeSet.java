package by.it.group510901.blyshko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private Object[] elements = new Object[10];
    private int size;

    @SuppressWarnings("unchecked")
    private int compare(Object first, Object second) {
        return ((Comparable<Object>) first).compareTo(second);
    }

    private int findIndex(Object object) {
        int left = 0;
        int right = size - 1;
        while (left <= right) {
            int middle = (left + right) >>> 1;
            int comparison = compare(elements[middle], object);
            if (comparison < 0) {
                left = middle + 1;
            } else if (comparison > 0) {
                right = middle - 1;
            } else {
                return middle;
            }
        }
        return -(left + 1);
    }

    private void ensureCapacity() {
        if (size < elements.length) {
            return;
        }
        Object[] expanded = new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            expanded[i] = elements[i];
        }
        elements = expanded;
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
    public boolean contains(Object object) {
        if (object == null || size == 0) {
            return false;
        }
        return findIndex(object) >= 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        int found = size == 0 ? -1 : findIndex(element);
        if (found >= 0) {
            return false;
        }

        int insertionIndex = -found - 1;
        ensureCapacity();
        for (int i = size; i > insertionIndex; i--) {
            elements[i] = elements[i - 1];
        }
        elements[insertionIndex] = element;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object object) {
        if (object == null || size == 0) {
            return false;
        }
        int found;
        try {
            found = findIndex(object);
        } catch (ClassCastException exception) {
            return false;
        }
        if (found < 0) {
            return false;
        }
        for (int i = found; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        elements[--size] = null;
        return true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(elements[i]);
        }
        return result.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return (E) elements[index++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[i];
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] array) {
        if (array.length < size) {
            array = (T[]) java.lang.reflect.Array.newInstance(
                    array.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            array[i] = (T) elements[i];
        }
        if (array.length > size) {
            array[size] = null;
        }
        return array;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        boolean changed = false;
        for (E element : collection) {
            if (add(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            Object element = elements[readIndex];
            if (collection.contains(element)) {
                changed = true;
            } else {
                elements[writeIndex++] = element;
            }
        }
        for (int i = writeIndex; i < size; i++) {
            elements[i] = null;
        }
        size = writeIndex;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        boolean changed = false;
        int writeIndex = 0;
        for (int readIndex = 0; readIndex < size; readIndex++) {
            Object element = elements[readIndex];
            if (collection.contains(element)) {
                elements[writeIndex++] = element;
            } else {
                changed = true;
            }
        }
        for (int i = writeIndex; i < size; i++) {
            elements[i] = null;
        }
        size = writeIndex;
        return changed;
    }
}
