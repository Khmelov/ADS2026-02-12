package by.it.group551004.fedkovich.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {
    private static class Node<E> {
        E value;
        Node<E> hashNext;
        Node<E> before;
        Node<E> after;

        Node(E value) {
            this.value = value;
        }
    }

    private Node<E>[] buckets = new Node[16];
    private Node<E> head;
    private Node<E> tail;
    private int elementCount = 0;

    private static byte[] convertToBytes(Object obj) {
        if (obj == null)
            return new byte[0];

        if (obj instanceof String s) {
            return s.getBytes();
        }

        if (obj instanceof Integer i) {
            byte[] bytes = new byte[Integer.BYTES];

            for (int j = 0; j < Integer.BYTES; ++j) {
                int sel = (j * Byte.SIZE);
                bytes[j] = (byte) (i >>> sel);
            }

            return bytes;
        }

        throw new UnsupportedOperationException();
    }

    private int fnv1a32(byte[] data) {
        int FNV_PRIME = 16777619;
        int hash = 0x811c9dc5;

        for (byte b : data) {
            hash ^= (b & 0xff);
            hash *= FNV_PRIME;
        }

        return hash;
    }

    private int hashOf(Object obj) {
        return fnv1a32(convertToBytes(obj));
    }

    private int bucketIndex(Object obj) {
        return Math.floorMod(hashOf(obj), buckets.length);
    }

    private void rehash() {
        int newCap = buckets.length * 2;
        buckets = new Node[newCap];

        for (Node<E> node = head; node != null; node = node.after) {
            int idx = Math.floorMod(hashOf(node.value), newCap);
            node.hashNext = buckets[idx];
            buckets[idx] = node;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (Node<E> node = head; node != null; node = node.after) {
            if (!first)
                sb.append(", ");
            sb.append(node.value);
            first = false;
        }

        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return elementCount;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; ++i) {
            buckets[i] = null;
        }
        head = null;
        tail = null;
        elementCount = 0;
    }

    @Override
    public boolean isEmpty() {
        return elementCount == 0;
    }

    @Override
    public boolean add(E e) {
        int idx = bucketIndex(e);
        Node<E> node = buckets[idx];

        while (node != null) {
            if (Objects.equals(node.value, e)) {
                return false;
            }
            node = node.hashNext;
        }

        if (elementCount + 1 > buckets.length * 0.75) {
            rehash();
            idx = bucketIndex(e);
        }

        Node<E> newNode = new Node<>(e);
        newNode.hashNext = buckets[idx];
        buckets[idx] = newNode;

        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.after = newNode;
            newNode.before = tail;
            tail = newNode;
        }

        elementCount++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = bucketIndex(o);
        Node<E> node = buckets[idx];
        Node<E> prev = null;

        while (node != null) {
            if (Objects.equals(node.value, o)) {
                if (prev == null) {
                    buckets[idx] = node.hashNext;
                } else {
                    prev.hashNext = node.hashNext;
                }

                if (node.before != null) {
                    node.before.after = node.after;
                } else {
                    head = node.after;
                }

                if (node.after != null) {
                    node.after.before = node.before;
                } else {
                    tail = node.before;
                }

                elementCount--;
                return true;
            }
            prev = node;
            node = node.hashNext;
        }

        return false;
    }

    @Override
    public boolean contains(Object o) {
        int idx = bucketIndex(o);
        Node<E> node = buckets[idx];

        while (node != null) {
            if (Objects.equals(node.value, o)) {
                return true;
            }
            node = node.hashNext;
        }

        return false;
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
        Node<E> node = head;

        while (node != null) {
            Node<E> next = node.after;
            if (!c.contains(node.value)) {
                remove(node.value);
                changed = true;
            }
            node = next;
        }

        return changed;
    }

    // ------------ OPTIONAL --------------
    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }
}
