package by.it.group551002.potyagov.lesson11;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Node<E>[] table = new Node[DEFAULT_CAPACITY];
    private int size;
    private Node<E> head;
    private Node<E> tail;

    private static class Node<E> {
        E item;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    private int bucketOf(Object key) {
        int h = (key == null) ? 0 : key.hashCode();
        h ^= (h >>> 16);
        return (table.length - 1) & h;
    }

    private boolean eq(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    private void resize() {
        table = new Node[table.length * 2];
        for (Node<E> node = head; node != null; node = node.after) {
            int bucket = bucketOf(node.item);
            node.next = table[bucket];
            table[bucket] = node;
        }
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
        table = new Node[DEFAULT_CAPACITY];
        size = 0;
        head = null;
        tail = null;
    }

    @Override
    public boolean add(E e) {
        int bucket = bucketOf(e);
        for (Node<E> node = table[bucket]; node != null; node = node.next) {
            if (eq(node.item, e)) {
                return false;
            }
        }
        Node<E> added = new Node<>(e, table[bucket]);
        table[bucket] = added;
        if (tail == null) {
            head = added;
        } else {
            tail.after = added;
            added.before = tail;
        }
        tail = added;
        if (++size * 4 > table.length * 3) {
            resize();
        }
        return true;
    }

    @Override
    public boolean contains(Object o) {
        for (Node<E> node = table[bucketOf(o)]; node != null; node = node.next) {
            if (eq(node.item, o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remove(Object o) {
        int bucket = bucketOf(o);
        Node<E> prev = null;
        for (Node<E> node = table[bucket]; node != null; prev = node, node = node.next) {
            if (eq(node.item, o)) {
                if (prev == null) {
                    table[bucket] = node.next;
                } else {
                    prev.next = node.next;
                }
                if (node.before == null) {
                    head = node.after;
                } else {
                    node.before.after = node.after;
                }
                if (node.after == null) {
                    tail = node.before;
                } else {
                    node.after.before = node.before;
                }
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return new Itr();
    }

    private class Itr implements Iterator<E> {

        private Node<E> node = head;

        @Override
        public boolean hasNext() {
            return node != null;
        }

        @Override
        public E next() {
            if (node == null) {
                throw new NoSuchElementException();
            }
            E item = node.item;
            node = node.after;
            return item;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    @Override
    public Object[] toArray() {
        Object[] out = new Object[size];
        int k = 0;
        for (Node<E> node = head; node != null; node = node.after) {
            out[k++] = node.item;
        }
        return out;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        T[] out = a.length >= size ? a : (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        int k = 0;
        for (Node<E> node = head; node != null; node = node.after) {
            out[k++] = (T) node.item;
        }
        if (out.length > size) {
            out[size] = null;
        }
        return out;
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
        for (Object snapshot : toArray()) {
            if (!c.contains(snapshot)) {
                remove(snapshot);
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (Node<E> node = head; node != null; node = node.after) {
            out.append(node.item);
            if (node.after != null) {
                out.append(", ");
            }
        }
        return out.append(']').toString();
    }
}
