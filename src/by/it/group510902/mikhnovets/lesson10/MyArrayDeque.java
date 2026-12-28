package by.it.group510902.mikhnovets.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

@SuppressWarnings("unchecked")
public class MyArrayDeque<E> implements Deque<E> {
    private E[] elements = (E[]) new Object[16];
    private int head = 0;
    private int size = 0;

    private int idx(int i) {
        return (head + i) % elements.length;
    }

    private void ensureCapacity() {
        if (size == elements.length) {
            E[] newArr = (E[]) new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newArr[i] = elements[idx(i)];
            }
            elements = newArr;
            head = 0;
        }
    }

    private void checkNotEmpty() {
        if (size == 0) throw new RuntimeException("NoSuchElement");
    }

    private void removeAt(int i) {
        for(int j = i; j < size - 1; j++) {
            elements[idx(j)] = elements[idx(j+1)];
        }
        elements[idx(size - 1)] = null;
        size--;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for(int i = 0; i < size; i++) {
            sb.append(elements[idx(i)]);
            if(i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity();
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        if(e == null) throw new NullPointerException();
        ensureCapacity();
        elements[idx(size)] = e;
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        checkNotEmpty();
        return elements[head];
    }

    @Override
    public E getLast() {
        checkNotEmpty();
        return elements[idx(size - 1)];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E e = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return e;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        int last = idx(size - 1);
        E e = elements[last];
        elements[last] = null;
        size--;
        return e;
    }

    /////////////////////////////////////////////////////////////////////////
    //////        Остальные методы интерфейса Deque / Collection      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E removeFirst() {
        checkNotEmpty();
        return pollFirst();
    }

    @Override
    public E removeLast() {
        checkNotEmpty();
        return pollLast();
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : elements[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : elements[idx(size - 1)];
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < size; i++) {
            if (o != null && o.equals(elements[idx(i)])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        //удаление последнего въождения
        for (int i = size - 1; i >= 0; i--) {
            if (o != null && o.equals(elements[idx(i)])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean offer(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[idx(i)])) return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[idx(i)] = null;
        }
        head = 0;
        size = 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            addLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return bulkRemove(c, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return bulkRemove(c, false);
    }

    private boolean bulkRemove(Collection<?> c, boolean removeIfContained) {
        int w = 0;
        for (int r = 0; r < size; r++) {
            E e = elements[idx(r)];
            if (c.contains(e) != removeIfContained) {
                elements[idx(w++)] = e;
            }
        }
        boolean changed = (w != size);
        for (int i = w; i < size; i++) {
            elements[idx(i)] = null;
        }
        size = w;
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[idx(i)];
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) elements[idx(i)];
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new RuntimeException("NoSuchElement");
                return elements[idx(cursor++)];
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private int cursor = size - 1;

            @Override
            public boolean hasNext() {
                return cursor >= 0;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new RuntimeException("NoSuchElement");
                return elements[idx(cursor--)];
            }
        };
    }
}
