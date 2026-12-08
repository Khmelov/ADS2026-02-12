package by.it.group510902.kozak.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;


public class MyArrayDeque<E> implements Deque<E> {

    private E[] elements;
    private int head;
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[10];
        head = 0;
        size = 0;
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
        result.append("]");
        return result.toString();
    }

    // Увеличение массива при заполнении
    @SuppressWarnings("unchecked")
    private void grow() {
        E[] newElements = (E[]) new Object[elements.length * 2];

        for (int i = 0; i < size; i++) {
            newElements[i] = elements[(head + i) % elements.length];
        }

        elements = newElements;
        head = 0;
    }

    // Добавление в конец
    @Override
    public void addLast(E element) {
        if (element == null) {
            throw new NullPointerException();
        }

        if (size == elements.length) {
            grow();
        }

        int tail = (head + size) % elements.length;
        elements[tail] = element;
        size++;
    }


    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }


    @Override
    public void addFirst(E element) {
        if (element == null) {
            throw new NullPointerException();
        }

        if (size == elements.length) {
            grow();
        }

        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }


    @Override
    public E getFirst() {
        if (size == 0) {
            throw new java.util.NoSuchElementException();
        }
        return elements[head];
    }


    @Override
    public E getLast() {
        if (size == 0) {
            throw new java.util.NoSuchElementException();
        }

        int tail = (head + size - 1) % elements.length;
        return elements[tail];
    }

    // element() возвращает первый элемент
    @Override
    public E element() {
        return getFirst();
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

        if (size == 0) {
            head = 0;
        }

        return result;
    }


    @Override
    public E poll() {
        return pollFirst();
    }


    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }

        int tail = (head + size - 1) % elements.length;
        E result = elements[tail];
        elements[tail] = null;
        size--;

        if (size == 0) {
            head = 0;
        }

        return result;
    }



    @Override public boolean offerFirst(E e) { throw new UnsupportedOperationException(); }
    @Override public boolean offerLast(E e) { throw new UnsupportedOperationException(); }
    @Override public E removeFirst() { throw new UnsupportedOperationException(); }
    @Override public E removeLast() { throw new UnsupportedOperationException(); }
    @Override public E peekFirst() { throw new UnsupportedOperationException(); }
    @Override public E peekLast() { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean offer(E e) { throw new UnsupportedOperationException(); }
    @Override public E remove() { throw new UnsupportedOperationException();    }
    @Override public E peek() { throw new UnsupportedOperationException(); }
    @Override public void push(E e) { throw new UnsupportedOperationException(); }
    @Override public E pop() { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public void clear() {
        for (int i = 0; i < size; i++) {
            elements[(head + i) % elements.length] = null;
        }
        head = 0;
        size = 0;
    }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}


