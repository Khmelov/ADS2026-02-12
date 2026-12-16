package by.it.group551001.bolbas.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе отсортированного массива (бинарный поиск + вставка со сдвигом).
 * Элементы должны быть Comparable, toString() выводит их по возрастанию.
 */
@SuppressWarnings("unchecked")
public class MyTreeSet<E> implements Set<E> {

    private E[] data;
    private int size;

    public MyTreeSet() {
        data = (E[]) new Object[16];
    }

    /* ---------- служебные методы ---------- */

    private static int cmp(Object a, Object b) {
        return ((Comparable<Object>) a).compareTo(b);
    }

    /** Индекс элемента или -(позиция вставки + 1), если элемента нет. */
    private int search(Object key) {
        int lo = 0;
        int hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = cmp(data[mid], key);
            if (c < 0) lo = mid + 1;
            else if (c > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    private void removeAtIndex(int i) {
        System.arraycopy(data, i + 1, data, i, size - i - 1);
        data[--size] = null;
    }

    /**
     * Один проход O(n): убирает элементы, для которых (c.contains(x) == removeContained).
     * Оставшиеся элементы сохраняют порядок, поэтому массив остаётся отсортированным.
     */
    private boolean bulkRemove(Collection<?> c, boolean removeContained) {
        if (c == null) throw new NullPointerException();
        int w = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(data[i]) != removeContained) {
                data[w++] = data[i];
            }
        }
        boolean modified = w != size;
        for (int i = w; i < size; i++) data[i] = null;
        size = w;
        return modified;
    }

    /* ---------- основные операции ---------- */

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
        for (int i = 0; i < size; i++) data[i] = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) throw new NullPointerException();
        return search(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        int i = search(e);
        if (i >= 0) return false;
        int pos = -(i + 1);
        if (size == data.length) {
            E[] bigger = (E[]) new Object[data.length * 2];
            System.arraycopy(data, 0, bigger, 0, size);
            data = bigger;
        }
        System.arraycopy(data, pos, data, pos + 1, size - pos);
        data[pos] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) throw new NullPointerException();
        int i = search(o);
        if (i < 0) return false;
        removeAtIndex(i);
        return true;
    }

    /* ---------- методы коллекции ---------- */

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return bulkRemove(c, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return bulkRemove(c, false);
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(data, 0, result, 0, size);
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) a[i] = (T) data[i];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (cursor >= size) throw new NoSuchElementException();
                last = cursor++;
                return data[last];
            }

            @Override
            public void remove() {
                if (last < 0) throw new IllegalStateException();
                removeAtIndex(last);
                cursor = last;
                last = -1;
            }
        };
    }

    /* ---------- toString / equals / hashCode ---------- */

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i] == this ? "(this Collection)" : data[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set)) return false;
        Set<?> other = (Set<?>) o;
        return other.size() == size && containsAll(other);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = 0; i < size; i++) h += data[i].hashCode();
        return h;
    }
}

