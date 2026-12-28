package by.it.group551002.pukalo.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E value;
        Node<E> prev, next;
        Node(E value) { this.value = value; }
    }

    private Node<E> first, last;
    private int size;

    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        Node<E> n = new Node<>(e);
        n.next = first;
        if (first != null) first.prev = n;
        else last = n;
        first = n;
        size++;
    }

    @Override
    public void addLast(E e) {
        if (e == null) throw new NullPointerException();
        Node<E> n = new Node<>(e);
        n.prev = last;
        if (last != null) last.next = n;
        else first = n;
        last = n;
        size++;
    }

    @Override
    public boolean add(E e) { addLast(e); return true; }
    @Override
    public boolean offer(E e) { addLast(e); return true; }
    @Override
    public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override
    public boolean offerLast(E e) { addLast(e); return true; }

    @Override
    public E removeFirst() {
        E e = pollFirst();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E removeLast() {
        E e = pollLast();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E pollFirst() {
        if (first == null) return null;
        E e = first.value;
        Node<E> n = first.next;
        first.value = null;
        first.next = null;
        first = n;
        if (n != null) n.prev = null;
        else last = null;
        size--;
        return e;
    }

    @Override
    public E pollLast() {
        if (last == null) return null;
        E e = last.value;
        Node<E> p = last.prev;
        last.value = null;
        last.prev = null;
        last = p;
        if (p != null) p.next = null;
        else first = null;
        size--;
        return e;
    }

    @Override
    public E remove() { return removeFirst(); }
    @Override
    public E poll() { return pollFirst(); }
    @Override
    public E element() { return getFirst(); }

    @Override
    public E getFirst() {
        if (first == null) throw new NoSuchElementException();
        return first.value;
    }

    @Override
    public E getLast() {
        if (last == null) throw new NoSuchElementException();
        return last.value;
    }

    @Override
    public E peek() { return peekFirst(); }
    @Override
    public E peekFirst() { return first == null ? null : first.value; }
    @Override
    public E peekLast() { return last == null ? null : last.value; }

    /** remove(int) — тест вызывает именно этот метод. */
    public E remove(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        Node<E> cur;
        if (index < size / 2) {
            cur = first;
            for (int i = 0; i < index; i++) cur = cur.next;
        } else {
            cur = last;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
        }
        E e = cur.value;
        if (cur.prev != null) cur.prev.next = cur.next; else first = cur.next;
        if (cur.next != null) cur.next.prev = cur.prev; else last = cur.prev;
        cur.value = null; cur.prev = null; cur.next = null;
        size--;
        return e;
    }

    @Override
    public boolean remove(Object o) {
        Node<E> cur = first;
        while (cur != null) {
            if (o == null ? cur.value == null : o.equals(cur.value)) {
                if (cur.prev != null) cur.prev.next = cur.next; else first = cur.next;
                if (cur.next != null) cur.next.prev = cur.prev; else last = cur.prev;
                cur.value = null;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) { return remove(o); }
    @Override
    public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override
    public int size() { return size; }
    @Override
    public boolean isEmpty() { return size == 0; }
    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override
    public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override
    public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override
    public void clear() {
        Node<E> cur = first;
        while (cur != null) {
            Node<E> n = cur.next;
            cur.value = null; cur.prev = null; cur.next = null;
            cur = n;
        }
        first = last = null;
        size = 0;
    }
    @Override
    public void push(E e) { addFirst(e); }
    @Override
    public E pop() { return removeFirst(); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = first;
        boolean firstFlag = true;
        while (cur != null) {
            if (!firstFlag) sb.append(", ");
            sb.append(cur.value);
            firstFlag = false;
            cur = cur.next;
        }
        return sb.append("]").toString();
    }
}