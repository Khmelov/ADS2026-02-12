package by.it.group551002.pukalo.lesson11;

import java.util.Set;
import java.util.Iterator;
import java.util.Collection;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        int hash;
        Node<E> next;
        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;
    private static final int INIT_CAP = 16;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[INIT_CAP];
    }

    private static int spread(int h) { return h ^ (h >>> 16); }

    private int index(int hash) { return spread(hash) & (table.length - 1); }

    private void resize() {
        @SuppressWarnings("unchecked")
        Node<E>[] nt = (Node<E>[]) new Node[table.length * 2];
        for (int i = 0; i < table.length; i++) {
            Node<E> cur = table[i];
            while (cur != null) {
                Node<E> nx = cur.next;
                int idx = spread(cur.hash) & (nt.length - 1);
                cur.next = nt[idx];
                nt[idx] = cur;
                cur = nx;
            }
        }
        table = nt;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int h = e == null ? 0 : e.hashCode();
        int idx = index(h);
        for (Node<E> cur = table[idx]; cur != null; cur = cur.next) {
            if (cur.hash == h && (e == null ? cur.value == null : e.equals(cur.value))) {
                return false;
            }
        }
        table[idx] = new Node<>(e, h, table[idx]);
        size++;
        if (size > table.length * 0.75f) resize();
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = o == null ? 0 : o.hashCode();
        int idx = index(h);
        Node<E> prev = null;
        Node<E> cur = table[idx];
        while (cur != null) {
            if (cur.hash == h && (o == null ? cur.value == null : o.equals(cur.value))) {
                if (prev == null) table[idx] = cur.next;
                else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int h = o == null ? 0 : o.hashCode();
        int idx = index(h);
        for (Node<E> cur = table[idx]; cur != null; cur = cur.next) {
            if (cur.hash == h && (o == null ? cur.value == null : o.equals(cur.value))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> cur = table[i]; cur != null; cur = cur.next) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
            }
        }
        return sb.append("]").toString();
    }

    // ------- остальное (не обязательно для теста, но нужно для Set) -------

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
}