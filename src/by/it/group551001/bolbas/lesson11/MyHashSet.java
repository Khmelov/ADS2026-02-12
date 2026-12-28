package by.it.group551001.bolbas.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Множество на основе хеш-таблицы: массив корзин + односвязный список для коллизий.
 * Порядок элементов в toString() не определён.
 */
public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E key;
        final int hash;
        Node<E> next;

        Node(E key, int hash, Node<E> next) {
            this.key = key;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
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
        Node<E>[] old = table;
        Node<E>[] bigger = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> head : old) {
            Node<E> n = head;
            while (n != null) {
                Node<E> next = n.next;
                int idx = n.hash & (bigger.length - 1);
                n.next = bigger[idx];
                bigger[idx] = n;
                n = next;
            }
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
        table[idx] = new Node<>(e, h, table[idx]);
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
                if (prev == null) table[idx] = n.next;
                else prev.next = n.next;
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
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) result[i++] = n.key;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) a[i++] = (T) n.key;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucket = 0;
            private Node<E> next = null;
            private Node<E> last = null;

            {
                advance();
            }

            private void advance() {
                if (next != null) next = next.next;
                while (next == null && bucket < table.length) {
                    next = table[bucket++];
                }
            }

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) throw new NoSuchElementException();
                last = next;
                advance();
                return last.key;
            }

            @Override
            public void remove() {
                if (last == null) throw new IllegalStateException();
                MyHashSet.this.remove(last.key);
                last = null;
            }
        };
    }

    /* ---------- toString / equals / hashCode ---------- */

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(n.key == this ? "(this Collection)" : n.key);
            }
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
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                h += n.key == null ? 0 : n.key.hashCode();
            }
        }
        return h;
    }
}

