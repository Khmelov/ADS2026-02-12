package by.it.group551003.hirzhon.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListA<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] storage = new Object[10];
    private int count = 0;

    private void growIfNeeded(int required) {
        if (required <= storage.length) return;
        int nextCap = storage.length + (storage.length >> 1) + 1;
        if (nextCap < required) nextCap = required;
        Object[] expanded = new Object[nextCap];
        System.arraycopy(storage, 0, expanded, 0, count);
        storage = expanded;
    }

    private void checkElementIndex(int idx) {
        if (idx < 0 || idx >= count) throw new IndexOutOfBoundsException("Index " + idx + " out of bounds for length " + count);
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(", ");
            sb.append(storage[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    @Override
    public boolean add(E e) {
        growIfNeeded(count + 1);
        storage[count++] = e;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkElementIndex(index);
        E removed = (E) storage[index];
        int tail = count - index - 1;
        if (tail > 0) System.arraycopy(storage, index + 1, storage, index, tail);
        storage[--count] = null;
        return removed;
    }

    @Override
    public int size() {
        return count;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > count) throw new IndexOutOfBoundsException("Index " + index + " out of bounds for length " + count);
        growIfNeeded(count + 1);
        int shift = count - index;
        if (shift > 0) System.arraycopy(storage, index, storage, index + 1, shift);
        storage[index] = element;
        count++;
    }

    @Override
    public boolean remove(Object o) {
        int pos = indexOf(o);
        if (pos < 0) return false;
        remove(pos);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        checkElementIndex(index);
        E prev = (E) storage[index];
        storage[index] = element;
        return prev;
    }


    @Override
    public boolean isEmpty() {
        return count == 0;
    }


    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            storage[i] = null;
        }
        count = 0;
    }

    @Override
    public int indexOf(Object o) {
        if (o == null) {
            for (int i = 0; i < count; i++) {
                if (storage[i] == null) return i;
            }
        } else {
            for (int i = 0; i < count; i++) {
                if (o.equals(storage[i])) return i;
            }
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkElementIndex(index);
        return (E) storage[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        if (o == null) {
            for (int i = count - 1; i >= 0; i--) {
                if (storage[i] == null) return i;
            }
        } else {
            for (int i = count - 1; i >= 0; i--) {
                if (o.equals(storage[i])) return i;
            }
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E item : c) {
            add(item);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > count) throw new IndexOutOfBoundsException("Index " + index + " out of bounds for length " + count);
        int added = c.size();
        if (added == 0) return false;
        growIfNeeded(count + added);
        int tail = count - index;
        if (tail > 0) System.arraycopy(storage, index, storage, index + added, tail);
        int cursor = index;
        for (E item : c) {
            storage[cursor++] = item;
        }
        count += added;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int writeIdx = 0;
        for (int readIdx = 0; readIdx < count; readIdx++) {
            if (!c.contains(storage[readIdx])) {
                storage[writeIdx++] = storage[readIdx];
            } else {
                changed = true;
            }
        }
        for (int i = writeIdx; i < count; i++) {
            storage[i] = null;
        }
        count = writeIdx;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int writeIdx = 0;
        for (int readIdx = 0; readIdx < count; readIdx++) {
            if (c.contains(storage[readIdx])) {
                storage[writeIdx++] = storage[readIdx];
            } else {
                changed = true;
            }
        }
        for (int i = writeIdx; i < count; i++) {
            storage[i] = null;
        }
        count = writeIdx;
        return changed;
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
        Object[] copy = new Object[count];
        System.arraycopy(storage, 0, copy, 0, count);
        return copy;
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
