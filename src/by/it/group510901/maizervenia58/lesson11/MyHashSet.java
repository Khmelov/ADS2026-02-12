package by.it.group510901.maizervenia58.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;


public class MyHashSet<E> implements Set<E> {

    // Узел односвязного списка
    private class Node {
        E value;
        Node next;

        Node(E value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node[] table = (Node[]) new MyHashSet.Node[16];
    private int size = 0;

    // номер корзины для элемента
    private int index(Object o, int length) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7fffffff) % length;   // & 0x7fffffff убирает минус
    }

    // сравнение с учётом null
    private boolean same(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    // когда элементов много - увеличиваем массив в 2 раза и раскладываем заново
    private void resize() {
        Node[] newTable = (Node[]) new MyHashSet.Node[table.length * 2];
        for (int i = 0; i < table.length; i++) {
            Node cur = table[i];
            while (cur != null) {
                int j = index(cur.value, newTable.length);
                newTable[j] = new Node(cur.value, newTable[j]);
                cur = cur.next;
            }
        }
        table = newTable;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < table.length; i++) {
            Node cur = table[i];
            while (cur != null) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
                cur = cur.next;
            }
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
        table = (Node[]) new MyHashSet.Node[16];
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) return false;          // уже есть - не добавляем
        if (size >= table.length * 3 / 4) resize();
        int i = index(element, table.length);
        table[i] = new Node(element, table[i]);       // вставляем в начало списка корзины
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
                if (prev == null) table[i] = cur.next; // удаляем первый узел корзины
                else prev.next = cur.next;            // удаляем из середины/конца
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

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса (не нужны, заглушки)      ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
    @Override public boolean containsAll(Collection<?> c) { return false; }
    @Override public boolean addAll(Collection<? extends E> c) { return false; }
    @Override public boolean retainAll(Collection<?> c) { return false; }
    @Override public boolean removeAll(Collection<?> c) { return false; }
}