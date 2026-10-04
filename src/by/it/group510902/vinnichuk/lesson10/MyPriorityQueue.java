package by.it.group510902.vinnichuk.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private E[] elements;
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        this.elements = (E[]) new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        int newCapacity = elements.length * 2;
        E[] newElements = (E[]) new Object[newCapacity];
        System.arraycopy(elements, 0, newElements, 0, size);
        this.elements = newElements;
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        this.size = 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size == elements.length) {
            grow();
        }
        elements[size] = element;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return poll();
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[i])) return true;
        }
        return false;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        E result = elements[0];
        int lastIndex = size - 1;
        E lastElement = elements[lastIndex];
        elements[lastIndex] = null;
        size--;

        if (size > 0) {
            elements[0] = lastElement;
            siftDown(0);
        }
        return result;
    }

    @Override
    public E peek() {
        return (size == 0) ? null : elements[0];
    }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return elements[0];
    }

    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    @SuppressWarnings("unchecked")
    private void siftUp(int index) {
        Comparable<? super E> key = (Comparable<? super E>) elements[index];
        while (index > 0) {
            int parentIndex = (index - 1) >>> 1;
            E parent = elements[parentIndex];
            if (key.compareTo(parent) >= 0) {
                break;
            }
            elements[index] = parent;
            index = parentIndex;
        }
        elements[index] = (E) key;
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int index) {
        Comparable<? super E> key = (Comparable<? super E>) elements[index];
        int half = size >>> 1;
        while (index < half) {
            int childIndex = (index << 1) + 1;
            E child = elements[childIndex];
            int rightIndex = childIndex + 1;

            if (rightIndex < size && ((Comparable<? super E>) child).compareTo(elements[rightIndex]) > 0) {
                childIndex = rightIndex;
                child = elements[childIndex];
            }
            if (key.compareTo(child) <= 0) {
                break;
            }
            elements[index] = child;
            index = childIndex;
        }
        elements[index] = (E) key;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) return false;
        for (Object item : c) {
            add((E) item);
        }
        return true;
    }



    @Override
    @SuppressWarnings("unchecked")
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        int writeIndex = 0;


        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (!c.contains(elements[readIndex])) {
                elements[writeIndex++] = elements[readIndex];
            } else {
                modified = true;
            }
        }

        if (modified) {

            for (int i = writeIndex; i < size; i++) {
                elements[i] = null;
            }
            size = writeIndex;
            heapify();
        }
        return modified;
    }


    @Override
    @SuppressWarnings("unchecked")
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        int writeIndex = 0;


        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (c.contains(elements[readIndex])) {
                elements[writeIndex++] = elements[readIndex];
            } else {
                modified = true;
            }
        }

        if (modified) {
            for (int i = writeIndex; i < size; i++) {
                elements[i] = null;
            }
            size = writeIndex;
            heapify();
        }
        return modified;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }


    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
}
