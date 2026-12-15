package by.it.group551004.kapusta.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E key;
        Node<E> next;
        Node(E key, Node<E> next) {
            this.key = key;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;
    private int threshold;
    private final float loadFactor = 0.75f;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[16];

        threshold = (int) (table.length * loadFactor);
    }

    private int hash(Object key) {
        int h = (key == null) ? 0 : key.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTab = table;
        Node<E>[] newTab = (Node<E>[]) new Node[oldTab.length << 1];

        for (int i = 0; i < oldTab.length; i++) {
            Node<E> e = oldTab[i];
            while (e != null) {
                Node<E> next = e.next;
                int idx = indexFor(hash(e.key), newTab.length);
                e.next = newTab[idx];
                newTab[idx] = e;
                e = next;
            }
        }
        table = newTab;
        threshold = (int) (table.length * loadFactor);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        int idx = indexFor(hash(o), table.length);
        Node<E> e = table[idx];
        while (e != null) {
            if (o == null ? e.key == null : o.equals(e.key)) return true;
            e = e.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        if (size + 1 > threshold) resize();

        int idx = indexFor(hash(e), table.length);
        Node<E> cur = table[idx];
        while (cur != null) {
            if (e == null ? cur.key == null : e.equals(cur.key)) return false;
            cur = cur.next;
        }
        table[idx] = new Node<>(e, table[idx]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexFor(hash(o), table.length);
        Node<E> prev = null;
        Node<E> cur = table[idx];
        while (cur != null) {
            if (o == null ? cur.key == null : o.equals(cur.key)) {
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
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int bucket = 0;
            Node<E> cur = null;
            Node<E> lastReturned = null;

            private void advance() {
                while (cur == null && bucket < table.length) {
                    cur = table[bucket++];
                }
            }

            @Override
            public boolean hasNext() {
                advance();
                return cur != null;
            }

            @Override
            public E next() {
                advance();
                if (cur == null) throw new NoSuchElementException();
                lastReturned = cur;
                cur = cur.next;
                return lastReturned.key;
            }

            @Override
            public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                MyHashSet.this.remove(lastReturned.key);
                lastReturned = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (E e : this) a[i++] = e;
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
        for (E e : this) a[i++] = (T) e;
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) if (!contains(x)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) changed |= add(x);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (Iterator<E> it = iterator(); it.hasNext(); ) {
            E x = it.next();
            if (!c.contains(x)) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object x : c) changed |= remove(x);
        return changed;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (E e : this) {
            if (!first) sb.append(", ");
            sb.append(String.valueOf(e));
            first = false;
        }
        sb.append(']');
        return sb.toString();
    }
}