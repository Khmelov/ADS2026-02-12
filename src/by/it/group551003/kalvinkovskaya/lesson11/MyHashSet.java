package by.it.group551003.kalvinkovskaya.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E item;
        Node<E> next;

        Node(E element, Node<E> next) {
            this.item = element;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;
    private int capacity;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        this.capacity = 16;
        this.table = (Node<E>[]) new Node[capacity];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Node<E>[] oldTable = table;
        table = (Node<E>[]) new Node[newCapacity];
        capacity = newCapacity;
        size = 0;

        for (Node<E> node : oldTable) {
            while (node != null) {
                add(node.item);
                node = node.next;
            }
        }
    }

    private int hash(Object o) {
        if (o == null) {
            return 0;
        }
        return Math.abs(o.hashCode()) % capacity;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }

        int index = hash(o);
        Node<E> curr = table[index];

        while (curr != null) {
            if (o.equals(curr.item)) {
                return true;
            }
            curr = curr.next;
        }
        return false;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            return false;
        }

        int index = hash(o);
        Node<E> curr = table[index];
        Node<E> prev = null;

        while (curr != null) {
            if (o.equals(curr.item)) {
                if (prev == null) {
                    table[index] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        if (e == null) {
            throw new NullPointerException();
        }

        int index = hash(e);

        Node<E> curr = table[index];
        while (curr != null) {
            if (e.equals(curr.item)) {
                return false;
            }
            curr = curr.next;
        }

        table[index] = new Node<>(e, table[index]);
        size++;

        if ((double) size / capacity >= LOAD_FACTOR) {
            resize(2 * capacity);
        }

        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E item : c) {
            if (add(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object item : c) {
            if (remove(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<E> iterator = iterator();
        while (iterator.hasNext()) {
            E item = iterator.next();
            if (!c.contains(item)) {
                iterator.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] array = new Object[size];
        int index = 0;
        for (Node<E> node : table) {
            Node<E> curr = node;
            while (curr != null) {
                array[index++] = curr.item;
                curr = curr.next;
            }
        }
        return array;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
        }

        int index = 0;
        for (Node<E> node : table) {
            Node<E> curr = node;
            while (curr != null) {
                a[index++] = (T) curr.item;
                curr = curr.next;
            }
        }

        if (a.length > size) {
            a[size] = null;
        }

        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int currentIndex = 0;
            private Node<E> currentNode = null;
            private Node<E> lastReturned = null;
            private boolean canRemove = false;

            private void findNextNode() {
                while (currentIndex < capacity && currentNode == null) {
                    currentNode = table[currentIndex++];
                }
            }

            @Override
            public boolean hasNext() {
                if (currentNode != null) {
                    return true;
                }
                findNextNode();
                return currentNode != null;
            }

            @Override
            public E next() {
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }

                lastReturned = currentNode;
                E item = currentNode.item;
                currentNode = currentNode.next;
                canRemove = true;
                return item;
            }

            @Override
            public void remove() {
                if (!canRemove) {
                    throw new IllegalStateException();
                }
                MyHashSet.this.remove(lastReturned.item);
                canRemove = false;
            }
        };
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            sb.append(it.next());
            if (it.hasNext()) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (Node<E> node : table) {
            Node<E> curr = node;
            while (curr != null) {
                if (curr.item != null)
                    hash = curr.item.hashCode();
                else
                    hash = 0;
                curr = curr.next;
            }
        }
        return hash;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Set)) {
            return false;
        }

        Set<?> other = (Set<?>) o;
        if (other.size() != this.size()) {
            return false;
        }

        try {
            return containsAll(other);
        } catch (ClassCastException | NullPointerException e) {
            return false;
        }
    }
}