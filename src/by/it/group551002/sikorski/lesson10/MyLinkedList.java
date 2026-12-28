package by.it.group551002.sikorski.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Двусторонняя очередь на основе двусвязного списка.
 */
public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;

        Node(E item) {
            this.item = item;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size = 0;

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private void checkNotEmpty() {
        if (size == 0)
            throw new NoSuchElementException();
    }

    private Node<E> node(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException("index: " + index + ", size: " + size);
        Node<E> current;
        if (index < (size >> 1)) {
            current = first;
            for (int i = 0; i < index; i++)
                current = current.next;
        } else {
            current = last;
            for (int i = size - 1; i > index; i--)
                current = current.prev;
        }
        return current;
    }

    private void linkFirst(E e) {
        Node<E> f = first;
        Node<E> node = new Node<>(e);
        node.next = f;
        first = node;
        if (f == null)
            last = node;
        else
            f.prev = node;
        size++;
    }

    private void linkLast(E e) {
        Node<E> l = last;
        Node<E> node = new Node<>(e);
        node.prev = l;
        last = node;
        if (l == null)
            first = node;
        else
            l.next = node;
        size++;
    }

    private E unlink(Node<E> node) {
        E element = node.item;
        Node<E> next = node.next;
        Node<E> prev = node.prev;

        if (prev == null)
            first = next;
        else {
            prev.next = next;
            node.prev = null;
        }

        if (next == null)
            last = prev;
        else {
            next.prev = prev;
            node.next = null;
        }

        node.item = null;
        size--;
        return element;
    }

    private int indexOf(Object o) {
        int index = 0;
        for (Node<E> current = first; current != null; current = current.next, index++)
            if (eq(current.item, o))
                return index;
        return -1;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        Node<E> current = first;
        while (current != null) {
            out.append(current.item);
            if (current.next != null)
                out.append(", ");
            current = current.next;
        }
        return out.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        linkLast(e);
        return true;
    }

    @Override
    public void addFirst(E e) {
        linkFirst(e);
    }

    @Override
    public void addLast(E e) {
        linkLast(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    public E remove(int index) {
        return unlink(node(index));
    }

    @Override
    public boolean remove(Object o) {
        for (Node<E> current = first; current != null; current = current.next) {
            if (eq(current.item, o)) {
                unlink(current);
                return true;
            }
        }
        return false;
    }

    @Override
    public E removeFirst() {
        checkNotEmpty();
        return unlink(first);
    }

    @Override
    public E removeLast() {
        checkNotEmpty();
        return unlink(last);
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return remove(o);
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> current = last; current != null; current = current.prev) {
            if (eq(current.item, o)) {
                unlink(current);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean offer(E e) {
        linkLast(e);
        return true;
    }

    @Override
    public boolean offerFirst(E e) {
        linkFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        linkLast(e);
        return true;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        return size == 0 ? null : unlink(first);
    }

    @Override
    public E pollLast() {
        return size == 0 ? null : unlink(last);
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        checkNotEmpty();
        return first.item;
    }

    @Override
    public E getLast() {
        checkNotEmpty();
        return last.item;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return first == null ? null : first.item;
    }

    @Override
    public E peekLast() {
        return last == null ? null : last.item;
    }

    @Override
    public void push(E e) {
        linkFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public void clear() {
        while (first != null) {
            Node<E> next = first.next;
            first.item = null;
            first.next = null;
            first = next;
        }
        last = null;
        size = 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o))
                return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            linkLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node<E> current = first;
        while (current != null) {
            Node<E> next = current.next;
            if (c.contains(current.item)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> current = first;
        while (current != null) {
            Node<E> next = current.next;
            if (!c.contains(current.item)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> current = first; current != null; current = current.next)
            result[i++] = current.item;
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        int i = 0;
        for (Node<E> current = first; current != null; current = current.next)
            a[i++] = (T) current.item;
        if (a.length > size)
            a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = first;
            private Node<E> lastNode = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null)
                    throw new NoSuchElementException();
                lastNode = nextNode;
                nextNode = nextNode.next;
                return lastNode.item;
            }

            @Override
            public void remove() {
                if (lastNode == null)
                    throw new IllegalStateException();
                unlink(lastNode);
                lastNode = null;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = last;
            private Node<E> lastNode = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null)
                    throw new NoSuchElementException();
                lastNode = nextNode;
                nextNode = nextNode.prev;
                return lastNode.item;
            }

            @Override
            public void remove() {
                if (lastNode == null)
                    throw new IllegalStateException();
                unlink(lastNode);
                lastNode = null;
            }
        };
    }
}
