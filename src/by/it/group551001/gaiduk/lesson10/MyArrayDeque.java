package by.it.group551001.gaiduk.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.Collection;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private E[] elements;
    private int head;
    private int tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        head = 0;
        tail = 0;
        size = 0;
    }

    @SuppressWarnings("unchecked")
    public MyArrayDeque(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Initial capacity must be non-negative");
        }
        elements = (E[]) new Object[Math.max(initialCapacity, 1)];
        head = 0;
        tail = 0;
        size = 0;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(elements[(head + i) % elements.length]);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0; // ИСПРАВЛЕНО: было return false;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true; // ИСПРАВЛЕНО: было return false;
    }

    @Override
    public void addFirst(E element) {
        ensureCapacity();
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        ensureCapacity();
        elements[tail] = element;
        tail = (tail + 1) % elements.length;
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException("Deque is empty");
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException("Deque is empty");
        return elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E element = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return element;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        tail = (tail - 1 + elements.length) % elements.length;
        E element = elements[tail];
        elements[tail] = null;
        size--;
        return element;
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            int newCapacity = elements.length * 2;
            E[] newElements = (E[]) new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[(head + i) % elements.length];
            }
            elements = newElements;
            head = 0;
            tail = size;
        }
    }

    @Override
    public boolean offer(E e) { return offerLast(e); }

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
    public E remove() { return removeFirst(); }

    @Override
    public E removeFirst() {
        E element = pollFirst();
        if (element == null) throw new NoSuchElementException("Deque is empty");
        return element;
    }

    @Override
    public E removeLast() {
        E element = pollLast();
        if (element == null) throw new NoSuchElementException("Deque is empty");
        return element;
    }

    @Override
    public E peek() { return peekFirst(); }

    @Override
    public E peekFirst() {
        return size == 0 ? null : elements[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    public boolean remove(Object o) {
        if (size == 0) return false;
        for (int i = 0; i < size; i++) {
            int index = (head + i) % elements.length;
            if (o == null ? elements[index] == null : o.equals(elements[index])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    private void removeAt(int index) {
        if (index == 0) {
            pollFirst();
        } else if (index == size - 1) {
            pollLast();
        } else {
            for (int i = index; i < size - 1; i++) {
                int currentIndex = (head + i) % elements.length;
                int nextIndex = (head + i + 1) % elements.length;
                elements[currentIndex] = elements[nextIndex];
            }
            tail = (tail - 1 + elements.length) % elements.length;
            elements[tail] = null;
            size--;
        }
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            int index = (head + i) % elements.length;
            if (o == null ? elements[index] == null : o.equals(elements[index])) return true;
        }
        return false;
    }

    // ИСПРАВЛЕНО: добавлен метод remove() для поддержки removeAll и retainAll
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int currentIndex = 0;
            private int lastReturnedIndex = -1;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                lastReturnedIndex = currentIndex;
                E element = elements[(head + currentIndex) % elements.length];
                currentIndex++;
                return element;
            }

            @Override
            public void remove() {
                if (lastReturnedIndex == -1) throw new IllegalStateException();
                removeAt(lastReturnedIndex);
                currentIndex = lastReturnedIndex;
                lastReturnedIndex = -1;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[(head + i) % elements.length];
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) a[i] = (T) elements[(head + i) % elements.length];
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) if (!contains(e)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) { add(e); modified = true; }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[(head + i) % elements.length] = null;
        }
        head = 0; tail = 0; size = 0;
    }

    @Override
    public void push(E e) { addFirst(e); }

    @Override
    public E pop() { return removeFirst(); }

    @Override
    public boolean removeFirstOccurrence(Object o) { return remove(o); }

    @Override
    public boolean removeLastOccurrence(Object o) {
        if (size == 0) return false;
        for (int i = size - 1; i >= 0; i--) {
            int index = (head + i) % elements.length;
            if (o == null ? elements[index] == null : o.equals(elements[index])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private int currentIndex = size - 1;
            private int lastReturnedIndex = -1;

            @Override
            public boolean hasNext() {
                return currentIndex >= 0;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                lastReturnedIndex = currentIndex;
                E element = elements[(head + currentIndex) % elements.length];
                currentIndex--;
                return element;
            }

            @Override
            public void remove() {
                if (lastReturnedIndex == -1) throw new IllegalStateException();
                removeAt(lastReturnedIndex);
                currentIndex = lastReturnedIndex - 1;
                lastReturnedIndex = -1;
            }
        };
    }
}