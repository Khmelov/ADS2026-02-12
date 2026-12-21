package by.it.group551003.hirzhon.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] buffer = new Object[16];
    private int total = 0;

    private void reserve(int minCapacity) {
        if (minCapacity <= buffer.length) return;
        int grown = buffer.length + (buffer.length >> 1) + 4;
        if (grown < minCapacity) grown = minCapacity;
        Object[] next = new Object[grown];
        System.arraycopy(buffer, 0, next, 0, total);
        buffer = next;
    }

    private void assertValidIndex(int index) {
        if (index < 0 || index >= total) throw new IndexOutOfBoundsException("Index " + index + " for size " + total);
    }

    private boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        if (total == 0) return "[]";
        StringBuilder res = new StringBuilder("[");
        for (int i = 0; i < total; i++) {
            if (i > 0) res.append(", ");
            res.append(buffer[i]);
        }
        res.append(']');
        return res.toString();
    }

    @Override
    public boolean add(E e) {
        reserve(total + 1);
        buffer[total++] = e;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        assertValidIndex(index);
        E target = (E) buffer[index];
        int rem = total - index - 1;
        if (rem > 0) System.arraycopy(buffer, index + 1, buffer, index, rem);
        buffer[--total] = null;
        return target;
    }

    @Override
    public int size() {
        return total;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > total) throw new IndexOutOfBoundsException("Index " + index + " for size " + total);
        reserve(total + 1);
        int move = total - index;
        if (move > 0) System.arraycopy(buffer, index, buffer, index + 1, move);
        buffer[index] = element;
        total++;
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexOf(o);
        if (idx < 0) return false;
        remove(idx);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        assertValidIndex(index);
        E old = (E) buffer[index];
        buffer[index] = element;
        return old;
    }


    @Override
    public boolean isEmpty() {
        return total == 0;
    }


    @Override
    public void clear() {
        for (int i = 0; i < total; i++) {
            buffer[i] = null;
        }
        total = 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < total; i++) {
            if (same(o, buffer[i])) return i;
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        assertValidIndex(index);
        return (E) buffer[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = total - 1; i >= 0; i--) {
            if (same(o, buffer[i])) return i;
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object elem : c) {
            if (!contains(elem)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        int incoming = c.size();
        if (incoming == 0) return false;
        reserve(total + incoming);
        for (E elem : c) {
            buffer[total++] = elem;
        }
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > total) throw new IndexOutOfBoundsException("Index " + index + " for size " + total);
        int incoming = c.size();
        if (incoming == 0) return false;
        reserve(total + incoming);
        int rightPart = total - index;
        if (rightPart > 0) System.arraycopy(buffer, index, buffer, index + incoming, rightPart);
        int p = index;
        for (E elem : c) {
            buffer[p++] = elem;
        }
        total += incoming;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int keep = 0;
        for (int i = 0; i < total; i++) {
            if (!c.contains(buffer[i])) buffer[keep++] = buffer[i];
        }
        boolean modified = (keep != total);
        for (int i = keep; i < total; i++) {
            buffer[i] = null;
        }
        total = keep;
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int keep = 0;
        for (int i = 0; i < total; i++) {
            if (c.contains(buffer[i])) buffer[keep++] = buffer[i];
        }
        boolean modified = (keep != total);
        for (int i = keep; i < total; i++) {
            buffer[i] = null;
        }
        total = keep;
        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[total];
        System.arraycopy(buffer, 0, result, 0, total);
        return result;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}
