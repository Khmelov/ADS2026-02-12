package by.it.group551002.sikorski.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ListC<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] items = new Object[10];
    private int count = 0;

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity <= items.length)
            return;
        int newCapacity = items.length + (items.length >> 1) + 1;
        if (newCapacity < minCapacity)
            newCapacity = minCapacity;
        Object[] copy = new Object[newCapacity];
        for (int i = 0; i < count; i++)
            copy[i] = items[i];
        items = copy;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= count)
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + count);
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            if (i > 0)
                out.append(", ");
            out.append(items[i]);
        }
        return out.append("]").toString();
    }

    @Override
    public boolean add(E e) {
        ensureCapacity(count + 1);
        items[count++] = e;
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        E old = (E) items[index];
        for (int i = index; i < count - 1; i++)
            items[i] = items[i + 1];
        items[--count] = null;
        return old;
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
        if (index < 0 || index > count)
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + count);
        ensureCapacity(count + 1);
        for (int i = count; i > index; i--)
            items[i] = items[i - 1];
        items[index] = element;
        count++;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index < 0)
            return false;
        remove(index);
        return true;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        E old = (E) items[index];
        items[index] = element;
        return old;
    }


    @Override
    public boolean isEmpty() {
        return count == 0;
    }


    @Override
    public void clear() {
        for (int i = 0; i < count; i++)
            items[i] = null;
        count = 0;
    }

    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < count; i++)
            if (eq(items[i], o))
                return i;
        return -1;
    }

    @Override
    public E get(int index) {
        checkIndex(index);
        return (E) items[index];
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        for (int i = count - 1; i >= 0; i--)
            if (eq(items[i], o))
                return i;
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o))
                return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > count)
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + count);
        Object[] added = c.toArray();
        if (added.length == 0)
            return false;
        ensureCapacity(count + added.length);
        for (int i = count - 1; i >= index; i--)
            items[i + added.length] = items[i];
        for (int i = 0; i < added.length; i++)
            items[index + i] = added[i];
        count += added.length;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;
        for (int i = 0; i < count; i++) {
            if (c.contains(items[i]))
                changed = true;
            else
                items[write++] = items[i];
        }
        for (int i = write; i < count; i++)
            items[i] = null;
        count = write;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;
        for (int i = 0; i < count; i++) {
            if (c.contains(items[i]))
                items[write++] = items[i];
            else
                changed = true;
        }
        for (int i = write; i < count; i++)
            items[i] = null;
        count = write;
        return changed;
    }


    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > count || fromIndex > toIndex)
            throw new IndexOutOfBoundsException("fromIndex: " + fromIndex + ", toIndex: " + toIndex);
        ListC<E> result = new ListC<>();
        for (int i = fromIndex; i < toIndex; i++)
            result.add((E) items[i]);
        return result;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        if (index < 0 || index > count)
            throw new IndexOutOfBoundsException("index: " + index);
        return new ListIterator<E>() {
            private int cursor = index;
            private int lastRet = -1;

            @Override
            public boolean hasNext() {
                return cursor < count;
            }

            @Override
            public E next() {
                if (cursor >= count)
                    throw new NoSuchElementException();
                lastRet = cursor;
                return (E) items[cursor++];
            }

            @Override
            public boolean hasPrevious() {
                return cursor > 0;
            }

            @Override
            public E previous() {
                if (cursor <= 0)
                    throw new NoSuchElementException();
                lastRet = --cursor;
                return (E) items[cursor];
            }

            @Override
            public int nextIndex() {
                return cursor;
            }

            @Override
            public int previousIndex() {
                return cursor - 1;
            }

            @Override
            public void remove() {
                if (lastRet < 0)
                    throw new IllegalStateException();
                ListC.this.remove(lastRet);
                cursor = lastRet;
                lastRet = -1;
            }

            @Override
            public void set(E e) {
                if (lastRet < 0)
                    throw new IllegalStateException();
                ListC.this.set(lastRet, e);
            }

            @Override
            public void add(E e) {
                ListC.this.add(cursor++, e);
                lastRet = -1;
            }
        };
    }

    @Override
    public ListIterator<E> listIterator() {
        return listIterator(0);
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < count)
            a = (T[]) new Object[count];
        for (int i = 0; i < count; i++)
            a[i] = (T) items[i];
        if (a.length > count)
            a[count] = null;
        return a;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[count];
        for (int i = 0; i < count; i++)
            result[i] = items[i];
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
        return new Iterator<E>() {
            private int cursor = 0;
            private int lastRet = -1;

            @Override
            public boolean hasNext() {
                return cursor < count;
            }

            @Override
            public E next() {
                if (cursor >= count)
                    throw new NoSuchElementException();
                lastRet = cursor;
                return (E) items[cursor++];
            }

            @Override
            public void remove() {
                if (lastRet < 0)
                    throw new IllegalStateException();
                ListC.this.remove(lastRet);
                cursor = lastRet;
                lastRet = -1;
            }
        };
    }

}
