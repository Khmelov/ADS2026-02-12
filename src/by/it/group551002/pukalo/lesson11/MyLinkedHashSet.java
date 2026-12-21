package by.it.group551002.pukalo.lesson11;

import java.util.Set;
import java.util.Iterator;
import java.util.Collection;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        E value;
        int hash;
        Node<E> bucketNext;   // цепочка в бакете
        Node<E> orderPrev;    // порядок вставки
        Node<E> orderNext;
        Node(E value, int hash, Node<E> bucketNext) {
            this.value = value;
            this.hash = hash;
            this.bucketNext = bucketNext;
        }
    }

    private Node<E>[] table;
    private Node<E> head;    // первый добавленный
    private Node<E> tail;    // последний добавленный
    private int size;
    private static final int INIT_CAP = 16;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[INIT_CAP];
    }

    private static int spread(int h) { return h ^ (h >>> 16); }
    private int index(int hash) { return spread(hash) & (table.length - 1); }

    private void resize() {
        @SuppressWarnings("unchecked")
        Node<E>[] nt = (Node<E>[]) new Node[table.length * 2];
        for (int i = 0; i < table.length; i++) {
            Node<E> cur = table[i];
            while (cur != null) {
                Node<E> nx = cur.bucketNext;
                int idx = spread(cur.hash) & (nt.length - 1);
                cur.bucketNext = nt[idx];
                nt[idx] = cur;
                cur = nx;
            }
        }
        table = nt;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int h = e == null ? 0 : e.hashCode();
        int idx = index(h);
        for (Node<E> cur = table[idx]; cur != null; cur = cur.bucketNext) {
            if (cur.hash == h && (e == null ? cur.value == null : e.equals(cur.value))) {
                return false;
            }
        }
        Node<E> n = new Node<>(e, h, table[idx]);
        table[idx] = n;
        // добавляем в конец порядка вставки
        if (tail == null) {
            head = tail = n;
        } else {
            tail.orderNext = n;
            n.orderPrev = tail;
            tail = n;
        }
        size++;
        if (size > table.length * 0.75f) resize();
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = o == null ? 0 : o.hashCode();
        int idx = index(h);
        Node<E> prev = null;
        Node<E> cur = table[idx];
        while (cur != null) {
            if (cur.hash == h && (o == null ? cur.value == null : o.equals(cur.value))) {
                // вырезаем из бакета
                if (prev == null) table[idx] = cur.bucketNext;
                else prev.bucketNext = cur.bucketNext;
                // вырезаем из порядка вставки
                if (cur.orderPrev != null) cur.orderPrev.orderNext = cur.orderNext;
                else head = cur.orderNext;
                if (cur.orderNext != null) cur.orderNext.orderPrev = cur.orderPrev;
                else tail = cur.orderPrev;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.bucketNext;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int h = o == null ? 0 : o.hashCode();
        int idx = index(h);
        for (Node<E> cur = table[idx]; cur != null; cur = cur.bucketNext) {
            if (cur.hash == h && (o == null ? cur.value == null : o.equals(cur.value))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> cur = head; cur != null; cur = cur.orderNext) {
            if (!first) sb.append(", ");
            sb.append(cur.value);
            first = false;
        }
        return sb.append("]").toString();
    }

    // ------- пакетные операции (обязательны для уровня B) -------

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        // идём по порядку вставки и удаляем то, что есть в c
        Node<E> cur = head;
        while (cur != null) {
            Node<E> nx = cur.orderNext;
            if (c.contains(cur.value)) {
                // повторно используем remove через бакет — но проще вырезать здесь
                // чтобы не искать снова, удалим по значению
                remove(cur.value);
                changed = true;
            }
            cur = nx;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> nx = cur.orderNext;
            if (!c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = nx;
        }
        return changed;
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}