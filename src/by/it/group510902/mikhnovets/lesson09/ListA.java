package by.it.group510902.mikhnovets.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListA<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    private Object[] elements = new Object[10];
    private int size = 0;

    private void ensureCapacity(int minCapacity) {
        if(minCapacity > elements.length) {
            int newCapacity = elements.length*2;
            if(newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }
            Object[] newArr = new Object[newCapacity];
            for(int i = 0; i < size; i++) {
                newArr[i] = elements[i];
            }
            elements = newArr;
        }
    }

    private void checkIndex(int index) {
        if(index < 0 || index >= size) throw new RuntimeException("IndexOutOfBounds");
    }

    private void checkIndexForAdd(int index) {
        if(index < 0 || index > size) throw new RuntimeException("IndexOutOfBounds");
    }

    @Override
    public String toString() {
        String result = "[";
        for(int i = 0; i < size; i++) {
            result += elements[i];
            if(i < size - 1) result += ", ";
        }
        return result + "]";
    }

    @Override
    public boolean add(E e) {
        ensureCapacity(size + 1);
        elements[size++] = e;
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        E old = (E) elements[index];
        for(int i = index; i < size - 1; i++) {
            elements[i] = elements[i+1];
        }
        elements[--size] = null;
        return old;
    }

    @Override
    public int size() {
        return size;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        ensureCapacity(size + 1);
        for(int i = size; i > index; i--) {
            elements[i] = elements[i-1];
        }
        elements[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexOf(o);
        if (idx == -1) return false;
        remove(idx);
        return true;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        E old = (E) elements[index];
        elements[index] = element;
        return old;
    }


    @Override
    public boolean isEmpty() {
        return size==0;
    }


    @Override
    public void clear() {
        for(int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? elements[i] == null : o.equals(elements[i]))
                return i;
        }
        return -1;
    }

    @Override
    public E get(int index) {
        checkIndex(index);
        return (E) elements[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        for(int i = size - 1; i >= 0; i--) {
            if(o == null ? elements[i] == null : o.equals(elements[i])) return i;
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for(Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for(E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        checkIndexForAdd(index);
        boolean changed = false;
        for (E e : c) { add(index++, e); changed = true; }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (c.contains(elements[i])) { remove(i); changed = true; }
            else i++;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (!c.contains(elements[i])) { remove(i); changed = true; }
            else i++;
        }
        return changed;
    }


    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex)
            throw new RuntimeException("IndexOutOfBounds");
        ListA<E> sub = new ListA<>();
        for (int i = fromIndex; i < toIndex; i++) sub.add(get(i));
        return sub;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return new ListAIterator(index);
    }

    @Override
    public ListIterator<E> listIterator() {
        return new ListAIterator(0);
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) throw new RuntimeException("Array too small");
        for (int i = 0; i < size; i++) a[i] = (T) elements[i];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[i];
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
        return new ListAIterator(0);
    }
    private class ListAIterator implements ListIterator<E> {
        private int cursor;
        private int lastRet = -1;

        ListAIterator(int index) { this.cursor = index; }

        @Override public boolean hasNext() { return cursor < size; }

        @Override public E next() {
            if (!hasNext()) throw new RuntimeException("NoSuchElement");
            lastRet = cursor;
            return get(cursor++);
        }

        @Override public boolean hasPrevious() { return cursor > 0; }

        @Override public E previous() {
            if (!hasPrevious()) throw new RuntimeException("NoSuchElement");
            lastRet = --cursor;
            return get(cursor);
        }

        @Override public int nextIndex() { return cursor; }
        @Override public int previousIndex() { return cursor - 1; }

        @Override public void remove() {
            if (lastRet < 0) throw new RuntimeException("IllegalState");
            ListA.this.remove(lastRet);
            if (lastRet < cursor) cursor--;
            lastRet = -1;
        }

        @Override public void set(E e) {
            if (lastRet < 0) throw new RuntimeException("IllegalState");
            ListA.this.set(lastRet, e);
        }

        @Override public void add(E e) {
            ListA.this.add(cursor++, e);
            lastRet = -1;
        }
    }

}
