package by.it.group551003.guk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;


    private static class Node<E> {
        final int hash;
        final E value;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(int hash, E value, Node<E> next) {
            this.hash = hash;
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        this.table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        this.head = null;
        this.tail = null;
        this.size = 0;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> n = head; n != null; n = n.after) {
            if (!first) sb.append(", ");
            sb.append(n.value);
            first = false;
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size + 1 > table.length * LOAD_FACTOR) {
            resize();
        }
        int hash = hash(element);
        int index = indexFor(hash, table.length);
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == element || element.equals(n.value))) {
                return false;
            }
        }
        Node<E> newNode = new Node<>(hash, element, table[index]);
        table[index] = newNode;
        linkLast(newNode);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        int hash = hash(o);
        int index = indexFor(hash, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == o || o.equals(n.value))) {
                if (prev == null) {
                    table[index] = n.next;
                } else {
                    prev.next = n.next;
                }
                unlinkFromOrder(n);
                size--;
                return true;
            }
            prev = n;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        int hash = hash(o);
        int index = indexFor(hash, table.length);
        for (Node<E> n = table[index]; n != null; n = n.next) {
            if (n.hash == hash && (n.value == o || o.equals(n.value))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (E e : c) {
            if (add(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;

        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.after;
            if (c.contains(n.value)) {
                // удалить из бакета
                removeFromBucket(n);
                unlinkFromOrder(n);
                size--;
                modified = true;
            }
            n = next;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.after;
            if (!c.contains(n.value)) {
                removeFromBucket(n);
                unlinkFromOrder(n);
                size--;
                modified = true;
            }
            n = next;
        }
        return modified;
    }



    private static int hash(Object o) {
        int h = o.hashCode();
        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }


    private void linkLast(Node<E> n) {
        if (tail == null) {
            head = n;
            tail = n;
        } else {
            tail.after = n;
            n.before = tail;
            tail = n;
        }
    }


    private void unlinkFromOrder(Node<E> n) {
        Node<E> b = n.before;
        Node<E> a = n.after;
        if (b == null) {
            head = a;
        } else {
            b.after = a;
            n.before = null;
        }
        if (a == null) {
            tail = b;
        } else {
            a.before = b;
            n.after = null;
        }
    }


    private void removeFromBucket(Node<E> n) {
        int index = indexFor(n.hash, table.length);
        Node<E> prev = null;
        for (Node<E> cur = table[index]; cur != null; cur = cur.next) {
            if (cur == n) {
                if (prev == null) {
                    table[index] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                n.next = null;
                return;
            }
            prev = cur;
        }
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        int newCapacity = oldTable.length << 1;
        Node<E>[] newTable = (Node<E>[]) new Node[newCapacity];
        for (int i = 0; i < oldTable.length; i++) {
            Node<E> n = oldTable[i];
            while (n != null) {
                Node<E> next = n.next;
                int newIndex = indexFor(n.hash, newCapacity);
                n.next = newTable[newIndex];
                newTable[newIndex] = n;
                n = next;
            }
        }
        table = newTable;
    }


    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}