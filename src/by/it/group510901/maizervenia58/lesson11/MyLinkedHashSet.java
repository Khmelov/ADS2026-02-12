package by.it.group510901.maizervenia58.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;


public class MyLinkedHashSet<E> implements Set<E> {

    private class Node {
        E value;
        Node next;      // следующий в той же корзине (коллизии)
        Node before;    // добавленный перед этим
        Node after;     // добавленный после этого

        Node(E value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node[] table = (Node[]) new MyLinkedHashSet.Node[16];
    private int size = 0;
    private Node first; // самый первый добавленный
    private Node last;  // самый последний добавленный

    private int index(Object o, int length) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7fffffff) % length;
    }

    private boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    // увеличиваем массив: идём по порядку добавления и раскладываем узлы по новым корзинам
    private void resize() {
        Node[] newTable = (Node[]) new MyLinkedHashSet.Node[table.length * 2];
        Node cur = first;
        while (cur != null) {
            int j = index(cur.value, newTable.length);
            cur.next = newTable[j];
            newTable[j] = cur;
            cur = cur.after;
        }
        table = newTable;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node cur = first;
        while (cur != null) {
            sb.append(cur.value);
            if (cur.after != null) sb.append(", ");
            cur = cur.after;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        table = (Node[]) new MyLinkedHashSet.Node[16];
        size = 0;
        first = null;
        last = null;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) return false;
        if (size >= table.length * 3 / 4) resize();

        int i = index(element, table.length);
        Node node = new Node(element, table[i]);
        table[i] = node;                  // в корзину

        if (last == null) {               // в конец цепочки порядка
            first = node;
        } else {
            last.after = node;
            node.before = last;
        }
        last = node;

        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int i = index(element, table.length);
        Node cur = table[i];
        Node prev = null;
        while (cur != null) {
            if (same(cur.value, element)) {
                // 1) убираем из корзины
                if (prev == null) table[i] = cur.next;
                else prev.next = cur.next;

                // 2) убираем из цепочки порядка добавления
                if (cur.before == null) first = cur.after;
                else cur.before.after = cur.after;
                if (cur.after == null) last = cur.before;
                else cur.after.before = cur.before;

                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object element) {
        Node cur = table[index(element, table.length)];
        while (cur != null) {
            if (same(cur.value, element)) return true;
            cur = cur.next;
        }
        return false;
    }

    // все элементы c есть у нас?
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    // добавить все элементы c
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    // удалить у себя всё, что есть в c
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node cur = first;
        while (cur != null) {
            Node nextNode = cur.after;    // запоминаем заранее, cur может удалиться
            if (c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = nextNode;
        }
        return changed;
    }

    // оставить у себя только то, что есть в c
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node cur = first;
        while (cur != null) {
            Node nextNode = cur.after;
            if (!c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = nextNode;
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
}