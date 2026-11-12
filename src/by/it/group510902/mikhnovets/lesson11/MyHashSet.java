package by.it.group510902.mikhnovets.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@SuppressWarnings("unchecked")
public class MyHashSet<E> implements Set<E> {

    // static, чтобы не было скрытого поля this$0 (тест такое не пропустит)
    private static class Node<E> {
        final E key; //нельзя изменить после создаания, иначе хеш станет недействительным
        final int hash;
        Node<E> next;      // односвязный список для коллизий

        Node(E key, int hash, Node<E> next) {
            this.key = key;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private int size = 0;

    private static int hash(Object o) {
        int h = (o == null) ? 0 : o.hashCode();
        return h ^ (h >>> 16);
    }

    private static boolean eq(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private static int indexFor(int hash, int length) {
        return hash & (length - 1);   // хеш в индекс ячейки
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
        for (Node<E> head : old) {
            Node<E> n = head;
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

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (find(e) != null) return false;
        if (size + 1 > table.length * 3 / 4) resize();
        int h = hash(e);
        int i = indexFor(h, table.length);
        table[i] = new Node<>(e, h, table[i]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int h = hash(o);
        int i = indexFor(h, table.length);
        Node<E> prev = null;
        for (Node<E> n = table[i]; n != null; prev = n, n = n.next) {
            if (n.hash == h && eq(o, n.key)) {
                if (prev == null) table[i] = n.next; else prev.next = n.next;
                size--;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return find(o) != null;
    }

    // Порядок элементов произвольный, но формат как у обычной коллекции
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> n = table[i]; n != null; n = n.next) {
                if (!first) sb.append(", ");
                sb.append(n.key);
                first = false;
            }
        }
        return sb.append("]").toString();
    }

    /////////////////////////////////////////////////////////////////////////
    //////             Остальные методы интерфейса Set                ///////
    /////////////////////////////////////////////////////////////////////////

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
        for (int i = 0; i < table.length; i++) {
            Node<E> prev = null;
            Node<E> n = table[i];
            while (n != null) {
                Node<E> next = n.next;
                if (c.contains(n.key) == removeIfContained) {
                    if (prev == null) table[i] = next; else prev.next = next;
                    size--;
                    changed = true;
                } else {
                    prev = n;
                }
                n = next;
            }
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int k = 0;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> n = table[i]; n != null; n = n.next) {
                result[k++] = n.key;
            }
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int k = 0;
        for (int i = 0; i < table.length; i++) {
            for (Node<E> n = table[i]; n != null; n = n.next) {
                a[k++] = (T) n.key;
            }
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucket = 0;
            private Node<E> next = null;

            {
                advance();
            }

            private void advance() {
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
                if (next == null) throw new RuntimeException("NoSuchElement");
                Node<E> n = next;
                next = n.next;
                advance();
                return n.key;
            }
        };
    }
}