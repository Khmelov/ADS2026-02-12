package by.it.group510902.gordeev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static class Node<E> {
        final E item;
        final int hash;
        Node<E> next;      // односвязный список коллизий в бакете
        Node<E> before;    // связи для порядка добавления
        Node<E> after;

        Node(E item, int hash, Node<E> next) {
            this.item = item;
            this.hash = hash;
            this.next = next;
        }
    }

    private static final int INITIAL_CAPACITY = 16;   // степень двойки
    private static final double LOAD_FACTOR = 0.75;

    private Node<E>[] table;
    private Node<E> head;   // первый добавленный
    private Node<E> tail;   // последний добавленный
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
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
        for (Node<E> bucketHead : old) {
            Node<E> cur = bucketHead;
            while (cur != null) {
                Node<E> nxt = cur.next;
                int idx = indexFor(cur.hash, fresh.length);
                cur.next = fresh[idx];
                fresh[idx] = cur;
                cur = nxt;
            }
        }
        table = fresh;
    }

    private void linkLast(Node<E> n) {
        if (tail == null) {
            head = n;
        } else {
            tail.after = n;
            n.before = tail;
        }
        tail = n;
    }

    private void unlink(Node<E> n) {
        if (n.before == null) {
            head = n.after;
        } else {
            n.before.after = n.after;
        }
        if (n.after == null) {
            tail = n.before;
        } else {
            n.after.before = n.before;
        }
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
        head = null;
        tail = null;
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
                return false;   // повторное добавление порядок не меняет
            }
        }
        Node<E> node = new Node<>(e, h, table[idx]);
        table[idx] = node;
        linkLast(node);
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
                unlink(n);
                size--;
                return true;
            }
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
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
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
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[";
        for (Node<E> n = head; n != null; n = n.after) {
            result += (n.item == this) ? "(this Collection)" : String.valueOf(n.item);
            if (n.after != null) {
                result += ", ";
            }
        }
        return result + "]";
    }


    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = head;
            private Node<E> last = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null) {
                    throw new NoSuchElementException();
                }
                last = nextNode;
                nextNode = nextNode.after;
                return last.item;
            }

            @Override
            public void remove() {
                if (last == null) {
                    throw new IllegalStateException();
                }
                MyLinkedHashSet.this.remove(last.item);
                last = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            arr[i++] = n.item;
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        // без java.lang.reflect.Array новый массив нужного типа не создать,
        // поэтому работает только с достаточно большим переданным массивом
        if (a.length < size) {
            throw new UnsupportedOperationException("array is too small");
        }
        int i = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            a[i++] = (T) n.item;
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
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
        for (Node<E> n = head; n != null; n = n.after) {
            sum += (n.item == null) ? 0 : n.item.hashCode();
        }
        return sum;
    }
}