package by.it.group551002.potyagov.lesson11;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Node<E>[] table = new Node[DEFAULT_CAPACITY];
    private int size;

    private static class Node<E> {
        E item;
        Node<E> next;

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
        Node<E>[] old = table;
        table = new Node[old.length * 2];
        for (Node<E> head : old) {
            while (head != null) {
                Node<E> next = head.next;
                int bucket = bucketOf(head.item);
                head.next = table[bucket];
                table[bucket] = head;
                head = next;
            }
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
    }

    @Override
    public boolean add(E e) {
        int bucket = bucketOf(e);
        for (Node<E> node = table[bucket]; node != null; node = node.next) {
            if (eq(node.item, e)) {
                return false;
            }
        }
        table[bucket] = new Node<>(e, table[bucket]);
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

        private int bucket = 0;
        private Node<E> node = seek();

        private Node<E> seek() {
            while (bucket < table.length && table[bucket] == null) {
                bucket++;
            }
            return bucket < table.length ? table[bucket] : null;
        }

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
            if (node.next != null) {
                node = node.next;
            } else {
                bucket++;
                node = seek();
            }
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
        for (Node<E> head : table) {
            for (Node<E> node = head; node != null; node = node.next) {
                out[k++] = node.item;
            }
        }
        return out;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        T[] out = a.length >= size ? a : (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        int k = 0;
        for (Node<E> head : table) {
            for (Node<E> node = head; node != null; node = node.next) {
                out[k++] = (T) node.item;
            }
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
        boolean first = true;
        for (Node<E> head : table) {
            for (Node<E> node = head; node != null; node = node.next) {
                if (!first) {
                    out.append(", ");
                }
                out.append(node.item);
                first = false;
            }
        }
        return out.append(']').toString();
    }
}
