package by.it.group551003.hirzhon.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private Object[] sorted = new Object[16];
    private int count = 0;

    @SuppressWarnings("unchecked")
    private int compareItems(Object a, Object b) {
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    private int findPosition(Object key) {
        int lo = 0;
        int hi = count - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compareItems(sorted[mid], key);
            if (cmp < 0) {
                lo = mid + 1;
            } else if (cmp > 0) {
                hi = mid - 1;
            } else {
                return mid;
            }
        }
        return -(lo + 1);
    }

    private void growIfFull() {
        if (count < sorted.length) return;
        int nextCap = sorted.length + (sorted.length >> 1) + 2;
        Object[] bigger = new Object[nextCap];
        System.arraycopy(sorted, 0, bigger, 0, count);
        sorted = bigger;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(", ");
            sb.append(sorted[i]);
        }
        return sb.append(']').toString();
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            sorted[i] = null;
        }
        count = 0;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException();
        int pos = findPosition(element);
        if (pos >= 0) return false;
        int insertAt = -pos - 1;
        growIfFull();
        int shift = count - insertAt;
        if (shift > 0) System.arraycopy(sorted, insertAt, sorted, insertAt + 1, shift);
        sorted[insertAt] = element;
        count++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        if (element == null) return false;
        int pos = findPosition(element);
        if (pos < 0) return false;
        int tail = count - pos - 1;
        if (tail > 0) System.arraycopy(sorted, pos + 1, sorted, pos, tail);
        sorted[--count] = null;
        return true;
    }

    @Override
    public boolean contains(Object element) {
        if (element == null) return false;
        return findPosition(element) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) {
            if (!contains(x)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) {
            if (add(x)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int dst = 0;
        for (int src = 0; src < count; src++) {
            if (!c.contains(sorted[src])) sorted[dst++] = sorted[src];
        }
        if (dst == count) return false;
        for (int i = dst; i < count; i++) {
            sorted[i] = null;
        }
        count = dst;
        return true;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int dst = 0;
        for (int src = 0; src < count; src++) {
            if (c.contains(sorted[src])) sorted[dst++] = sorted[src];
        }
        if (dst == count) return false;
        for (int i = dst; i < count; i++) {
            sorted[i] = null;
        }
        count = dst;
        return true;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
