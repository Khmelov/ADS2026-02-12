package by.it.group551002.loiko.lesson11;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyTreeSet<E> implements Set<E> {

    private Object[] arr;
    private int size;
    private final Comparator<? super E> comparator;

    public MyTreeSet() {
        this(null);
    }

    public MyTreeSet(Comparator<? super E> comparator) {
        this.arr = new Object[10];
        this.size = 0;
        this.comparator = comparator;
    }

    private int compare(E a, E b) {
        if (comparator != null) return comparator.compare(a, b);
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private int findIndex(Object o) {
        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = compare((E) o, (E) arr[mid]);
            if (c == 0) return mid;
            if (c < 0) hi = mid - 1;
            else lo = mid + 1;
        }
        return -(lo + 1);
    }

    private void growIfNeeded() {
        if (size == arr.length) {
            Object[] n = new Object[arr.length + (arr.length >> 1) + 1];
            System.arraycopy(arr, 0, n, 0, size);
            arr = n;
        }
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) arr[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int idx = findIndex(e);
        if (idx >= 0) return false;
        int pos = -(idx + 1);
        growIfNeeded();
        System.arraycopy(arr, pos, arr, pos + 1, size - pos);
        arr[pos] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = findIndex(o);
        if (idx < 0) return false;
        System.arraycopy(arr, idx + 1, arr, idx, size - idx - 1);
        arr[size - 1] = null;
        size--;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return findIndex(o) >= 0;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--) {
            if (c.contains(arr[i])) {
                System.arraycopy(arr, i + 1, arr, i, size - i - 1);
                arr[size - 1] = null;
                size--;
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--) {
            if (!c.contains(arr[i])) {
                System.arraycopy(arr, i + 1, arr, i, size - i - 1);
                arr[size - 1] = null;
                size--;
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[i]);
        }
        return sb.append("]").toString();
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        System.arraycopy(arr, 0, a, 0, size);
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        System.arraycopy(arr, 0, a, 0, size);
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int idx = 0;
            @Override public boolean hasNext() { return idx < size; }
            @Override public E next() {
                if (idx >= size) throw new NoSuchElementException();
                return (E) arr[idx++];
            }
        };
    }
}