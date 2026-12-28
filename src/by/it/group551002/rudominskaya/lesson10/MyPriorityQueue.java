package by.it.group551002.rudominskaya.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyPriorityQueue<E> implements java.util.Queue<E> {
    private E[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        this.elements = (E[]) new Object[16];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private int compare(Object a, Object b) {
        return ((Comparable<? super E>) a).compareTo((E) b);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        E[] newElements = (E[]) new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[i];
        }
        this.elements = newElements;
    }

    private void siftUp(int index) {
        E x = elements[index];
        while (index > 0) {
            int parent = (index - 1) >>> 1;
            E p = elements[parent];
            if (compare(x, p) >= 0) break;
            elements[index] = p;
            index = parent;
        }
        elements[index] = x;
    }

    private void siftDown(int index) {
        E x = elements[index];
        int half = size >>> 1;
        while (index < half) {
            int child = (index << 1) + 1;
            int right = child + 1;
            E c = elements[child];
            if (right < size && compare(c, elements[right]) > 0) {
                child = right;
                c = elements[child];
            }
            if (compare(x, c) <= 0) break;
            elements[index] = c;
            index = child;
        }
        elements[index] = x;
    }

    @Override
    public int size() { return this.size; }

    @Override
    public boolean isEmpty() { return this.size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        this.size = 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean offer(Object element) {
        if (element == null) throw new NullPointerException();
        if (size >= elements.length) resize();
        elements[size] = (E) element;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public boolean add(Object element) {
        return offer(element);
    }

    @Override
    public E peek() { return size == 0 ? null : elements[0]; }

    @Override
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return elements[0];
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        int s = --size;
        E result = elements[0];
        E x = elements[s];
        elements[s] = null;
        if (s != 0) {
            elements[0] = x;
            siftDown(0);
        }
        return result;
    }

    @Override
    public E remove() {
        if (size == 0) throw new NoSuchElementException();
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

    private void removeAt(int index) {
        int s = --size;
        if (s == index) {
            elements[index] = null;
        } else {
            E moved = elements[s];
            elements[s] = null;
            elements[index] = moved;
            siftDown(index);
            if (elements[index] == moved) siftUp(index);
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) return false;
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (Object e : c) {
            if (add((E) e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        int w = 0;
        boolean modified = false;
        for (int r = 0; r < size; r++) {
            if (!c.contains(elements[r])) {
                elements[w++] = elements[r];
            } else {
                modified = true;
            }
        }
        if (modified) {
            for (int i = w; i < size; i++) elements[i] = null;
            size = w;
            for (int i = (size >>> 1) - 1; i >= 0; i--) siftDown(i);
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        int w = 0;
        boolean modified = false;
        for (int r = 0; r < size; r++) {
            if (c.contains(elements[r])) {
                elements[w++] = elements[r];
            } else {
                modified = true;
            }
        }
        if (modified) {
            for (int i = w; i < size; i++) elements[i] = null;
            size = w;
            for (int i = (size >>> 1) - 1; i >= 0; i--) siftDown(i);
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

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[i])) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0;
            @Override public boolean hasNext() { return cursor < size; }
            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return elements[cursor++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) result[i] = elements[i];
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            T[] result = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            for (int i = 0; i < size; i++) result[i] = (T) elements[i];
            return result;
        }
        for (int i = 0; i < size; i++) a[i] = (T) elements[i];
        if (a.length > size) a[size] = null;
        return a;
    }
}
