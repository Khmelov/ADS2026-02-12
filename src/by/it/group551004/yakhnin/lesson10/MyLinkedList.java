package by.it.group551004.yakhnin.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        Node<E> prev;

        Node(Node<E> prev, E item, Node<E> next) {
            this.prev = prev;
            this.item = item;
            this.next = next;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    // ==================== Обязательные ====================

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        Node<E> newNode = new Node<>(null,element,first);
        if(first  != null)first.prev = newNode;
        if(last == null) last = newNode;
        first = newNode;
        size++;
        // TODO
    }

    @Override
    public void addLast(E element) {
        if(first == null){
            Node<E> newFirst = new Node<>(null,element,null);
            first = newFirst;
            last = newFirst;
            size++;
        }
        else {
        Node<E> newLast = new Node<>(last,element,null ) ;
        last.next = newLast;
        last = newLast;
        size++;
        }
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if(first == null) throw new NoSuchElementException();
        else return first.item;
    }

    @Override
    public E getLast() {
        if(last ==null)throw new NoSuchElementException();
        return last.item;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (first == null) return null;

        E tempElem = first.item;
        Node<E> newFirst = first.next;

        first.item = null;
        first.next = null;
        first = newFirst;
        if (newFirst == null) {
            last = null;
        } else {
            newFirst.prev = null;
        }
        size--;
        return tempElem;
    }

    @Override
    public E pollLast() {
        if (last == null) return null;

        E lastItem = last.item;

        if (first == last) {
            first.item = null;
            first = null;
            last = null;
            size--;
            return lastItem;
        }

        Node<E> newLast = last.prev;
        last.item = null;
        last.prev = null;
        newLast.next = null;
        last = newLast;
        size--;
        return lastItem;
    }

    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        Node<E> curr;
        if (index < size / 2) {
            curr = first;
            for (int i = 0; i < index; i++) {
                curr = curr.next;
            }
        } else {
            curr = last;
            for (int i = size - 1; i > index; i--) {
                curr = curr.prev;
            }
        }
        return unlink(curr);
    }

    @Override
    public boolean remove(Object o) {
        for (Node<E> curr = first; curr != null; curr = curr.next) {
            boolean match = (o == null) ? (curr.item == null) : o.equals(curr.item);
            if (match) {
                unlink(curr);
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
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = first;
        while (cur != null) {
            sb.append(cur.item);
            if (cur.next != null) sb.append(", ");
            cur = cur.next;
        }
        return sb.append("]").toString();
    }

    // ==================== Вспомогательный метод ====================

    private E unlink(Node<E> node) {
        E old = node.item;
        Node<E> p = node.prev;
        Node<E> n = node.next;

        if (p == null) first = n; else { p.next = n; node.prev = null; }
        if (n == null) last = p;  else { n.prev = p; node.next = null; }

        node.item = null;
        size--;
        return old;
    }

    // ==================== Заглушки ====================
    // Их можно не реализовывать — задание этого не требует.

    @Override public boolean offer(E e) { return add(e); }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }
    @Override public E remove() { return removeFirst(); }
    @Override public E removeFirst() { E x = pollFirst(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E removeLast() { E x = pollLast(); if (x == null) throw new NoSuchElementException(); return x; }
    @Override public E peek() { return (first == null) ? null : first.item; }
    @Override public E peekFirst() { return peek(); }
    @Override public E peekLast() { return (last == null) ? null : last.item; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { return removeFirst(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { return remove(o); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
}