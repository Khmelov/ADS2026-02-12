package by.it.group551003.guk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;


    private static class Node<E> {
        final int hash;
        final E value;
        Node<E> next;

        Node(int hash, E value, Node<E> next) {
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        this.table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        this.size = 0;
    }



    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {

            throw new NullPointerException();
        }
        if (size + 1 > table.length * LOAD_FACTOR) {
            resize();
        }
        int hash = hash(element);
        int index = indexFor(hash, table.length);
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == element || element.equals(n.value))) {
                return false;
            }
        }
        table[index] = new Node<>(hash, element, table[index]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        int hash = hash(o);
        int index = indexFor(hash, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == o || o.equals(n.value))) {
                if (prev == null) {
                    table[index] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return true;
            }
            prev = n;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        int hash = hash(o);
        int index = indexFor(hash, table.length);
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == o || o.equals(n.value))) {
                return true;
            }
        }
        return false;
    }



    private static int hash(Object o) {
        int h = o.hashCode();

        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        int newCapacity = oldTable.length << 1;
        Node<E>[] newTable = (Node<E>[]) new Node[newCapacity];
        for (int i = 0; i < oldTable.length; i++) {
            Node<E> n = oldTable[i];
            while (n != null) {
                Node<E> next = n.next;
                int newIndex = indexFor(n.hash, newCapacity);
                n.next = newTable[newIndex];
                newTable[newIndex] = n;
                n = next;
            }
        }
        table = newTable;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> n = table[i]; n != null; n = n.next) {
                if (!first) sb.append(", ");
                sb.append(n.value);
                first = false;
            }
        }
        return sb.append("]").toString();
    }



    @Override
    public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}