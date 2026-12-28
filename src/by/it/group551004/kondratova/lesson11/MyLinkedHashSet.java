package by.it.group551004.kondratova.lesson11;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    private Node<E> head;
    private Node<E> tail;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
        head = null;
        tail = null;
    }

    private int hash(Object o) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7FFFFFFF) % table.length;
    }

    private boolean equals(Object a, Object b) {
        if (a == null) return b == null;
        return a.equals(b);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = (Node<E>[]) new Node[oldTable.length * 2];

        for (int i = 0; i < oldTable.length; i++) {
            Node<E> current = oldTable[i];
            while (current != null) {
                Node<E> next = current.next;
                int newIndex = hash(current.value);
                current.next = table[newIndex];
                table[newIndex] = current;
                current = next;
            }
        }
    }

    private void linkLast(Node<E> node) {
        if (tail == null) {
            head = tail = node;
            node.before = null;
            node.after = null;
        } else {
            tail.after = node;
            node.before = tail;
            node.after = null;
            tail = node;
        }
    }

    private void unlink(Node<E> node) {
        if (node.before != null) node.before.after = node.after;
        else head = node.after;

        if (node.after != null) node.after.before = node.before;
        else tail = node.before;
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
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        int index = hash(element);

        Node<E> current = table[index];
        while (current != null) {
            if (equals(current.value, element)) {
                return false;
            }
            current = current.next;
        }

        Node<E> newNode = new Node<>(element, table[index]);
        table[index] = newNode;
        size++;
        linkLast(newNode);

        if (size > table.length * LOAD_FACTOR) {
            resize();
        }

        return true;
    }

    @Override
    public boolean remove(Object element) {
        int index = hash(element);
        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (equals(current.value, element)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }

                unlink(current);

                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object element) {
        int index = hash(element);
        Node<E> current = table[index];
        while (current != null) {
            if (equals(current.value, element)) return true;
            current = current.next;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;
        boolean first = true;
        while (current != null) {
            if (!first) sb.append(", ");
            sb.append(current.value);
            first = false;
            current = current.after;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> current = head;

        while (current != null) {
            Node<E> next = current.after;
            if (!c.contains(current.value)) {
                int index = hash(current.value);
                Node<E> bucketCur = table[index];
                Node<E> prev = null;
                while (bucketCur != null) {
                    if (bucketCur == current) {
                        if (prev == null) table[index] = bucketCur.next;
                        else prev.next = bucketCur.next;
                        break;
                    }
                    prev = bucketCur;
                    bucketCur = bucketCur.next;
                }

                unlink(current);
                size--;
                changed = true;
            }
            current = next;
        }

        return changed;
    }

    @Override
    public Iterator<E> iterator() { return null; }

    @Override
    public Object[] toArray() { return new Object[0]; }

    @Override
    public <T> T[] toArray(T[] a) { return a; }
}