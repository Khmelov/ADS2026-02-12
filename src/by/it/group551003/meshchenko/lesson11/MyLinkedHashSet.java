package by.it.group551003.meshchenko.lesson11;

import java.util.*;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        int hash;
        Node<E> next;       // цепочка коллизий
        Node<E> before;     // порядок добавления
        Node<E> after;
        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] buckets;
    private Node<E> head, tail;
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        buckets = new Node[DEFAULT_CAPACITY];
        head = tail = null;
        size = 0;
    }

    private int hash(Object o) {
        return o == null ? 0 : o.hashCode();
    }

    private int index(Object o) {
        return (hash(o) & 0x7FFFFFFF) % buckets.length;
    }

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        int h = hash(e);
        int idx = (h & 0x7FFFFFFF) % buckets.length;
        Node<E> current = buckets[idx];
        while (current != null) {
            if (current.hash == h && eq(current.value, e)) {
                return false;
            }
            current = current.next;
        }
        Node<E> newNode = new Node<>(e, h, buckets[idx]);
        buckets[idx] = newNode;

        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.after = newNode;
            newNode.before = tail;
            tail = newNode;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = (h & 0x7FFFFFFF) % buckets.length;
        Node<E> current = buckets[idx];
        Node<E> prev = null;
        while (current != null) {
            if (current.hash == h && eq(current.value, o)) {
                if (prev == null) {
                    buckets[idx] = current.next;
                } else {
                    prev.next = current.next;
                }
                if (current.before == null) {
                    head = current.after;
                } else {
                    current.before.after = current.after;
                }
                if (current.after == null) {
                    tail = current.before;
                } else {
                    current.after.before = current.before;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int h = hash(o);
        int idx = (h & 0x7FFFFFFF) % buckets.length;
        Node<E> current = buckets[idx];
        while (current != null) {
            if (current.hash == h && eq(current.value, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;
        boolean first = true;
        while (current != null) {
            if (!first) sb.append(", ");
            sb.append(current.value);
            first = false;
            current = current.after;
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object e : c) {
            if (remove(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = head;
        while (current != null) {
            Node<E> next = current.after;
            if (!c.contains(current.value)) {
                remove(current.value);
                modified = true;
            }
            current = next;
        }
        return modified;
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}