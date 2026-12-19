package by.it.group551004.yakhnin.lesson11;

import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    private Node<E>[] buckets;
    private int size;

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        buckets = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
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
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {
        if (size >= buckets.length * LOAD_FACTOR) {
            resize();
        }
        int index = indexFor(element);
        for (Node<E> cur = buckets[index]; cur != null; cur = cur.next) {
            if (equalsNullable(cur.item, element)) {
                return false;
            }
        }
        buckets[index] = new Node<>(element, buckets[index]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexFor(o);
        Node<E> cur = buckets[index];
        Node<E> prev = null;
        while (cur != null) {
            if (equalsNullable(cur.item, o)) {
                if (prev == null) {
                    buckets[index] = cur.next;
                } else {
                    prev.next = cur.next;
                }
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
        int index = indexFor(o);
        for (Node<E> cur = buckets[index]; cur != null; cur = cur.next) {
            if (equalsNullable(cur.item, o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean firstFlag = true;
        for (int i = 0; i < buckets.length; i++) {
            for (Node<E> cur = buckets[i]; cur != null; cur = cur.next) {
                if (!firstFlag) sb.append(", ");
                sb.append(cur.item);
                firstFlag = false;
            }
        }
        return sb.append("]").toString();
    }

    private static boolean equalsNullable(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private int indexFor(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return (h & 0x7FFFFFFF) % buckets.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];
        size = 0;
        for (int i = 0; i < old.length; i++) {
            for (Node<E> cur = old[i]; cur != null; ) {
                Node<E> next = cur.next;
                add(cur.item);
                cur = next;
            }
        }
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
}