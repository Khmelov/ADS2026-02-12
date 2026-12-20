package by.it.group551004.kapusta.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;
        Node(Node<E> prev, E item, Node<E> next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;


    @Override
    public boolean add(E element) { // как LinkedList.add -> в конец
        addLast(element);
        return true;
    }

    public E remove(int index) {
        checkElementIndex(index);
        return unlink(node(index));
    }

    @Override
    public boolean remove(Object o) {
        for (Node<E> x = first; x != null; x = x.next) {
            if (o == null ? x.item == null : o.equals(x.item)) {
                unlink(x);
                return true;
            }
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void addFirst(E element) {
        Node<E> f = first;
        Node<E> newNode = new Node<>(null, element, f);
        first = newNode;
        if (f == null) last = newNode;
        else f.prev = newNode;
        size++;
    }

    @Override
    public void addLast(E element) {
        Node<E> l = last;
        Node<E> newNode = new Node<>(l, element, null);
        last = newNode;
        if (l == null) first = newNode;
        else l.next = newNode;
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        Node<E> f = first;
        if (f == null) throw new NoSuchElementException();
        return f.item;
    }

    @Override
    public E getLast() {
        Node<E> l = last;
        if (l == null) throw new NoSuchElementException();
        return l.item;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        Node<E> f = first;
        return (f == null) ? null : unlink(f);
    }

    @Override
    public E pollLast() {
        Node<E> l = last;
        return (l == null) ? null : unlink(l);
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        Node<E> x = first;
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(String.valueOf(x.item));
            x = x.next;
        }
        sb.append(']');
        return sb.toString();
    }

    // ----------- внутренние -----------

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
    }

    private Node<E> node(int index) {
        if (index < (size >> 1)) {
            Node<E> x = first;
            for (int i = 0; i < index; i++) x = x.next;
            return x;
        } else {
            Node<E> x = last;
            for (int i = size - 1; i > index; i--) x = x.prev;
            return x;
        }
    }

    private E unlink(Node<E> x) {
        E element = x.item;
        Node<E> next = x.next;
        Node<E> prev = x.prev;

        if (prev == null) first = next;
        else prev.next = next;

        if (next == null) last = prev;
        else next.prev = prev;

        x.item = null;
        x.prev = null;
        x.next = null;

        size--;
        return element;
    }

    @Override public boolean isEmpty() { return size == 0; }

    @Override public boolean offer(E e) { return offerLast(e); }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }

    @Override public E remove() { E x = pollFirst(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E removeFirst() { E x = pollFirst(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E removeLast() { E x = pollLast(); if (x == null) throw new NoSuchElementException(); return x; }

    @Override public E peek() { return peekFirst(); }
    @Override public E peekFirst() { return first == null ? null : first.item; }
    @Override public E peekLast() { return last == null ? null : last.item; }

    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public boolean contains(Object o) {
        for (Node<E> x = first; x != null; x = x.next)
            if (o == null ? x.item == null : o.equals(x.item)) return true;
        return false;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) { return remove(o); }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> x = last; x != null; x = x.prev) {
            if (o == null ? x.item == null : o.equals(x.item)) {
                unlink(x);
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        Node<E> x = first;
        while (x != null) {
            Node<E> next = x.next;
            x.item = null; x.prev = null; x.next = null;
            x = next;
        }
        first = last = null;
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Node<E> x = first;
            @Override public boolean hasNext() { return x != null; }
            @Override public E next() {
                if (x == null) throw new NoSuchElementException();
                E val = x.item;
                x = x.next;
                return val;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            Node<E> x = last;
            @Override public boolean hasNext() { return x != null; }
            @Override public E next() {
                if (x == null) throw new NoSuchElementException();
                E val = x.item;
                x = x.prev;
                return val;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Node<E> x = first; x != null; x = x.next) a[i++] = x.item;
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            @SuppressWarnings("unchecked")
            T[] b = (T[]) new Object[size];
            a = b;
        }
        int i = 0;
        for (Node<E> x = first; x != null; x = x.next) a[i++] = (T) x.item;
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { addLast(e); changed = true; }
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean changed = false;
        Node<E> x = first;
        while (x != null) {
            Node<E> next = x.next;
            if (c.contains(x.item)) { unlink(x); changed = true; }
            x = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean changed = false;
        Node<E> x = first;
        while (x != null) {
            Node<E> next = x.next;
            if (!c.contains(x.item)) { unlink(x); changed = true; }
            x = next;
        }
        return changed;
    }
}