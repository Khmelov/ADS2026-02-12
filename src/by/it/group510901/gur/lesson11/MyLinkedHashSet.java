package by.it.group510901.gur.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;
    private Node<E> head;
    private Node<E> tail;


    public MyLinkedHashSet() {
        this.table = new Node[16];
        this.size = 0;
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        head.after = tail;
        tail.before = head;
    }

    private int hash(Object key) {
        int h = (key == null) ? 0 : key.hashCode();
        return h ^ (h >>> 16);
    }

    private int getIndex(int hash) {
        return hash & (table.length - 1);
    }

    private boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = new Node[oldTable.length * 2];
        for (Node<E> headNode : oldTable) {
            Node<E> current = headNode;
            while (current != null) {
                Node<E> next = current.next;
                int index = getIndex(hash(current.value));
                current.next = table[index];
                table[index] = current;
                current = next;
            }
        }
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head.after;
        boolean first = true;
        while (current != tail) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(current.value);
            first = false;
            current = current.after;
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        @SuppressWarnings("unchecked")
        Node<E>[] newTable = new Node[16];
        table = newTable;
        size = 0;
        head.after = tail;
        tail.before = head;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        int hash = hash(e);
        int index = getIndex(hash);

        Node<E> current = table[index];
        while (current != null) {
            if (eq(current.value, e)) {
                return false;
            }
            current = current.next;
        }

        Node<E> newNode = new Node<>(e, table[index]);
        table[index] = newNode;

        newNode.before = tail.before;
        newNode.after = tail;
        tail.before.after = newNode;
        tail.before = newNode;

        size++;

        if (size > table.length * 0.75) {
            resize();
        }
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = hash(o);
        int index = getIndex(hash);

        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (eq(current.value, o)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }

                current.before.after = current.after;
                current.after.before = current.before;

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
        int hash = hash(o);
        int index = getIndex(hash);

        Node<E> current = table[index];
        while (current != null) {
            if (eq(current.value, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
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
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = head.after;
        while (current != tail) {
            Node<E> next = current.after;
            if (c.contains(current.value)) {
                remove(current.value);
                modified = true;
            }
            current = next;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = head.after;
        while (current != tail) {
            Node<E> next = current.after;
            if (!c.contains(current.value)) {
                remove(current.value);
                modified = true;
            }
            current = next;
        }
        return modified;
    }

    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}