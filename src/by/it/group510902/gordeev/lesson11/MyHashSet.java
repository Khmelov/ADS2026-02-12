package by.it.group510902.gordeev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E item;
        final int hash;
        Node<E> next;

        Node(E item, int hash, Node<E> next) {
            this.item = item;
            this.hash = hash;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;   // степень двойки
    private static final double LOAD_FACTOR = 0.75;

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[INITIAL_CAPACITY];
    }


    private static int hashOf(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private static boolean same(Object a, Object b) {
        return a == b || (a != null && a.equals(b));
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = table;
        Node<E>[] fresh = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> head : old) {
            Node<E> cur = head;
            while (cur != null) {
                Node<E> next = cur.next;
                int idx = indexFor(cur.hash, fresh.length);
                cur.next = fresh[idx];
                fresh[idx] = cur;
                cur = next;
            }
        }
        table = fresh;
    }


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
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        int h = hashOf(o);
        for (Node<E> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && same(n.item, o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        int h = hashOf(e);
        int idx = indexFor(h, table.length);
        for (Node<E> n = table[idx]; n != null; n = n.next) {
            if (n.hash == h && same(n.item, e)) {
                return false;
            }
        }
        table[idx] = new Node<>(e, h, table[idx]);
        size++;
        if (size > table.length * LOAD_FACTOR) {
            resize();
        }
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = hashOf(o);
        int idx = indexFor(h, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[idx]; n != null; prev = n, n = n.next) {
            if (n.hash == h && same(n.item, o)) {
                if (prev == null) {
                    table[idx] = n.next;
                } else {
                    prev.next = n.next;
                }
                size--;
                return true;
            }
        }
        return false;
    }


    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[";
        boolean first = true;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                if (!first) {
                    result += ", ";
                }
                result += (n.item == this) ? "(this Collection)" : String.valueOf(n.item);
                first = false;
            }
        }
        return result + "]";
    }


    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucket = -1;
            private Node<E> next = null;
            private Node<E> last = null;

            { advance(); }

            private void advance() {
                if (next != null) {
                    next = next.next;
                }
                while (next == null && ++bucket < table.length) {
                    next = table[bucket];
                }
            }

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) {
                    throw new NoSuchElementException();
                }
                last = next;
                advance();
                return last.item;
            }

            @Override
            public void remove() {
                if (last == null) {
                    throw new IllegalStateException();
                }
                MyHashSet.this.remove(last.item);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        int i = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                arr[i++] = n.item;
            }
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        // создать массив нужного типа без java.lang.reflect.Array нельзя,
        // поэтому поддерживаем только случай, когда переданный массив достаточно большой
        if (a.length < size) {
            throw new UnsupportedOperationException("array is too small");
        }
        int i = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                a[i++] = (T) n.item;
            }
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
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
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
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
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Set)) {
            return false;
        }
        Set<?> other = (Set<?>) o;
        return other.size() == size && containsAll(other);
    }

    @Override
    public int hashCode() {
        int sum = 0;
        for (Node<E> head : table) {
            for (Node<E> n = head; n != null; n = n.next) {
                sum += (n.item == null) ? 0 : n.item.hashCode();
            }
        }
        return sum;
    }
}