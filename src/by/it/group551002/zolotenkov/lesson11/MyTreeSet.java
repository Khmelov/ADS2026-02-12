package by.it.group551002.zolotenkov.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private Object[] elements;
    private int size = 0;

    public MyTreeSet() {
        elements = new Object[16];
    }

   @SuppressWarnings("unchecked")
    private int search(Object o) {
        Comparable<Object> key = (Comparable<Object>) o;
        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = key.compareTo(elements[mid]);
            if (cmp == 0) return mid;
            if (cmp < 0) hi = mid - 1;
            else lo = mid + 1;
        }
        return -(lo + 1);
    }

    private void grow() {
        Object[] bigger = new Object[elements.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = elements[i];
        elements = bigger;
    }

    private void removeAt(int index) {
        for (int i = index; i < size - 1; i++) elements[i] = elements[i + 1];
        elements[--size] = null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        int pos = search(e);
        if (pos >= 0) return false;
        pos = -(pos + 1);

        if (size == elements.length) grow();
        for (int i = size; i > pos; i--) elements[i] = elements[i - 1];
        elements[pos] = e;
        size++;

        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) throw new NullPointerException();
        int pos = search(o);
        if (pos < 0) return false;
        removeAt(pos);
        return true;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) throw new NullPointerException();
        return search(o) >= 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        int flag = size;
        for (E e : c) add(e);
        return flag != size;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int flag = size;
        for (Object o : c) remove(o);
        return flag != size;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int flag = size;
        int j = 0;
        // один проход со сжатием массива, порядок сохраняется
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) elements[j++] = elements[i];
        }
        for (int i = j; i < size; i++) elements[i] = null;
        size = j;
        return flag != size;
    }

    /// ///////////////////////////////////////////////////////////
    /// то что надо и не надо
    /// //////////////////////////////////////////////////////////

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                return (E) elements[cursor++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[i];
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) a[i] = (T) elements[i];
        if (a.length > size) a[size] = null;
        return a;
    }
}
