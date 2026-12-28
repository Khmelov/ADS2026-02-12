package by.it.group551004.khalyavkina.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ListB<E> implements List<E> {
    private Object[] data = new Object[10];
    private int size = 0;

    private void ensureCapacity(int required) {
        if (required <= data.length) return;
        int capacity = Math.max(required, data.length * 2);
        Object[] newData = new Object[capacity];
        System.arraycopy(data, 0, newData, 0, size);
        data = newData;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
    }

    private void checkPosition(int index) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException(index);
    }

    private boolean equal(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) result.append(", ");
            result.append(data[i]);
        }
        return result.append("]").toString();
    }

    @Override
    public boolean add(E e) {
        ensureCapacity(size + 1);
        data[size++] = e;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkIndex(index);
        E old = (E) data[index];
        System.arraycopy(data, index + 1, data, index, size - index - 1);
        data[--size] = null;
        return old;
    }

    @Override
    public int size() { return size; }

    @Override
    public void add(int index, E element) {
        checkPosition(index);
        ensureCapacity(size + 1);
        System.arraycopy(data, index, data, index + 1, size - index);
        data[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index < 0) return false;
        remove(index);
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        checkIndex(index);
        E old = (E) data[index];
        data[index] = element;
        return old;
    }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) data[i] = null;
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) if (equal(o, data[i])) return i;
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkIndex(index);
        return (E) data[index];
    }

    @Override
    public boolean contains(Object o) { return indexOf(o) >= 0; }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = size - 1; i >= 0; i--) if (equal(o, data[i])) return i;
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object value : c) if (!contains(value)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return addAll(size, c);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean addAll(int index, Collection<? extends E> c) {
        checkPosition(index);
        Object[] elements = c.toArray();
        if (elements.length == 0) return false;
        ensureCapacity(size + elements.length);
        System.arraycopy(data, index, data, index + elements.length, size - index);
        System.arraycopy(elements, 0, data, index, elements.length);
        size += elements.length;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size;) {
            if (c.contains(data[i])) { remove(i); changed = true; }
            else i++;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size;) {
            if (!c.contains(data[i])) { remove(i); changed = true; }
            else i++;
        }
        return changed;
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex)
            throw new IndexOutOfBoundsException();
        List<E> result = new ListB<>();
        for (int i = fromIndex; i < toIndex; i++) result.add(get(i));
        return result;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        checkPosition(index);
        return new ListIterator<E>() {
            private int cursor = index;
            private int last = -1;

            public boolean hasNext() { return cursor < size; }
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                last = cursor;
                return get(cursor++);
            }
            public boolean hasPrevious() { return cursor > 0; }
            public E previous() {
                if (!hasPrevious()) throw new NoSuchElementException();
                last = --cursor;
                return get(cursor);
            }
            public int nextIndex() { return cursor; }
            public int previousIndex() { return cursor - 1; }
            public void remove() {
                if (last < 0) throw new IllegalStateException();
                ListB.this.remove(last);
                if (last < cursor) cursor--;
                last = -1;
            }
            public void set(E e) {
                if (last < 0) throw new IllegalStateException();
                ListB.this.set(last, e);
            }
            public void add(E e) {
                ListB.this.add(cursor++, e);
                last = -1;
            }
        };
    }

    @Override
    public ListIterator<E> listIterator() { return listIterator(0); }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(
                a.getClass().getComponentType(), size);
        System.arraycopy(data, 0, result, 0, size);
        if (result.length > size) result[size] = null;
        return result;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        System.arraycopy(data, 0, result, 0, size);
        return result;
    }

    @Override
    public Iterator<E> iterator() { return listIterator(); }
}
// плюс удаление по значению, вставка в середину, замена, проверка на пустоту, очистка, поиск, получение по индексу.