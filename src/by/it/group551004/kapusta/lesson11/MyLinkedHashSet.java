package by.it.group551004.kapusta.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E key;
        Node<E> next;      // цепочка в бакете (односвязная)
        Node<E> before;    // порядок добавления
        Node<E> after;     // порядок добавления
        Node(E key) { this.key = key; }
    }

    private Node<E>[] table;
    private int size;
    private int threshold;
    private final float loadFactor = 0.75f;

    private Node<E> headOrder;
    private Node<E> tailOrder;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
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
        Node<E>[] newTab = (Node<E>[]) new Node[table.length << 1];

        // порядок не трогаем, только пересобираем бакеты
        for (Node<E> n = headOrder; n != null; n = n.after) {
            int idx = indexFor(hash(n.key), newTab.length);
            n.next = newTab[idx];
            newTab[idx] = n;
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
        headOrder = tailOrder = null;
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

        Node<E> n = new Node<>(e);

        // в бакет (в голову)
        n.next = table[idx];
        table[idx] = n;

        // в порядок (в хвост)
        if (tailOrder == null) {
            headOrder = tailOrder = n;
        } else {
            tailOrder.after = n;
            n.before = tailOrder;
            tailOrder = n;
        }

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
                // убрать из бакета
                if (prev == null) table[idx] = cur.next;
                else prev.next = cur.next;

                // убрать из порядка
                Node<E> b = cur.before;
                Node<E> a = cur.after;
                if (b == null) headOrder = a; else b.after = a;
                if (a == null) tailOrder = b; else a.before = b;

                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        Node<E> n = headOrder;
        boolean first = true;
        while (n != null) {
            if (!first) sb.append(", ");
            sb.append(String.valueOf(n.key));
            first = false;
            n = n.after;
        }
        sb.append(']');
        return sb.toString();
    }

    // ---- bulk-методы из задания ----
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
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node<E> n = headOrder;
        while (n != null) {
            Node<E> next = n.after;
            if (c.contains(n.key)) {
                remove(n.key);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> n = headOrder;
        while (n != null) {
            Node<E> next = n.after;
            if (!c.contains(n.key)) {
                remove(n.key);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    // ---- остальное (для компиляции Set/Collection) ----
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Node<E> cur = headOrder;
            Node<E> lastReturned = null;

            @Override public boolean hasNext() { return cur != null; }

            @Override public E next() {
                if (cur == null) throw new NoSuchElementException();
                lastReturned = cur;
                cur = cur.after;
                return lastReturned.key;
            }

            @Override public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                MyLinkedHashSet.this.remove(lastReturned.key);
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
}
