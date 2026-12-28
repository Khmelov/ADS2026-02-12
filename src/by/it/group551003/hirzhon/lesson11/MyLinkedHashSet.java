package by.it.group551003.hirzhon.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int BASE_CAPACITY = 16;
    private static final double LOAD_LIMIT = 0.75;

    private static final class ChainNode<E> {
        final E item;
        final int hash;
        ChainNode<E> bucketNext;
        ChainNode<E> orderPrev;
        ChainNode<E> orderNext;

        ChainNode(E item, int hash, ChainNode<E> bucketNext) {
            this.item = item;
            this.hash = hash;
            this.bucketNext = bucketNext;
        }
    }

    @SuppressWarnings("unchecked")
    private ChainNode<E>[] table = (ChainNode<E>[]) new ChainNode[BASE_CAPACITY];
    private ChainNode<E> firstInserted;
    private ChainNode<E> lastInserted;
    private int count = 0;

    private static int spreadHash(Object key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    private int bucketIndex(int hash, int len) {
        return hash & (len - 1);
    }

    private void appendOrder(ChainNode<E> node) {
        if (lastInserted == null) {
            firstInserted = node;
            lastInserted = node;
        } else {
            lastInserted.orderNext = node;
            node.orderPrev = lastInserted;
            lastInserted = node;
        }
    }

    private void unlinkOrder(ChainNode<E> node) {
        ChainNode<E> before = node.orderPrev;
        ChainNode<E> after = node.orderNext;
        if (before == null) {
            firstInserted = after;
        } else {
            before.orderNext = after;
        }
        if (after == null) {
            lastInserted = before;
        } else {
            after.orderPrev = before;
        }
        node.orderPrev = null;
        node.orderNext = null;
    }

    @SuppressWarnings("unchecked")
    private void growTable() {
        int nextCap = table.length << 1;
        ChainNode<E>[] nextTable = (ChainNode<E>[]) new ChainNode[nextCap];
        for (ChainNode<E> cur = firstInserted; cur != null; cur = cur.orderNext) {
            int idx = bucketIndex(cur.hash, nextCap);
            cur.bucketNext = nextTable[idx];
            nextTable[idx] = cur;
        }
        table = nextTable;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (ChainNode<E> cur = firstInserted; cur != null; cur = cur.orderNext) {
            if (cur != firstInserted) sb.append(", ");
            sb.append(cur.item);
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
        table = (ChainNode<E>[]) new ChainNode[BASE_CAPACITY];
        firstInserted = null;
        lastInserted = null;
        count = 0;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean add(E element) {
        int h = spreadHash(element);
        int idx = bucketIndex(h, table.length);
        for (ChainNode<E> cur = table[idx]; cur != null; cur = cur.bucketNext) {
            if (cur.hash == h && Objects.equals(cur.item, element)) return false;
        }
        ChainNode<E> created = new ChainNode<>(element, h, table[idx]);
        table[idx] = created;
        appendOrder(created);
        count++;
        if (count > table.length * LOAD_LIMIT) growTable();
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int h = spreadHash(element);
        int idx = bucketIndex(h, table.length);
        ChainNode<E> prev = null;
        ChainNode<E> cur = table[idx];
        while (cur != null) {
            if (cur.hash == h && Objects.equals(cur.item, element)) {
                if (prev == null) {
                    table[idx] = cur.bucketNext;
                } else {
                    prev.bucketNext = cur.bucketNext;
                }
                unlinkOrder(cur);
                count--;
                return true;
            }
            prev = cur;
            cur = cur.bucketNext;
        }
        return false;
    }

    @Override
    public boolean contains(Object element) {
        int h = spreadHash(element);
        int idx = bucketIndex(h, table.length);
        for (ChainNode<E> cur = table[idx]; cur != null; cur = cur.bucketNext) {
            if (cur.hash == h && Objects.equals(cur.item, element)) return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object x : c) {
            if (!contains(x)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E x : c) {
            if (add(x)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object x : c) {
            if (remove(x)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        ChainNode<E> cur = firstInserted;
        while (cur != null) {
            ChainNode<E> nextNode = cur.orderNext;
            if (!c.contains(cur.item)) {
                remove(cur.item);
                changed = true;
            }
            cur = nextNode;
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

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
