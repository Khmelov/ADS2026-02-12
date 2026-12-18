package by.it.group551002.zolotenkov.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

public class MyArrayDeque<E> implements Deque<E> {
    private E[] elements;
    private int size = 0;

    public MyArrayDeque(){
        elements = (E[]) new Object[10000];
    }

    @Override
    public String toString() {
        String result;

        int i = 0;

        if (size > 0) {
            result = "[";

            for (; i < size - 1; i++) {
                result += elements[i] + ", ";
            }

            result += elements[i] + "]";
        } else {
            result = "[]";
        }
        return result;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size > 0;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Iterator<E> descendingIterator() {
        return null;
    }

    @Override
    public Deque<E> reversed() {
        return Deque.super.reversed();
    }

    @Override
    public boolean add(E e) {
        elements[size] = e;
        size++;
        return true;
    }

    @Override
    public boolean offer(E e) {
        return false;
    }

    @Override
    public void addFirst(E e) {
        size++;
        System.arraycopy(elements, 0, elements,  1, size - 1);
        elements[0] = e;
    }

    @Override
    public void addLast(E e) {
        elements[size] = e;
        size++;
    }

    @Override
    public boolean offerFirst(E e) {
        return false;
    }

    @Override
    public boolean offerLast(E e) {
        return false;
    }

    @Override
    public E removeFirst() {
        return null;
    }

    @Override
    public E removeLast() {
        return null;
    }

    @Override
    public E element() {
        return elements[0];
    }

    @Override
    public E peek() {
        return null;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public void clear() {

    }

    @Override
    public void push(E e) {

    }

    @Override
    public E pop() {
        return null;
    }

    @Override
    public E getFirst() {
        return elements[0];
    }

    @Override
    public E getLast() {
        if (size > 0) {
        return elements[size-1];
        } else {
            return null;
        }
    }

    @Override
    public E peekFirst() {
        return null;
    }

    @Override
    public E peekLast() {
        return null;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        return false;
    }

    @Override
    public E poll() {
        if (size > 0) {
            E result;
            result = elements[0];
            System.arraycopy(elements, 1, elements, 0, size - 1);
            size--;
            return result;
        } else {
        return null;
        }
    }

    @Override
    public E pollFirst() {
        if (size > 0) {
            E result;
            result = elements[0];
            System.arraycopy(elements, 1, elements, 0, size - 1);
            size--;
            return result;
        } else {
            return null;
        }
    }

    @Override
    public E pollLast() {
        if (size > 0) {
            E result;
            result = elements[size - 1];
            elements[size-1] = null;
            size--;
            return result;
        } else {
            return null;
        }
    }

    @Override
    public E remove() {
        if (size > 0) {
            E result;
            result = elements[0];
            System.arraycopy(elements, 1, elements, 0, size - 1);
            size--;
            return result;
        } else {
            return null;
        }

    }

    @Override
    public boolean remove(Object o) {
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return false;
    }


}
