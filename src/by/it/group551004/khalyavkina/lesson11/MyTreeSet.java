
package lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import java.lang.reflect.Array;

public class MyTreeSet<E> implements Set<E> {

    private Object[] elements = new Object[16];
    private int size;

    public MyTreeSet() {
    }

    @SuppressWarnings("unchecked")
    private int compare(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    private int search(Object value) {
        int left = 0;
        int right = size - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            int result = compare(elements[mid], value);

            if (result == 0) {
                return mid;
            }

            if (result < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return -(left + 1);
    }

    private void ensureCapacity() {
        if (size < elements.length) {
            return;
        }

        Object[] newArray = new Object[elements.length * 2];

        System.arraycopy(elements, 0, newArray, 0, size);
        elements = newArray;
    }

    @Override
    public boolean add(E e) {
        if (e == null) {
            throw new NullPointerException();
        }

        if (size == 0) {
            elements[0] = e;
            size++;
            return true;
        }

        int position = search(e);

        if (position >= 0) {
            return false;
        }

        position = -position - 1;
        ensureCapacity();

        System.arraycopy(
                elements, position,
                elements, position + 1,
                size - position
        );

        elements[position] = e;
        size++;

        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            throw new NullPointerException();
        }

        if (size == 0) {
            return false;
        }

        int position;

        try {
            position = search(o);
        } catch (ClassCastException e) {
            return false;
        }

        if (position < 0) {
            return false;
        }

        removeAt(position);
        return true;
    }

    private void removeAt(int index) {
        int count = size - index - 1;

        if (count > 0) {
            System.arraycopy(
                    elements, index + 1,
                    elements, index,
                    count
            );
        }

        elements[--size] = null;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            throw new NullPointerException();
        }

        if (size == 0) {
            return false;
        }

        try {
            return search(o) >= 0;
        } catch (ClassCastException e) {
            return false;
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
    public void clear() {
        elements = new Object[16];
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }

            sb.append(elements[i] == this
                    ? "(this Set)" : elements[i]);
        }

        return sb.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object value : c) {
            if (!contains(value)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;

        for (E value : c) {
            if (add(value)) {
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;

        for (int i = 0; i < size; ) {
            if (c.contains(elements[i])) {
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
            if (!c.contains(elements[i])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }

        return changed;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int index;
            private int lastIndex = -1;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @SuppressWarnings("unchecked")
            @Override
            public E next() {
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }

                lastIndex = index;
                return (E) elements[index++];
            }

            @Override
            public void remove() {
                if (lastIndex < 0) {
                    throw new IllegalStateException();
                }

                removeAt(lastIndex);
                index = lastIndex;
                lastIndex = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(elements, 0, result, 0, size);
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        T[] result = a.length >= size
                ? a
                : (T[]) Array.newInstance(
                a.getClass().getComponentType(), size);

        System.arraycopy(elements, 0, result, 0, size);

        if (result.length > size) {
            result[size] = null;
        }

        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }

        if (!(o instanceof Set<?> other)) {
            return false;
        }

        return size == other.size() && containsAll(other);
    }

    @Override
    public int hashCode() {
        int hash = 0;

        for (int i = 0; i < size; i++) {
            if (elements[i] != null) {
                hash += elements[i].hashCode();
            }
        }

        return hash;
    }
}
// : храню элементы в отсортированном массиве, использую бинарный поиск.