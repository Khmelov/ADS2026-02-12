package by.it.group551002.loiko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        Node<E> next;
        Node(E value) { this.value = value; }
    }

    private Node<E>[] buckets;
    private int size;
    private int threshold;

    public MyHashSet() {
        buckets = (Node<E>[]) new Node[16];
        threshold = (int) (16 * 0.75f);
    }

    private int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        h ^= (h >>> 16);
        return h & (buckets.length - 1);
    }

    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];
        threshold = (int) (buckets.length * 0.75f);
        size = 0;
        for (Node<E> head : old) {
            Node<E> cur = head;
            while (cur != null) {
                Node<E> next = cur.next;
                int idx = hash(cur.value);
                cur.next = buckets[idx];
                buckets[idx] = cur;
                size++;
                cur = next;
            }
        }
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        if (size + 1 > threshold) resize();
        int idx = hash(e);
        Node<E> cur = buckets[idx];
        while (cur != null) {
            if (cur.value == null ? e == null : cur.value.equals(e)) return false;
            cur = cur.next;
        }
        Node<E> n = new Node<>(e);
        n.next = buckets[idx];
        buckets[idx] = n;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = hash(o);
        Node<E> cur = buckets[idx];
        Node<E> prev = null;
        while (cur != null) {
            if (cur.value == null ? o == null : cur.value.equals(o)) {
                if (prev == null) buckets[idx] = cur.next;
                else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int idx = hash(o);
        Node<E> cur = buckets[idx];
        while (cur != null) {
            if (cur.value == null ? o == null : cur.value.equals(o)) return true;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            while (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < buckets.length; i++) {
            Node<E> cur = buckets[i];
            Node<E> prev = null;
            while (cur != null) {
                if (!c.contains(cur.value)) {
                    if (prev == null) buckets[i] = cur.next;
                    else prev.next = cur.next;
                    size--;
                    changed = true;
                    cur = (prev == null) ? buckets[i] : prev.next;
                } else {
                    prev = cur;
                    cur = cur.next;
                }
            }
        }
        return changed;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> head : buckets) {
            Node<E> cur = head;
            while (cur != null) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
                cur = cur.next;
            }
        }
        return sb.append("]").toString();
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        int i = 0;
        for (Node<E> head : buckets) {
            Node<E> cur = head;
            while (cur != null) { arr[i++] = cur.value; cur = cur.next; }
        }
        return arr;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        int i = 0;
        for (Node<E> head : buckets) {
            Node<E> cur = head;
            while (cur != null) { a[i++] = (T) cur.value; cur = cur.next; }
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucket = 0;
            private Node<E> cur = null;

            @Override public boolean hasNext() {
                if (cur != null) return true;
                while (bucket < buckets.length && buckets[bucket] == null) bucket++;
                return bucket < buckets.length;
            }
            @Override public E next() {
                if (cur == null) {
                    while (bucket < buckets.length && buckets[bucket] == null) bucket++;
                    if (bucket >= buckets.length) throw new NoSuchElementException();
                    cur = buckets[bucket++];
                }
                E v = cur.value;
                cur = cur.next;
                return v;
            }
        };
    }
}