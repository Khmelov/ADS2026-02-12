package by.it.group551003.kalvinkovskaya.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E element;
        Node<E> nextBucket;
        Node<E> nextOrder;
        Node<E> prevOrder;

        Node(E element, Node<E> nextBucket, Node<E> prevOrder, Node<E> nextOrder) {
            this.element = element;
            this.prevOrder = prevOrder;
            this.nextOrder = nextOrder;
            this.nextBucket = nextBucket;
        }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;
    private int capacity;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        this.capacity = 16;
        this.table = (Node<E>[]) new Node[capacity];
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Node<E>[] newTable = (Node<E>[]) new Node[newCapacity];

        for (int i = 0; i < this.capacity; i++) {
            Node<E> curr = this.table[i];
            while (curr != null) {
                Node<E> nextNode = curr.nextBucket;

                int newHash = (curr.element == null) ? 0 : (curr.element.hashCode() & 0x7FFFFFFF) % newCapacity;

                curr.nextBucket = newTable[newHash];
                newTable[newHash] = curr;

                curr = nextNode;
            }
        }
        this.table = newTable;
        this.capacity = newCapacity;
    }

    private int getHash(Object o) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7FFFFFFF) % capacity;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";

        StringBuilder str = new StringBuilder();
        str.append("[");
        Node<E> currB = head;
        while (currB != null) {
            str.append(currB.element);
            currB = currB.nextOrder;
            if (currB != null) {
                str.append(", ");
            }
        }
        str.append("]");
        return str.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        if (size == 0) return;

        Node<E> currB = head;
        while (currB != null) {
            Node<E> nextNode = currB.nextOrder;
            currB.element = null;
            currB.nextBucket = null;
            currB.nextOrder = null;
            currB.prevOrder = null;
            currB = nextNode;
        }
        for (int i = 0; i < capacity; i++) {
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
    public boolean contains(Object o) {
        int hash = getHash(o);
        Node<E> curr = table[hash];

        while (curr != null) {
            if (o.equals(curr.element)) return true;
            curr = curr.nextBucket;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) {
            return false;
        }

        if ((double) size / capacity >= LOAD_FACTOR) {
            resize(2 * capacity);
        }

        int hash = getHash(e);
        Node<E> newNode = new Node<>(e, null, tail, null);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.nextOrder = newNode;
            tail = newNode;
        }

        newNode.nextBucket = table[hash];
        table[hash] = newNode;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = getHash(o);
        Node<E> toRemove = table[hash];
        Node<E> prevNode = null;

        while (toRemove != null) {
            if (o.equals(toRemove.element)) {
                if (prevNode == null) {
                    table[hash] = toRemove.nextBucket;
                } else {
                    prevNode.nextBucket = toRemove.nextBucket;
                }

                Node<E> prevOrder = toRemove.prevOrder;
                Node<E> nextOrder = toRemove.nextOrder;

                if (prevOrder == null) {
                    head = nextOrder;
                } else {
                    prevOrder.nextOrder = nextOrder;
                }

                if (nextOrder == null) {
                    tail = prevOrder;
                } else {
                    nextOrder.prevOrder = prevOrder;
                }

                toRemove.element = null;
                toRemove.nextBucket = null;
                toRemove.nextOrder = null;
                toRemove.prevOrder = null;

                size--;
                return true;
            }
            prevNode = toRemove;
            toRemove = toRemove.nextBucket;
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
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> nextNode = n.nextOrder;
            if (!c.contains(n.element)) {
                remove(n.element);
                modified = true;
            }
            n = nextNode;
        }
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        Node<E> curr = head;
        while (curr != null) {
            result[i++] = curr.element;
            curr = curr.nextOrder;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        Node<E> curr = head;
        while (curr != null) {
            a[i++] = (T) curr.element;
            curr = curr.nextOrder;
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private Node<E> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                E element = current.element;
                current = current.nextOrder;
                return element;
            }
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Set)) return false;
        Collection<?> c = (Collection<?>) o;
        if (c.size() != size) return false;
        try {
            return containsAll(c);
        } catch (ClassCastException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int h = 0;
        Node<E> curr = head;
        while (curr != null) {
            E e = curr.element;
            if (e != null) {
                h += e.hashCode();
            }
            curr = curr.nextOrder;
        }
        return h;
    }
}