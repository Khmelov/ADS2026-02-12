package by.it.group510901.derebchinskii.lesson11;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

final class HashTable<E> {
    private static final class Node<E> {
        final E value;
        final int hash;
        Node<E> bucketNext;
        Node<E> previous;
        Node<E> next;

        Node(E value, int hash) {
            this.value = value;
            this.hash = hash;
        }
    }

    private Node<E>[] buckets = newBuckets(16);
    private Node<E> first;
    private Node<E> last;
    private int size;

    @SuppressWarnings("unchecked")
    private Node<E>[] newBuckets(int capacity) { return (Node<E>[]) new Node<?>[capacity]; }

    int size() { return size; }

    private int hash(Object value) {
        int code = Objects.hashCode(value);
        return code ^ (code >>> 16);
    }

    private int slot(int hash) { return hash & (buckets.length - 1); }

    private Node<E> find(Object value, int hash) {
        for (Node<E> node = buckets[slot(hash)]; node != null; node = node.bucketNext) {
            if (node.hash == hash && Objects.equals(value, node.value)) return node;
        }
        return null;
    }

    boolean contains(Object value) { return find(value, hash(value)) != null; }

    boolean add(E value) {
        int hash = hash(value);
        if (find(value, hash) != null) return false;
        if (size >= buckets.length - buckets.length / 4) {
            buckets = newBuckets(buckets.length * 2);
            for (Node<E> node = first; node != null; node = node.next) addToBucket(node);
        }
        Node<E> node = new Node<>(value, hash);
        addToBucket(node);
        node.previous = last;
        if (last == null) first = node;
        else last.next = node;
        last = node;
        size++;
        return true;
    }

    private void addToBucket(Node<E> node) {
        int index = slot(node.hash);
        node.bucketNext = buckets[index];
        buckets[index] = node;
    }

    boolean remove(Object value) {
        Node<E> target = find(value, hash(value));
        if (target == null) return false;
        unlink(target);
        return true;
    }

    private void unlink(Node<E> target) {
        int index = slot(target.hash);
        Node<E> previous = null;
        Node<E> node = buckets[index];
        while (node != target) {
            previous = node;
            node = node.bucketNext;
        }
        if (previous == null) buckets[index] = node.bucketNext;
        else previous.bucketNext = node.bucketNext;
        if (node.previous == null) first = node.next;
        else node.previous.next = node.next;
        if (node.next == null) last = node.previous;
        else node.next.previous = node.previous;
        size--;
    }

    void clear() {
        buckets = newBuckets(16);
        first = null;
        last = null;
        size = 0;
    }

    Iterator<E> iterator() {
        return new Iterator<>() {
            private Node<E> next = first;
            private Node<E> returned;

            public boolean hasNext() { return next != null; }

            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                returned = next;
                next = next.next;
                return returned.value;
            }

            public void remove() {
                if (returned == null) throw new IllegalStateException();
                unlink(returned);
                returned = null;
            }
        };
    }
}
