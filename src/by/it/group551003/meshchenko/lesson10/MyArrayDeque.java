package by.it.group551003.meshchenko.lesson10;

import java.util.*;

public class MyArrayDeque<E> implements Deque<E> {
    private Object[] elements;
    private int head;
    private int tail;
    private int size;

    public MyArrayDeque() {
        elements = new Object[10];
        head = 0;
        tail = 0;
        size = 0;
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCapacity = elements.length + (elements.length >> 1) + 1;
            if (newCapacity < minCapacity)
                newCapacity = minCapacity;
            Object[] newElements = new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[(head + i) % elements.length];
            }
            elements = newElements;
            head = 0;
            tail = size;
        }
    }

    @Override
    public String toString() {
        if (size == 0)
            return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(elements[(head + i) % elements.length]);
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
        ensureCapacity(size + 1);
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = e;
        size++;
    }

    @Override
    public void addLast(E e) {
        ensureCapacity(size + 1);
        elements[tail] = e;
        tail = (tail + 1) % elements.length;
        size++;
    }

    @Override
    public E element() {
        if (size == 0)
            throw new NoSuchElementException();
        return (E) elements[head];
    }

    @Override
    public E getFirst() {
        if (size == 0)
            throw new NoSuchElementException();
        return (E) elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0)
            throw new NoSuchElementException();
        return (E) elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0)
            return null;
        E result = (E) elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0)
            return null;
        tail = (tail - 1 + elements.length) % elements.length;
        E result = (E) elements[tail];
        elements[tail] = null;
        size--;
        return result;
    }

    @Override public boolean offer(E e) {
        return add(e);
    }

    @Override public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override public E remove() {
        return removeFirst();
    }

    @Override public E removeFirst() {
        E e = pollFirst();
        if (e == null)
            throw new NoSuchElementException();
        return e;
    }

    @Override public E removeLast() {
        E e = pollLast();
        if (e == null)
            throw new NoSuchElementException();
        return e;
    }

    @Override public E peek() {
        return peekFirst();
    }

    @Override public E peekFirst() {
        return size == 0 ? null : getFirst();
    }

    @Override public E peekLast() {
        return size == 0 ? null : getLast();
    }

    @Override public boolean removeFirstOccurrence(Object o) {
        return false;
    }

    @Override public boolean removeLastOccurrence(Object o) {
        return false;
    }

    @Override public void push(E e) {
        addFirst(e);
    }

    @Override public E pop() {
        return removeFirst();
    }

    @Override public boolean remove(Object o) {
        return false;
    }

    @Override public boolean contains(Object o) {
        return false;
    }

    @Override public boolean isEmpty() {
        return size == 0;
    }

    @Override public Iterator<E> iterator() {
        return null;
    }

    @Override public Iterator<E> descendingIterator() {
        return null;
    }

    @Override public Object[] toArray() {
        return new Object[0];
    }

    @Override public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override public void clear() { }
}