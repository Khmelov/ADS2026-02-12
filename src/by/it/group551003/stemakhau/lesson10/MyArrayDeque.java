package by.it.group551003.stemakhau.lesson10;

import java.util.Deque;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private E[] elements;
    private int size;
    private int head;
    private int tail;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[10];
    }

    private void grow() {
        @SuppressWarnings("unchecked")
        E[] newElements = (E[]) new Object[elements.length * 2];

        for (int i = 0; i < size; i++) {
            newElements[i] = elements[(head + i) % elements.length];
        }

        elements = newElements;
        head = 0;
        tail = size;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                result.append(", ");
            }
            result.append(elements[(head + i) % elements.length]);
        }
        return result.append("]").toString();
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        if (size == elements.length) {
            grow();
        }

        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        if (size == elements.length) {
            grow();
        }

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
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) {
            return null;
        }

        E result = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;

        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }

        tail = (tail - 1 + elements.length) % elements.length;
        E result = elements[tail];
        elements[tail] = null;
        size--;

        return result;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public boolean offerFirst(E element) {
        addFirst(element);
        return true;
    }

    @Override
    public boolean offerLast(E element) {
        addLast(element);
        return true;
    }

    @Override
    public E remove() {
        E result = poll();
        if (result == null && size == 0) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E removeFirst() {
        E result = pollFirst();
        if (result == null && size == 0) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E removeLast() {
        E result = pollLast();
        if (result == null && size == 0) {
            throw new NoSuchElementException();
        }
        return result;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : elements[head];
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    public void push(E element) {
        addFirst(element);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (int i = 0; i < size; i++) {
            int index = (head + i) % elements.length;
            if (o == null ? elements[index] == null : o.equals(elements[index])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (int i = size - 1; i >= 0; i--) {
            int index = (head + i) % elements.length;
            if (o == null ? elements[index] == null : o.equals(elements[index])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    private void removeAt(int position) {
        for (int i = position; i < size - 1; i++) {
            elements[(head + i) % elements.length] =
                    elements[(head + i + 1) % elements.length];
        }

        tail = (tail - 1 + elements.length) % elements.length;
        elements[tail] = null;
        size--;
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            E element = elements[(head + i) % elements.length];
            if (o == null ? element == null : o.equals(element)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public java.util.Iterator<E> iterator() {
        return new java.util.Iterator<E>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return elements[(head + index++) % elements.length];
            }
        };
    }

    @Override
    public java.util.Iterator<E> descendingIterator() {
        return new java.util.Iterator<E>() {
            private int index = size - 1;

            @Override
            public boolean hasNext() {
                return index >= 0;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return elements[(head + index--) % elements.length];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = elements[(head + i) % elements.length];
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] array) {
        if (array.length < size) {
            array = (T[]) java.lang.reflect.Array.newInstance(
                    array.getClass().getComponentType(), size);
        }

        for (int i = 0; i < size; i++) {
            array[i] = (T) elements[(head + i) % elements.length];
        }

        if (array.length > size) {
            array[size] = null;
        }

        return array;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public boolean addAll(java.util.Collection<? extends E> collection) {
        boolean changed = false;
        for (E element : collection) {
            addLast(element);
            changed = true;
        }
        return changed;
    }

    @Override
    public void clear() {
        while (size > 0) {
            pollFirst();
        }
    }

    @Override
    public boolean containsAll(java.util.Collection<?> collection) {
        for (Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeAll(java.util.Collection<?> collection) {
        boolean changed = false;
        int i = 0;

        while (i < size) {
            if (collection.contains(elements[(head + i) % elements.length])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }

        return changed;
    }

    @Override
    public boolean retainAll(java.util.Collection<?> collection) {
        boolean changed = false;
        int i = 0;

        while (i < size) {
            if (!collection.contains(elements[(head + i) % elements.length])) {
                removeAt(i);
                changed = true;
            } else {
                i++;
            }
        }

        return changed;
    }
}