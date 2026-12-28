package by.it.group510902.mikhnovets.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyLinkedHashSet<E> implements Set<E> {

    //с запоминанием порядка добаления

    private static class Node<E> {
        final E key;
        final int hash;
        Node<E> next;      // цепочка коллизий (односвязный список)
        Node<E> before;    // порядок добавления (двусвязный список)
        Node<E> after;

        Node(E key, int hash) {
            this.key = key;
            this.hash = hash;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private Node<E> head;   // самый старый элемент
    private Node<E> tail;   // самый новый элемент
    private int size = 0;

    private static int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static int indexFor(int hash, int length) {
        //возвращаем индекс по которому нужно добавить элемент
        return hash & (length - 1);
    }

    private Node<E> find(Object o) {
        int h = hash(o);
        for (Node<E> n = table[indexFor(h, table.length)]; n != null; n = n.next) {
            if (n.hash == h && eq(o, n.key)) return n;
        }
        return null;
    }

    private void resize() {
        Node<E>[] old = table;
        Node<E>[] newTable = (Node<E>[]) new Node[old.length * 2];
        for (Node<E> first : old) {
            Node<E> n = first;
            while (n != null) {
                Node<E> next = n.next;
                int i = indexFor(n.hash, newTable.length);
                n.next = newTable[i];
                newTable[i] = n;
                n = next;
            }
        }
        table = newTable;
    }

    // удаляет узел и из цепочки коллизий, и из списка порядка добавления
    private void removeNode(Node<E> target) {
        int i = indexFor(target.hash, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[i]; n != null; prev = n, n = n.next) {
            if (n == target) {
                if (prev == null) table[i] = n.next; else prev.next = n.next;
                break;
            }
        }
        //если таргет голова
        if (target.before == null) head = target.after; else target.before.after = target.after;
        if (target.after == null) tail = target.before; else target.after.before = target.before;
        size--;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.after) {
            sb.append(n.key);
            if (n.after != null) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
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
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (find(e) != null) return false;
        //порог загрузки кот. мб
        if (size + 1 > table.length * 3 / 4) resize();
        int h = hash(e);
        int i = indexFor(h, table.length);
        Node<E> n = new Node<>(e, h);
        n.next = table[i];
        table[i] = n;
        // в конец списка порядка добавления
        n.before = tail;
        if (tail == null) head = n; else tail.after = n;
        tail = n;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        Node<E> n = find(o);
        if (n == null) return false;
        removeNode(n);
        return true;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) != null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return bulkRemove(c, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return bulkRemove(c, false);
    }

    private boolean bulkRemove(Collection<?> c, boolean removeIfContained) {
        boolean changed = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.after;
            if (c.contains(n.key) == removeIfContained) {
                removeNode(n);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int k = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            result[k++] = n.key;
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int k = 0;
        for (Node<E> n = head; n != null; n = n.after) {
            a[k++] = (T) n.key;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> cur = head;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new RuntimeException("NoSuchElement");
                E key = cur.key;
                cur = cur.after;
                return key;
            }
        };
    }
}