package by.it.group551003.hirzhon.lesson09;

import java.util.*;

public class ListB<E> implements List<E> {


    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] items = new Object[12];
    private int length = 0;

    private void ensureSpace(int target) {
        if (target <= items.length) return;
        int newLen = Math.max(target, items.length * 2);
        Object[] nextArr = new Object[newLen];
        System.arraycopy(items, 0, nextArr, 0, length);
        items = nextArr;
    }

    private void verifyIndex(int idx) {
        if (idx < 0 || idx >= length) throw new IndexOutOfBoundsException("Index: " + idx + ", Size: " + length);
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        if (length == 0) return "[]";
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < length; i++) {
            out.append(items[i]);
            if (i + 1 < length) out.append(", ");
        }
        return out.append(']').toString();
    }

    @Override
    public boolean add(E e) {
        ensureSpace(length + 1);
        items[length++] = e;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        verifyIndex(index);
        E oldVal = (E) items[index];
        int moved = length - index - 1;
        if (moved > 0) System.arraycopy(items, index + 1, items, index, moved);
        items[--length] = null;
        return oldVal;
    }

    @Override
    public int size() {
        return length;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > length) throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + length);
        ensureSpace(length + 1);
        if (index < length) System.arraycopy(items, index, items, index + 1, length - index);
        items[index] = element;
        length++;
    }

    @Override
    public boolean remove(Object o) {
        int found = indexOf(o);
        if (found == -1) return false;
        remove(found);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        verifyIndex(index);
        E previous = (E) items[index];
        items[index] = element;
        return previous;
    }


    @Override
    public boolean isEmpty() {
        return length == 0;
    }


    @Override
    public void clear() {
        Arrays.fill(items, 0, length, null);
        length = 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < length; i++) {
            if (Objects.equals(o, items[i])) return i;
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        verifyIndex(index);
        return (E) items[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = length - 1; i >= 0; i--) {
            if (Objects.equals(o, items[i])) return i;
        }
        return -1;
    }


    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////


    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) {
            if (!contains(x)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) return false;
        ensureSpace(length + c.size());
        for (E x : c) {
            items[length++] = x;
        }
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > length) throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + length);
        int delta = c.size();
        if (delta == 0) return false;
        ensureSpace(length + delta);
        if (index < length) System.arraycopy(items, index, items, index + delta, length - index);
        int pos = index;
        for (E x : c) {
            items[pos++] = x;
        }
        length += delta;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int dst = 0;
        for (int src = 0; src < length; src++) {
            if (!c.contains(items[src])) items[dst++] = items[src];
        }
        if (dst == length) return false;
        Arrays.fill(items, dst, length, null);
        length = dst;
        return true;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int dst = 0;
        for (int src = 0; src < length; src++) {
            if (c.contains(items[src])) items[dst++] = items[src];
        }
        if (dst == length) return false;
        Arrays.fill(items, dst, length, null);
        length = dst;
        return true;
    }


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
        return Arrays.copyOf(items, length);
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
