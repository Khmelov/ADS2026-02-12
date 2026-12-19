package by.it.group510901.pshanichny.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    // Внутренний узел односвязного списка
    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data, Node<E> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int count;

    public MyHashSet() {
        // Создаем массив с обходом стирания типов
        this.table = (Node<E>[]) new Node[16];
        this.count = 0;
    }

    // Вычисление индекса бакета с битовой маской
    private int getIndex(Object element) {
        if (element == null) {
            return 0;
        }
        return (element.hashCode() & 0x7fffffff) % table.length;
    }

    // Добавление элемента
    @Override
    public boolean add(E element) {
        int index = getIndex(element);

        // 1. Проверяем цепочку на дубликаты
        Node<E> current = table[index];
        while (current != null) {
            if (element == null) {
                if (current.data == null) {
                    return false; // Элемент уже есть
                }
            } else if (element.equals(current.data)) {
                return false; // Элемент уже есть
            }
            current = current.next;
        }

        // 2. Вставляем в начало цепочки (O(1))
        table[index] = new Node<>(element, table[index]);
        count++;
        return true;
    }

    // Базовые методы состояния
    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    // Метод нахождения элемента
    @Override
    public boolean contains(Object o) {
        int index = getIndex(o);
        Node<E> current = table[index];

        while (current != null) {
            if (o == null ? current.data == null : o.equals(current.data)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Метод удаления элемента
    @Override
    public boolean remove(Object o) {
        int index = getIndex(o);
        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            // Проверяем совпадение
            if (o == null ? current.data == null : o.equals(current.data)) {
                if (prev == null) {
                    // Удаляем самый первый элемент бакета
                    table[index] = current.next;
                } else {
                    // Вырезаем узел из середины или конца
                    prev.next = current.next;
                }
                count--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false; // Элемент не найден
    }

    // Метод очистки списка
    @Override
    public void clear() {
        this.table = (Node<E>[]) new Node[table.length];
        this.count = 0;
    }

    // Метод для вывода списка элементов
    @Override
    public String toString() {
        if (count == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;

        for (int i = 0; i < table.length; i++) {
            Node<E> current = table[i];
            while (current != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(current.data);
                first = false;
                current = current.next;
            }
        }

        sb.append("]");
        return sb.toString();
    }

    // Заглушки

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
}
