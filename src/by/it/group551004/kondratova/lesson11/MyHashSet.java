package by.it.group551004.kondratova.lesson11;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    // Узел односвязного списка для коллизий
    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    // ==================== Вспомогательные ====================

    // Хэш-функция: приводим hashCode к индексу бакета
    private int hash(Object o) {
        if (o == null) return 0;
        return (o.hashCode() & 0x7FFFFFFF) % table.length;
    }

    // Проверка равенства с учётом null
    private boolean equals(Object a, Object b) {
        if (a == null) return b == null;
        return a.equals(b);
    }

    // Расширение таблицы, когда достигнут load factor
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = (Node<E>[]) new Node[oldTable.length * 2];

        for (int i = 0; i < oldTable.length; i++) {
            Node<E> current = oldTable[i];
            while (current != null) {
                Node<E> next = current.next;
                int newIndex = hash(current.value);
                current.next = table[newIndex];
                table[newIndex] = current;
                current = next;
            }
        }
    }

    // ==================== size / clear / isEmpty ====================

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

    // ==================== add ====================

    @Override
    public boolean add(E element) {
        int index = hash(element);

        // Ищем элемент в цепочке бакета
        Node<E> current = table[index];
        while (current != null) {
            if (equals(current.value, element)) {
                return false;   // уже есть — не добавляем
            }
            current = current.next;
        }

        // Добавляем в начало цепочки
        table[index] = new Node<>(element, table[index]);
        size++;

        // Проверяем load factor
        if (size > table.length * LOAD_FACTOR) {
            resize();
        }

        return true;
    }

    // ==================== remove ====================

    @Override
    public boolean remove(Object element) {
        int index = hash(element);

        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (equals(current.value, element)) {
                // Удаляем узел
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    // ==================== contains ====================

    @Override
    public boolean contains(Object element) {
        int index = hash(element);

        Node<E> current = table[index];
        while (current != null) {
            if (equals(current.value, element)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (int i = 0; i < table.length; i++) {
            Node<E> current = table[i];
            while (current != null) {
                if (!first) sb.append(", ");
                sb.append(current.value);
                first = false;
                current = current.next;
            }
        }

        sb.append("]");
        return sb.toString();
    }

    // ==================== Заглушки для Set ====================

    @Override
    public Iterator<E> iterator() { return null; }

    @Override
    public Object[] toArray() { return new Object[0]; }

    @Override
    public <T> T[] toArray(T[] a) { return a; }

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
    public boolean retainAll(Collection<?> c) { return false; }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) changed = true;
        }
        return changed;
    }
}