package by.it.group510901.derebchinskii.lesson10;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> implements DequeOperations<E> {
    private static final class Node<E> {
        final E value;
        Node<E> previous;
        Node<E> next;

        Node(E value) { this.value = value; }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    @Override public int size() { return size; }

    @Override public void addFirst(E value) {
        Node<E> node = new Node<>(value);
        node.next = first;
        if (first == null) last = node;
        else first.previous = node;
        first = node;
        size++;
    }

    @Override public void addLast(E value) {
        Node<E> node = new Node<>(value);
        node.previous = last;
        if (last == null) first = node;
        else last.next = node;
        last = node;
        size++;
    }

    @Override public E peekFirst() { return first == null ? null : first.value; }
    @Override public E peekLast() { return last == null ? null : last.value; }
    @Override public E pollFirst() { return first == null ? null : unlink(first); }
    @Override public E pollLast() { return last == null ? null : unlink(last); }

    private E unlink(Node<E> node) {
        if (node.previous == null) first = node.next;
        else node.previous.next = node.next;
        if (node.next == null) last = node.previous;
        else node.next.previous = node.previous;
        size--;
        return node.value;
    }

    public E remove(int index) {
        Objects.checkIndex(index, size);
        if (index < size / 2) {
            Node<E> node = first;
            for (int i = 0; i < index; i++) node = node.next;
            return unlink(node);
        }
        Node<E> node = last;
        for (int i = size - 1; i > index; i--) node = node.previous;
        return unlink(node);
    }

    @Override public Iterator<E> iterator() { return cursor(false); }
    @Override public Iterator<E> descendingIterator() { return cursor(true); }

    private Iterator<E> cursor(boolean descending) {
        return new Iterator<>() {
            private Node<E> next = descending ? last : first;
            private Node<E> returned;

            public boolean hasNext() { return next != null; }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                returned = next;
                next = descending ? next.previous : next.next;
                return returned.value;
            }

            public void remove() {
                if (returned == null) throw new IllegalStateException();
                unlink(returned);
                returned = null;
            }
        };
    }

    @Override public String toString() { return format(); }
}
