package by.it.group551004.fedkovich.lesson11;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {
    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E e) {
            value = e;
        }
    }

    private Node<E>[] buckets = new Node[16];
    private int len;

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
        Node<E>[] oldBuckets = buckets;
        buckets = new Node[newCap];

        for (int i = 0; i < oldBuckets.length; ++i) {
            Node<E> node = oldBuckets[i];
            while (node != null) {
                Node<E> next = node.next;
                int idx = Math.floorMod(hashOf(node.value), newCap);
                node.next = buckets[idx];
                buckets[idx] = node;
                node = next;
            }
        }
    }

    @Override
    public String toString() {
        List<E> elements = new ArrayList<>();

        for (Node<E> bucket : buckets) {
            Node<E> node = bucket;
            while (node != null) {
                elements.add(node.value);
                node = node.next;
            }
        }

        elements.sort((a, b) -> ((Comparable<E>) a).compareTo(b));

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (E e : elements) {
            if (!first)
                sb.append(", ");
            sb.append(e);
            first = false;
        }

        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return len;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; ++i) {
            buckets[i] = null;
        }
        len = 0;
    }

    @Override
    public boolean isEmpty() {
        return len == 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) {
            throw new NullPointerException();
        }

        int idx = bucketIndex(e);
        Node<E> node = buckets[idx];

        while (node != null) {
            if (Objects.equals(node.value, e)) {
                return false;
            }
            node = node.next;
        }

        if (len + 1 > buckets.length * 0.8) {
            rehash();
            idx = bucketIndex(e);
        }

        Node<E> newNode = new Node<>(e);
        newNode.next = buckets[idx];
        buckets[idx] = newNode;
        len++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            throw new NullPointerException();
        }

        int idx = bucketIndex(o);
        Node<E> node = buckets[idx];
        Node<E> prev = null;

        while (node != null) {
            if (Objects.equals(node.value, o)) {
                if (prev == null) {
                    buckets[idx] = node.next;
                } else {
                    prev.next = node.next;
                }
                len--;
                return true;
            }
            prev = node;
            node = node.next;
        }

        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            throw new NullPointerException();
        }

        int idx = bucketIndex(o);
        Node<E> node = buckets[idx];

        while (node != null) {
            if (Objects.equals(node.value, o)) {
                return true;
            }
            node = node.next;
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

        for (int i = 0; i < buckets.length; ++i) {
            Node<E> node = buckets[i];
            Node<E> prev = null;

            while (node != null) {
                if (!c.contains(node.value)) {
                    if (prev == null) {
                        buckets[i] = node.next;
                        node = buckets[i];
                    } else {
                        prev.next = node.next;
                        node = prev.next;
                    }
                    len--;
                    changed = true;
                } else {
                    prev = node;
                    node = node.next;
                }
            }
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
