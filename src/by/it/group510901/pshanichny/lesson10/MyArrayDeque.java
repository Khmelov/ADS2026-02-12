package by.it.group510901.pshanichny.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {
    private int head;
    private int count;
    private E[] array;

    public MyArrayDeque() {
        array = (E[]) new Object[10];
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public String toString() {
        String result = "[";
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                result += ", " + array[(head + i) % array.length];
            } else {
                result += (array[(head + i) % array.length]);
            }
        }
        return result + "]";
    }

    private void resize() {
        E[] bigger = (E[]) new Object[array.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = array[(head + i) % array.length];
        }
        array = bigger;
        head = 0;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        if (count == array.length) {
            resize();
        }
        head = (head - 1 + array.length) % array.length;
        array[head] = element;
        count++;
    }

    @Override
    public void addLast(E element) {
        if (count == array.length) {
            resize();
        }
        array[(head + count) % array.length] = element;
        count++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (count == 0) {
            throw new NoSuchElementException();
        }
        return array[head];
    }

    @Override
    public E getLast() {
        if (count == 0) {
            throw new NoSuchElementException();
        }
        return array[(head + count - 1) % array.length];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (count == 0) {
            return null;
        }
        E result = array[head];
        array[head] = null;
        head = (head + 1) % array.length;
        count--;
        return result;
    }

    @Override
    public E pollLast() {
        if (count == 0) {
            return null;
        }
        int last = (head + count - 1) % array.length;
        E result = array[last];
        array[last] = null;
        count--;
        return result;
    }

    // заглушки для остальных методов

    @Override
    public boolean offer(E e) {
        return false;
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
    public E remove() {
        return null;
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
    public boolean removeFirstOccurrence(Object o) {
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        return false;
    }

    @Override
    public E peek() {
        return null;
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
    public void push(E e) {
    }

    @Override
    public E pop() {
        return null;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public void clear() {
    }

    @Override
    public boolean contains(Object o) {
        return false;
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
    public Object[] toArray() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Iterator<E> descendingIterator() {
        return null;
    }
}
