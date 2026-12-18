package by.it.group551004.kapusta.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private E[] a;
    private int size;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        a = (E[]) new Object[16];
    }

    private void requireNonNull(E e) {
        if (e == null) throw new NullPointerException();
    }

    @SuppressWarnings("unchecked")
    private int compare(E x, E y) {
        return ((Comparable<? super E>) x).compareTo(y);
    }

    private void ensureCapacity(int needed) {
        if (needed <= a.length) return;
        int newCap = a.length * 2;
        if (newCap < needed) newCap = needed;

        @SuppressWarnings("unchecked")
        E[] b = (E[]) new Object[newCap];
        for (int i = 0; i < size; i++) b[i] = a[i];
        a = b;
    }

    // binary search: >=0 found, <0 => -(insertionPoint+1)
    private int bs(Object o) {
        if (o == null) throw new NullPointerException();
        @SuppressWarnings("unchecked")
        E key = (E) o;

        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = compare(a[mid], key);
            if (c < 0) lo = mid + 1;
            else if (c > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    @Override
    public int size() { return size; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) a[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public boolean contains(Object o) {
        if (size == 0) return false;
        return bs(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        requireNonNull(e);
        int idx = bs(e);
        if (idx >= 0) return false;

        int ins = -idx - 1;
        ensureCapacity(size + 1);

        for (int i = size; i > ins; i--) a[i] = a[i - 1];
        a[ins] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (size == 0) return false;
        int idx = bs(o);
        if (idx < 0) return false;

        for (int i = idx; i < size - 1; i++) a[i] = a[i + 1];
        a[size - 1] = null;
        size--;
        return true;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(String.valueOf(a[i]));
        }
        sb.append(']');
        return sb.toString();
    }

    // ---- bulk из задания ----
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) changed |= add(x);
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int w = 0;
        for (int i = 0; i < size; i++) {
            E x = a[i];
            if (!c.contains(x)) {
                a[w++] = x;
            } else {
                changed = true;
            }
        }
        for (int i = w; i < size; i++) a[i] = null;
        size = w;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int w = 0;
        for (int i = 0; i < size; i++) {
            E x = a[i];
            if (c.contains(x)) {
                a[w++] = x;
            } else {
                changed = true;
            }
        }
        for (int i = w; i < size; i++) a[i] = null;
        size = w;
        return changed;
    }

    // ---- остальное (для компиляции Set/Collection) ----
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int i = 0;
            int last = -1;

            @Override public boolean hasNext() { return i < size; }

            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                last = i;
                return a[i++];
            }

            @Override public void remove() {
                if (last < 0) throw new IllegalStateException();
                MyTreeSet.this.remove(a[last]);
                i = last;
                last = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] r = new Object[size];
        for (int i = 0; i < size; i++) r[i] = a[i];
        return r;
    }

    @Override
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size) {
            @SuppressWarnings("unchecked")
            T[] b = (T[]) new Object[size];
            arr = b;
        }
        for (int i = 0; i < size; i++) arr[i] = (T) a[i];
        if (arr.length > size) arr[size] = null;
        return arr;
    }
}
