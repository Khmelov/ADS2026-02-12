package by.it.group551002.loiko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        int hash;
        Node<E> next;
        Node<E> orderPrev;
        Node<E> orderNext;

        Node(E value, int hash) {
            this.value = value;
            this.hash = hash;
        }
    }

    private Node<E>[] buckets;
    private Node<E> orderHead;
    private Node<E> orderTail;
    private int size;

    public MyLinkedHashSet() {
        buckets = (Node<E>[]) new Node[16];
        orderHead = null;
        orderTail = null;
    }

    private static int spread(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);
    }

    private int indexFor(int h, int cap) {
        return h & (cap - 1);
    }

    private void resize(int newCap) {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[newCap];
        for (Node<E> head : old) {
            Node<E> cur = head;
            while (cur != null) {
                Node<E> next = cur.next;
                int idx = indexFor(cur.hash, newCap);
                cur.next = buckets[idx];
                buckets[idx] = cur;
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
        orderHead = null;
        orderTail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int h = spread(e);
        int idx = indexFor(h, buckets.length);

        Node<E> cur = buckets[idx];
        while (cur != null) {
            if (cur.hash == h && (cur.value == null ? e == null : cur.value.equals(e))) return false;
            cur = cur.next;
        }

        if (size + 1 > (int) (buckets.length * 0.75f)) {
            resize(buckets.length * 2);
            idx = indexFor(h, buckets.length);
        }

        Node<E> n = new Node<>(e, h);
        n.next = buckets[idx];
        buckets[idx] = n;

        if (orderTail == null) {
            orderHead = orderTail = n;
        } else {
            n.orderPrev = orderTail;
            orderTail.orderNext = n;
            orderTail = n;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = spread(o);
        int idx = indexFor(h, buckets.length);
        Node<E> cur = buckets[idx];
        Node<E> prev = null;
        while (cur != null) {
            if (cur.hash == h && (cur.value == null ? o == null : cur.value.equals(o))) {
                if (prev == null) buckets[idx] = cur.next;
                else prev.next = cur.next;

                if (cur.orderPrev != null) cur.orderPrev.orderNext = cur.orderNext;
                else orderHead = cur.orderNext;
                if (cur.orderNext != null) cur.orderNext.orderPrev = cur.orderPrev;
                else orderTail = cur.orderPrev;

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
        int h = spread(o);
        int idx = indexFor(h, buckets.length);
        Node<E> cur = buckets[idx];
        while (cur != null) {
            if (cur.hash == h && (cur.value == null ? o == null : cur.value.equals(o))) return true;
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
        if (size == 0 || c.isEmpty()) return false;
        boolean changed = false;
        Node<E> cur = orderHead;
        while (cur != null) {
            Node<E> next = cur.orderNext;
            if (c.contains(cur.value)) {
                unlink(cur);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (size == 0) return false;
        boolean changed = false;
        Node<E> cur = orderHead;
        while (cur != null) {
            Node<E> next = cur.orderNext;
            if (!c.contains(cur.value)) {
                unlink(cur);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    private void unlink(Node<E> n) {
        int idx = indexFor(n.hash, buckets.length);
        Node<E> cur = buckets[idx];
        Node<E> prev = null;
        while (cur != null && cur != n) {
            prev = cur;
            cur = cur.next;
        }
        if (cur != null) {
            if (prev == null) buckets[idx] = cur.next;
            else prev.next = cur.next;
        }

        if (n.orderPrev != null) n.orderPrev.orderNext = n.orderNext;
        else orderHead = n.orderNext;
        if (n.orderNext != null) n.orderNext.orderPrev = n.orderPrev;
        else orderTail = n.orderPrev;
        size--;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = orderHead;
        boolean first = true;
        while (cur != null) {
            if (!first) sb.append(", ");
            sb.append(cur.value);
            first = false;
            cur = cur.orderNext;
        }
        return sb.append("]").toString();
    }

    @Override
    public Object[] toArray() {
        Object[] a = new Object[size];
        int i = 0;
        for (Node<E> cur = orderHead; cur != null; cur = cur.orderNext) a[i++] = cur.value;
        return a;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        int i = 0;
        for (Node<E> cur = orderHead; cur != null; cur = cur.orderNext) a[i++] = (T) cur.value;
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> cur = orderHead;
            @Override public boolean hasNext() { return cur != null; }
            @Override public E next() {
                if (cur == null) throw new NoSuchElementException();
                E v = cur.value;
                cur = cur.orderNext;
                return v;
            }
        };
    }
}