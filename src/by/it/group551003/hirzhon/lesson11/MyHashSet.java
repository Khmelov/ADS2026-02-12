package by.it.group551003.hirzhon.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int INITIAL_BUCKETS = 16;
    private static final double MAX_LOAD_FACTOR = 0.75;

    private static final class BucketNode<E> {
        final E value;
        final int hash;
        BucketNode<E> next;

        BucketNode(E value, int hash, BucketNode<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    private BucketNode<E>[] buckets = (BucketNode<E>[]) new BucketNode[INITIAL_BUCKETS];
    private int count = 0;

    private static int mixHash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int slotFor(int hash, int capacity) {
        return hash & (capacity - 1);
    }

    @SuppressWarnings("unchecked")
    private void rehash() {
        int nextCap = buckets.length << 1;
        BucketNode<E>[] grown = (BucketNode<E>[]) new BucketNode[nextCap];
        for (BucketNode<E> head : buckets) {
            BucketNode<E> cur = head;
            while (cur != null) {
                BucketNode<E> follow = cur.next;
                int idx = slotFor(cur.hash, nextCap);
                cur.next = grown[idx];
                grown[idx] = cur;
                cur = follow;
            }
        }
        buckets = grown;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (BucketNode<E> head : buckets) {
            for (BucketNode<E> cur = head; cur != null; cur = cur.next) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
            }
        }
        return sb.append(']').toString();
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = (BucketNode<E>[]) new BucketNode[INITIAL_BUCKETS];
        count = 0;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean add(E element) {
        int h = mixHash(element);
        int idx = slotFor(h, buckets.length);
        for (BucketNode<E> cur = buckets[idx]; cur != null; cur = cur.next) {
            if (cur.hash == h && Objects.equals(cur.value, element)) return false;
        }
        buckets[idx] = new BucketNode<>(element, h, buckets[idx]);
        count++;
        if (count > buckets.length * MAX_LOAD_FACTOR) rehash();
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int h = mixHash(element);
        int idx = slotFor(h, buckets.length);
        BucketNode<E> prev = null;
        BucketNode<E> cur = buckets[idx];
        while (cur != null) {
            if (cur.hash == h && Objects.equals(cur.value, element)) {
                if (prev == null) {
                    buckets[idx] = cur.next;
                } else {
                    prev.next = cur.next;
                }
                count--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object element) {
        int h = mixHash(element);
        int idx = slotFor(h, buckets.length);
        for (BucketNode<E> cur = buckets[idx]; cur != null; cur = cur.next) {
            if (cur.hash == h && Objects.equals(cur.value, element)) return true;
        }
        return false;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) {
            if (!contains(x)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E x : c) {
            if (add(x)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object x : c) {
            if (remove(x)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        for (int i = 0; i < buckets.length; i++) {
            BucketNode<E> prev = null;
            BucketNode<E> cur = buckets[i];
            while (cur != null) {
                if (!c.contains(cur.value)) {
                    if (prev == null) {
                        buckets[i] = cur.next;
                    } else {
                        prev.next = cur.next;
                    }
                    count--;
                    modified = true;
                } else {
                    prev = cur;
                }
                cur = cur.next;
            }
        }
        return modified;
    }

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
