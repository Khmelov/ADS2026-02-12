package by.it.group510901.gur.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

public class MyLinkedList<E> implements Deque<E> {


    private static class Node<E> {
        E value;
        Node<E> prev;
        Node<E> next;
        Node(E value) { this.value = value; }
    }

    private Node<E> head;   // первый узел
    private Node<E> tail;   // последний узел
    private int size;       // количество элементов


    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private E unlink(Node<E> node) {
        E value = node.value;
        Node<E> prev = node.prev;
        Node<E> next = node.next;

        if (prev == null) {
            head = next;
        } else {
            prev.next = next;
            node.prev = null;
        }

        if (next == null) {
            tail = prev;
        } else {
            next.prev = prev;
            node.next = null;
        }

        node.value = null;
        size--;
        return value;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[";
        Node<E> current = head;
        while (current != null) {
            result += current.value;
            if (current.next != null) {
                result += ", ";
            }
            current = current.next;
        }
        return result + "]";
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }


    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        Node<E> current;
        if (index < size / 2) {
            current = head;
            for (int i = 0; i < index; i++) current = current.next;
        } else {
            current = tail;
            for (int i = size - 1; i > index; i--) current = current.prev;
        }
        return unlink(current);
    }

    @Override
    public boolean remove(Object o) {
        Node<E> current = head;
        while (current != null) {
            if (eq(current.value, o)) {
                unlink(current);
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void addFirst(E element) {
        Node<E> newNode = new Node<>(element);
        if (size == 0) {
            head = tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    @Override
    public void addLast(E element) {
        Node<E> newNode = new Node<>(element);
        if (size == 0) {
            head = tail = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    @Override
    public E element() {
        if (size == 0) {
            throw new IndexOutOfBoundsException("Deque is empty");
        }
        return head.value;
    }

    @Override
    public E getFirst() {
        return element();
    }

    @Override
    public E getLast() {
        if (size == 0) {
            throw new IndexOutOfBoundsException("Deque is empty");
        }
        return tail.value;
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
        return unlink(head);
    }

    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }
        return unlink(tail);
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы Deque — заглушки (не обязательны)   ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean isEmpty() { throw new UnsupportedOperationException(); }

    @Override
    public boolean contains(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }

    @Override
    public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public void clear() { throw new UnsupportedOperationException(); }

    @Override
    public boolean offer(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E remove() { throw new UnsupportedOperationException(); }

    @Override
    public E peek() { throw new UnsupportedOperationException(); }

    @Override
    public boolean offerFirst(E e) { throw new UnsupportedOperationException(); }

    @Override
    public boolean offerLast(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E removeFirst() { throw new UnsupportedOperationException(); }

    @Override
    public E removeLast() { throw new UnsupportedOperationException(); }

    @Override
    public E peekFirst() { throw new UnsupportedOperationException(); }

    @Override
    public E peekLast() { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public void push(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E pop() { throw new UnsupportedOperationException(); }

    @Override
    public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}