package by.it.group551001.bolbas.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе хеш-таблицы (массив + односвязные списки для коллизий),
 * которое помнит порядок добавления элементов (двусвязный список before/after).
 */
public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E key;
        final int hash;
        Node<E> next;   // следующий в цепочке коллизий
        Node<E> before; // предыдущий по порядку добавления
        Node<E> after;  // следующий по порядку добавления

        Node(E key, int hash, Node<E> next) {
            this.key = key;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private Node<E> head;
    private Node<E> tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[16];
    }

    /* ---------- служебные методы ---------- */

    private static int hash(Object key) {
        int h = key == null ? 0 : key.hashCode();
        return h ^ (h >>> 16);
    }

    private static boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    private Node<E> find(Object key) {
        int h = hash(key);
        for (Node<E> n = table[h & (table.length - 1)]; n != null; n = n.next) {
            if (n.hash == h && same(key, n.key)) return n;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        // порядок добавления хранится отдельно, поэтому просто перекладываем узлы
        for (Node<E> n = head; n != null; n = n.after) {
            int idx = n.hash & (bigger.length - 1);
            n.next = bigger[idx];
            bigger[idx] = n;
        }
        table = bigger;
    }

    /* ---------- основные операции ---------- */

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
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) != null;
    }

    @Override
    public boolean add(E e) {
        if (find(e) != null) return false;
        if (size >= table.length * 3 / 4) resize();
        int h = hash(e);
        int idx = h & (table.length - 1);
        Node<E> n = new Node<>(e, h, table[idx]);
        table[idx] = n;
        // добавляем в конец списка порядка добавления
        n.before = tail;
        if (tail == null) head = n;
        else tail.after = n;
        tail = n;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = hash(o);
        int idx = h & (table.length - 1);
        Node<E> prev = null;
        for (Node<E> n = table[idx]; n != null; prev = n, n = n.next) {
            if (n.hash == h && same(o, n.key)) {
                // убираем из цепочки коллизий
                if (prev == null) table[idx] = n.next;
                else prev.next = n.next;
                // убираем из списка порядка добавления
                if (n.before == null) head = n.after;
                else n.before.after = n.after;
                if (n.after == null) tail = n.before;
                else n.after.before = n.before;
                size--;
                return true;
            }
        }
        return false;
    }

    /* ---------- методы коллекции ---------- */

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.after;
            if (c.contains(n.key)) {
                remove(n.key);
                modified = true;
            }
            n = next;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.after;
            if (!c.contains(n.key)) {
                remove(n.key);
                modified = true;
            }
            n = next;
        }
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) result[i++] = n.key;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) a[i++] = (T) n.key;
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> next = head;
            private Node<E> last = null;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                last = next;
                next = next.after;
                return last.key;
            }

            @Override
            public void remove() {
                if (last == null) throw new IllegalStateException();
                MyLinkedHashSet.this.remove(last.key);
                last = null;
            }
        };
    }

    /* ---------- toString / equals / hashCode ---------- */

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.after) {
            if (n != head) sb.append(", ");
            sb.append(n.key == this ? "(this Collection)" : n.key);
        }
        return sb.append(']').toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Set)) return false;
        Set<?> other = (Set<?>) o;
        return other.size() == size && containsAll(other);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            h += n.key == null ? 0 : n.key.hashCode();
        }
        return h;
    }
}

