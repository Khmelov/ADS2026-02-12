package by.it.group551002.sikorski.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе отсортированного массива.
 */
public class MyTreeSet<E> implements Set<E> {

    private Object[] items = new Object[10];
    private int size = 0;

    private int compare(Object a, Object b) {
        return ((Comparable<? super Object>) a).compareTo(b);
    }

    /**
     * @return индекс найденного элемента или -(точка вставки) - 1
     */
    private int find(Object key) {
        int low = 0;
        int high = size - 1;
        while (low <= high) {
            int middle = (low + high) >>> 1;
            int cmp = compare(items[middle], key);
            if (cmp < 0)
                low = middle + 1;
            else if (cmp > 0)
                high = middle - 1;
            else
                return middle;
        }
        return -(low + 1);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= items.length)
            return;
        int newCapacity = items.length + (items.length >> 1) + 1;
        if (newCapacity < minCapacity)
            newCapacity = minCapacity;
        Object[] copy = new Object[newCapacity];
        for (int i = 0; i < size; i++)
            copy[i] = items[i];
        items = copy;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0)
                out.append(", ");
            out.append(items[i]);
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
    public void clear() {
        for (int i = 0; i < size; i++)
            items[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int index = find(e);
        if (index >= 0)
            return false;
        int position = -index - 1;
        ensureCapacity(size + 1);
        for (int i = size; i > position; i--)
            items[i] = items[i - 1];
        items[position] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = find(o);
        if (index < 0)
            return false;
        for (int i = index; i < size - 1; i++)
            items[i] = items[i + 1];
        items[--size] = null;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) >= 0;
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
        for (E e : c)
            if (add(e))
                changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(items[i]))
                changed = true;
            else
                items[write++] = items[i];
        }
        for (int i = write; i < size; i++)
            items[i] = null;
        size = write;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(items[i]))
                items[write++] = items[i];
            else
                changed = true;
        }
        for (int i = write; i < size; i++)
            items[i] = null;
        size = write;
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++)
            result[i] = items[i];
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        for (int i = 0; i < size; i++)
            a[i] = (T) items[i];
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
                return (E) items[cursor++];
            }

            @Override
            public void remove() {
                if (lastRet < 0)
                    throw new IllegalStateException();
                MyTreeSet.this.remove(items[lastRet]);
                cursor = lastRet;
                lastRet = -1;
            }
        };
    }
}
