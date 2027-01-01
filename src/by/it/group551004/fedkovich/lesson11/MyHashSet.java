package by.it.group551004.fedkovich.lesson11;

import java.security.InvalidParameterException;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {
    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E e) {
            value = e;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == null)
                return false;

            Node<E> other = (Node<E>) obj;
            return value == null ? other.value == null : value.equals(other.value);
        }
    }

    private Node<E>[] buckets = new Node[16];
    final double targetLoadFactor = 0.8;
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

    private static int fnv1a32(Object... values) {
        int FNV_PRIME = 16777619;
        int hash = 0x811c9dc5;

        for (Object obj : values) {
            byte[] bytes = convertToBytes(obj);

            for (byte b : bytes) {
                hash ^= (b & 0xff);
                hash *= FNV_PRIME;
            }
        }

        return hash;
    }

    private double loadFactor(int cap) {
        return (double) elementCount / cap;
    }

    private void addFromLinkedList(Node<E> list) {
        Node<E> node = list;

        while (node != null) {
            add(node.value);
            node = node.next;
        }
    }

    private void ensureLoadFactorBelowTarget() {
        int newCap = buckets.length;

        while (loadFactor(newCap) > targetLoadFactor) {
            newCap = newCap + (newCap >>> 1);
        }

        if (newCap > buckets.length) {
            Node<E>[] oldBuckets = buckets;
            buckets = new Node[newCap];
            elementCount = 0;

            for (int i = 0; i < oldBuckets.length; ++i) {
                if (oldBuckets[i] == null)
                    continue;

                addFromLinkedList(oldBuckets[i]);
                oldBuckets[i] = null;
            }
        }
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
        elementCount = 0;
    }

    @Override
    public boolean isEmpty() {
        return elementCount == 0;
    }

    @Override
    public boolean add(E e) {
        ensureLoadFactorBelowTarget();

        int hash = fnv1a32(e);
        int index = Math.floorMod(hash, buckets.length);
        Node<E> newNode = new Node<E>(e);
        Node<E> node = buckets[index];

        while (node != null) {
            if (newNode.equals(node)) {
                return false;
            }
            node = node.next;
        }

        newNode.next = buckets[index];
        buckets[index] = newNode;
        elementCount++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = fnv1a32(o);
        int index = Math.floorMod(hash, buckets.length);
        Node<E> node = buckets[index];
        Node<E> prev = null;

        while (node != null) {
            if (node.value == null ? o == null : node.value.equals(o)) {
                if (prev == null) {
                    buckets[index] = node.next;
                } else {
                    prev.next = node.next;
                }
                elementCount--;
                return true;
            }
            prev = node;
            node = node.next;
        }

        return false;
    }

    @Override
    public boolean contains(Object o) {
        int hash = fnv1a32(o);
        Node<E> node = buckets[Math.floorMod(hash, buckets.length)];

        while (node != null) {
            if (node.value == null ? o == null : node.value.equals(o)) {
                return true;
            }
            node = node.next;
        }

        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (Node<E> bucket : buckets) {
            Node<E> node = bucket;

            while (node != null) {
                if (!first)
                    sb.append(", ");

                sb.append(node.value);
                first = false;
                node = node.next;
            }
        }

        sb.append("]");
        return sb.toString();
    }

    // ---------- OPTIONAL -----------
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

    @Override
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

}
