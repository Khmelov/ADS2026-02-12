package by.it.group510901.sidorov.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {
    private static final int TABLE_SIZE = 16;

    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> orderNext;

        Node(E value, Node<E> next, Node<E> orderNext) {
            this.value = value;
            this.next = next;
            this.orderNext = orderNext;
        }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[TABLE_SIZE];
    }

    private int getIndex(Object o) {
        if (o == null) {
            return 0;
        }
        return Math.abs(o.hashCode() % table.length);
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
        int index = getIndex(o);
        Node<E> current = table[index];
        while (current != null) {
            if (o == null ? current.value == null : o.equals(current.value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) {
            return false;
        }
        int index = getIndex(e);
        Node<E> node = new Node<>(e, table[index], null);
        table[index] = node;

        if (head == null) {
            head = node;
        } else {
            tail.orderNext = node;
        }
        tail = node;

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o);

        Node<E> prev = null;
        Node<E> current = table[index];
        while (current != null && !(o == null ? current.value == null : o.equals(current.value))) {
            prev = current;
            current = current.next;
        }
        if (current == null) {
            return false;
        }

        if (prev == null) {
            table[index] = current.next;
        } else {
            prev.next = current.next;
        }

        Node<E> orderPrev = null;
        Node<E> orderCurrent = head;
        while (orderCurrent != current) {
            orderPrev = orderCurrent;
            orderCurrent = orderCurrent.orderNext;
        }
        if (orderPrev == null) {
            head = current.orderNext;
        } else {
            orderPrev.orderNext = current.orderNext;
        }
        if (current == tail) {
            tail = orderPrev;
        }

        size--;
        return true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> current = head;
        while (current != null) {
            Node<E> nextNode = current.orderNext;
            if (!c.contains(current.value)) {
                remove(current.value);
                changed = true;
            }
            current = nextNode;
        }
        return changed;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;
        while (current != null) {
            sb.append(current.value);
            if (current.orderNext != null) {
                sb.append(", ");
            }
            current = current.orderNext;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}