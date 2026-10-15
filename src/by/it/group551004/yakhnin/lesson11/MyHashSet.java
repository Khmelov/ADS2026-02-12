package by.it.group551004.yakhnin.lesson11;

import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    private Node<E>[] buckets;
    private int size;

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        buckets = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    // ==================== Обязательные ====================

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) {
            buckets[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {

        // TODO: если size > capacity * LOAD_FACTOR → resize()
        // TODO: вычислить index, пройтись по цепочке,
        //       если нашли equals — return false
        //       иначе вставить в голову списка, size++, return true
        return false;
    }

    @Override
    public boolean remove(Object o) {
        // TODO: найти бакет, пройтись по цепочке,
        //       разорвать связь, size--, return true
        //       если не нашли — return false
        return false;
    }

    @Override
    public boolean contains(Object o) {
        // TODO: найти бакет, пройтись по цепочке,
        //       вернуть true, если equals совпал
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean firstFlag = true;
        for (int i = 0; i < buckets.length; i++) {
            for (Node<E> cur = buckets[i]; cur != null; cur = cur.next) {
                if (!firstFlag) sb.append(", ");
                sb.append(cur.item);
                firstFlag = false;
            }
        }
        return sb.append("]").toString();
    }

    // ==================== Вспомогательные ====================

    private int indexFor(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return (h & 0x7FFFFFFF) % buckets.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];
        size = 0;
        for (int i = 0; i < old.length; i++) {
            for (Node<E> cur = old[i]; cur != null; ) {
                Node<E> next = cur.next;
                add(cur.item);   // перехеширование
                cur = next;
            }
        }
    }

    // ==================== Заглушки ====================

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
}