package by.it.group510901.krot.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    // Начальный размер массива
    private static final int DEFAULT_CAPACITY = 16;

    // Массив для хранения элементов (односвязных списков)
    private Node<E>[] table;

    // Текущее количество элементов в множестве
    private int size;

    // Внутренний класс для узла односвязного списка
    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        // Создаем массив узлов
        table = new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    // Вспомогательный метод для вычисления индекса в массиве по хеш-коду
    private int hash(Object key) {
        if (key == null) {
            return 0;
        }
        // Берем модуль для предотвращения отрицательных индексов
        return Math.abs(key.hashCode()) % table.length;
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
        // Просто пересоздаем пустой массив, сборщик мусора очистит старые данные
        @SuppressWarnings("unchecked")
        Node<E>[] newTable = new Node[DEFAULT_CAPACITY];
        table = newTable;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        int index = hash(o);
        Node<E> current = table[index];

        // Проходим по односвязному списку в поисках элемента
        while (current != null) {
            if (o == null ? current.value == null : o.equals(current.value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        int index = hash(e);
        Node<E> current = table[index];

        // Проверяем, есть ли уже такой элемент, чтобы не добавлять дубликаты
        while (current != null) {
            if (e == null ? current.value == null : e.equals(current.value)) {
                return false; // Элемент уже существует
            }
            current = current.next;
        }

        // Добавляем новый элемент в НАЧАЛО списка (так быстрее)
        table[index] = new Node<>(e, table[index]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = hash(o);
        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (o == null ? current.value == null : o.equals(current.value)) {
                // Если элемент найден, удаляем его из связного списка
                if (prev == null) {
                    table[index] = current.next; // Удаление из головы
                } else {
                    prev.next = current.next;    // Удаление из середины/конца
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;

        // Проходим по всем корзинам (ячейкам массива)
        for (Node<E> node : table) {
            Node<E> current = node;
            // Проходим по связному списку внутри каждой корзины
            while (current != null) {
                if (!first) {
                    sb.append(", ");
                }
                sb.append(current.value == this ? "(this Collection)" : current.value);
                first = false;
                current = current.next;
            }
        }

        sb.append("]");
        return sb.toString();
    }

    // Методы интерфейса Set, не требуемые в задании. Оставлены как "заглушки"

    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException("Метод не реализован"); }

    @Override
    public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException("Метод не реализован"); }
}
