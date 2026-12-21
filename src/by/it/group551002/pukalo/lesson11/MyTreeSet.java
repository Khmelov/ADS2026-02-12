package by.it.group551002.pukalo.lesson11;

import java.util.Set;
import java.util.Iterator;
import java.util.Collection;

@SuppressWarnings({"unchecked", "rawtypes"})
public class MyTreeSet<E extends Comparable<E>> implements Set<E> {

    private Object[] data;
    private int size;

    public MyTreeSet() {
        data = new Object[8];
    }

    private void ensureCapacity(int needed) {
        if (needed <= data.length) return;
        int newCap = data.length * 2;
        while (newCap < needed) newCap *= 2;
        Object[] nd = new Object[newCap];
        System.arraycopy(data, 0, nd, 0, size);
        data = nd;
    }

    /** Индекс первого элемента >= e, или size, если e больше всех. */
    private int lowerBound(E e) {
        int lo = 0, hi = size;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (((Comparable) data[mid]).compareTo(e) < 0) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) data[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int i = lowerBound(e);
        if (i < size && ((Comparable) data[i]).compareTo(e) == 0) return false;
        ensureCapacity(size + 1);
        System.arraycopy(data, i, data, i + 1, size - i);
        data[i] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        int i = lowerBound((E) o);
        if (i < size && ((Comparable) data[i]).compareTo(o) == 0) {
            System.arraycopy(data, i + 1, data, i, size - i - 1);
            data[--size] = null;
            return true;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        int i = lowerBound((E) o);
        return i < size && ((Comparable) data[i]).compareTo(o) == 0;
    }

    // ------- пакетные операции -------

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (c.contains(data[i])) {
                System.arraycopy(data, i + 1, data, i, size - i - 1);
                data[--size] = null;
                changed = true;
                // i не увеличиваем — на его место пришёл следующий элемент
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;
        while (i < size) {
            if (!c.contains(data[i])) {
                System.arraycopy(data, i + 1, data, i, size - i - 1);
                data[--size] = null;
                changed = true;
            } else {
                i++;
            }
        }
        return changed;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        return sb.append("]").toString();
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}