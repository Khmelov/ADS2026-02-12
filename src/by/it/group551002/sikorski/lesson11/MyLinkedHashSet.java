package by.it.group551002.sikorski.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе массива с адресацией по хеш-коду,
 * односвязных списков коллизий и двусвязного списка порядка добавления.
 */
public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        int hash;
        E key;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(int hash, E key, Node<E> next) {
            this.hash = hash;
            this.key = key;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private Node<E> head;
    private Node<E> tail;
    private int size = 0;

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static int hash(Object key) {
        int h;
        return key == null ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }

    private Node<E> find(Object key) {
        int hash = hash(key);
        for (Node<E> node = table[hash & (table.length - 1)]; node != null; node = node.next)
            if (node.hash == hash && eq(node.key, key))
                return node;
        return null;
    }

    private void unlink(Node<E> node) {
        Node<E> prev = node.before;
        Node<E> next = node.after;
        if (prev == null)
            head = next;
        else {
            prev.after = next;
            node.before = null;
        }
        if (next == null)
            tail = prev;
        else {
            next.before = prev;
            node.after = null;
        }
    }

    private void resize() {
        Node<E>[] old = table;
        Node<E>[] created = (Node<E>[]) new Node[old.length << 1];
        for (Node<E> node = head; node != null; ) {
            Node<E> next = node.after;
            int index = node.hash & (created.length - 1);
            node.next = created[index];
            created[index] = node;
            node = next;
        }
        table = created;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("[");
        for (Node<E> node = head; node != null; node = node.after) {
            if (node != head)
                out.append(", ");
            out.append(node.key);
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
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int hash = hash(e);
        int index = hash & (table.length - 1);
        for (Node<E> node = table[index]; node != null; node = node.next)
            if (node.hash == hash && eq(node.key, e))
                return false;
        Node<E> node = new Node<>(hash, e, table[index]);
        table[index] = node;
        node.before = tail;
        if (tail == null)
            head = node;
        else
            tail.after = node;
        tail = node;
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
                unlink(node);
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) != null;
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
        Node<E> node = head;
        while (node != null) {
            Node<E> next = node.after;
            if (c.contains(node.key)) {
                remove(node.key);
                changed = true;
            }
            node = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> node = head;
        while (node != null) {
            Node<E> next = node.after;
            if (!c.contains(node.key)) {
                remove(node.key);
                changed = true;
            }
            node = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> node = head; node != null; node = node.after)
            result[i++] = node.key;
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size)
            a = (T[]) new Object[size];
        int i = 0;
        for (Node<E> node = head; node != null; node = node.after)
            a[i++] = (T) node.key;
        if (a.length > size)
            a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = head;
            private Node<E> lastNode = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null)
                    throw new NoSuchElementException();
                lastNode = nextNode;
                nextNode = nextNode.after;
                return lastNode.key;
            }

            @Override
            public void remove() {
                if (lastNode == null)
                    throw new IllegalStateException();
                MyLinkedHashSet.this.remove(lastNode.key);
                lastNode = null;
            }
        };
    }
}
