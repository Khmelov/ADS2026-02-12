package by.it.group551001.bolbas.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Реализация Deque<E> на основе кольцевого буфера (circular array),
 * без использования других коллекций стандартной библиотеки.
 */
public class MyArrayDeque<E> implements Deque<E> {

    private Object[] elements;
    private int head;   // индекс первого элемента
    private int count;  // количество элементов

    public MyArrayDeque() {
        elements = new Object[8];
        head = 0;
        count = 0;
    }

    private int cap() {
        return elements.length;
    }

    // индекс в массиве для логической позиции offset (0 = первый элемент)
    private int indexOf(int offset) {
        return (head + offset) & (cap() - 1);
    }

    @SuppressWarnings("unchecked")
    private E get(int offset) {
        return (E) elements[indexOf(offset)];
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private void ensureCapacity() {
        if (count == cap()) {
            Object[] newArr = new Object[cap() * 2];
            for (int i = 0; i < count; i++) {
                newArr[i] = elements[indexOf(i)];
            }
            elements = newArr;
            head = 0;
        }
    }

    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity();
        head = (head - 1 + cap()) & (cap() - 1);
        elements[head] = e;
        count++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity();
        elements[indexOf(count)] = e;
        count++;
    }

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
        if (count == 0) throw new NoSuchElementException();
        return pollFirst();
    }

    @Override
    public E removeLast() {
        if (count == 0) throw new NoSuchElementException();
        return pollLast();
    }

    @Override
    public E pollFirst() {
        if (count == 0) return null;
        E result = get(0);
        elements[head] = null;
        head = (head + 1) & (cap() - 1);
        count--;
        return result;
    }

    @Override
    public E pollLast() {
        if (count == 0) return null;
        int idx = indexOf(count - 1);
        E result = get(count - 1);
        elements[idx] = null;
        count--;
        return result;
    }

    @Override
    public E getFirst() {
        if (count == 0) throw new NoSuchElementException();
        return get(0);
    }

    @Override
    public E getLast() {
        if (count == 0) throw new NoSuchElementException();
        return get(count - 1);
    }

    @Override
    public E peekFirst() {
        return count == 0 ? null : get(0);
    }

    @Override
    public E peekLast() {
        return count == 0 ? null : get(count - 1);
    }

    private void removeAt(int offset) {
        if (offset < count - offset - 1) {
            for (int i = offset; i > 0; i--) {
                elements[indexOf(i)] = elements[indexOf(i - 1)];
            }
            elements[head] = null;
            head = (head + 1) & (cap() - 1);
        } else {
            for (int i = offset; i < count - 1; i++) {
                elements[indexOf(i)] = elements[indexOf(i + 1)];
            }
            elements[indexOf(count - 1)] = null;
        }
        count--;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < count; i++) {
            if (eq(get(i), o)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = count - 1; i >= 0; i--) {
            if (eq(get(i), o)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E element() {
        return getFirst();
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
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < count; i++) {
            if (eq(get(i), o)) return true;
        }
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int idx = 0;

            @Override
            public boolean hasNext() {
                return idx < count;
            }

            @Override
            public E next() {
                if (idx >= count) throw new NoSuchElementException();
                return get(idx++);
            }

            @Override
            public void remove() {
                removeAt(--idx);
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            int idx = count - 1;

            @Override
            public boolean hasNext() {
                return idx >= 0;
            }

            @Override
            public E next() {
                if (idx < 0) throw new NoSuchElementException();
                return get(idx--);
            }

            @Override
            public void remove() {
                removeAt(idx + 1);
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[count];
        for (int i = 0; i < count; i++) result[i] = get(i);
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < count) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), count);
        }
        for (int i = 0; i < count; i++) {
            a[i] = (T) get(i);
        }
        if (a.length > count) a[count] = null;
        return a;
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
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            elements[indexOf(i)] = null;
        }
        head = 0;
        count = 0;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(", ");
            sb.append(get(i));
        }
        sb.append("]");
        return sb.toString();
    }
}
