package by.it.group551002.sikorski.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе массива с адресацией по хеш-коду
 * и односвязными списками для разрешения коллизий.
 */
public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        int hash;
        E key;
        Node<E> next;

        Node(int hash, E key, Node<E> next) {
            this.hash = hash;
            this.key = key;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private int size = 0;

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static int hash(Object key) {
        int h;
        return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    private void resize() {
        Node<E>[] old = table;
        Node<E>[] created = (Node<E>[]) new Node[old.length << 1];
        for (int i = 0; i < old.length; i++) {
            Node<E> node = old[i];
            while (node != null) {
                Node<E> next = node.next;
                int index = node.hash & (created.length - 1);
                node.next = created[index];
                created[index] = node;
                node = next;
            }
        }
        table = created;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        boolean firstElement = true;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> node = table[i]; node != null; node = node.next) {
                if (!firstElement)
                    out.append(", ");
                out.append(node.key);
                firstElement = false;
            }
        }
        return out.append("]").toString();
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
        table = (Node<E>[]) new Node[16];
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int hash = hash(e);
        int index = hash & (table.length - 1);
        for (Node<E> node = table[index]; node != null; node = node.next)
            if (node.hash == hash && eq(node.key, e))
                return false;
        table[index] = new Node<>(hash, e, table[index]);
        size++;
        if (size > (table.length >> 1) + (table.length >> 2))
            resize();
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = hash(o);
        int index = hash & (table.length - 1);
        Node<E> prev = null;
        for (Node<E> node = table[index]; node != null; prev = node, node = node.next) {
            if (node.hash == hash && eq(node.key, o)) {
                if (prev == null)
                    table[index] = node.next;
                else
                    prev.next = node.next;
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int hash = hash(o);
        int index = hash & (table.length - 1);
        for (Node<E> node = table[index]; node != null; node = node.next)
            if (node.hash == hash && eq(node.key, o))
                return true;
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o))
                return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c)
            if (add(e))
                changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c)
            if (remove(o))
                changed = true;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < table.length; i++) {
            Node<E> prev = null;
            Node<E> node = table[i];
            while (node != null) {
                Node<E> next = node.next;
                if (!c.contains(node.key)) {
                    if (prev == null)
                        table[i] = next;
                    else
                        prev.next = next;
                    size--;
                    changed = true;
                } else {
                    prev = node;
                }
                node = next;
            }
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (int bucket = 0; bucket < table.length; bucket++)
            for (Node<E> node = table[bucket]; node != null; node = node.next)
                result[i++] = node.key;
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        int i = 0;
        for (int bucket = 0; bucket < table.length; bucket++)
            for (Node<E> node = table[bucket]; node != null; node = node.next)
                a[i++] = (T) node.key;
        if (a.length > size)
            a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private final Object[] elements = toArray();
            private int cursor = 0;
            private Object last = null;
            private boolean hasLast = false;

            @Override
            public boolean hasNext() {
                return cursor < elements.length;
            }

            @Override
            public E next() {
                if (cursor >= elements.length)
                    throw new NoSuchElementException();
                last = elements[cursor++];
                hasLast = true;
                return (E) last;
            }

            @Override
            public void remove() {
                if (!hasLast)
                    throw new IllegalStateException();
                MyHashSet.this.remove(last);
                hasLast = false;
            }
        };
    }
}
