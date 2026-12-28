package by.it.group510901.hammoudi.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

//Реализация множества (Set) на основе хэш-таблицы с разрешением коллизий методом цепочек (односвязный список)
public class MyHashSet<E> implements Set<E> {

    //Внутренний класс для узла односвязного списка
    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
            this.next = null;
        }
    }

    //Массив, где каждый элемент это корзина со списком
    private Node<E>[] table;
    private int size;

    //Начальная емкость и коэффициент загрузки для автоматического расширения
    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        this.table = new Node[DEFAULT_CAPACITY];
        this.size = 0;
    }

    //Вычисляет индекс в массиве для заданного объекта.
    private int getIndex(Object o, int capacity) {
        if (o == null) {
            return 0;
        }
        int hash = o.hashCode() & 0x7fffffff;
        return hash % capacity;
    }

    //Увеличивает емкость таблицы в 2 раза и перераспределяет элементы.
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = new Node[oldTable.length * 2];
        size = 0;
        //Перебираем все старые корзины и переносим элементы
        for (Node<E> head : oldTable) {
            Node<E> current = head;
            while (current != null) {
                add(current.data);
                current = current.next;
            }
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
        //Затираем массив, помогая сборщику мусора
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {
        //Проверяем, не нужно ли расширить таблицу перед добавлением
        if (size >= table.length * LOAD_FACTOR) {
            resize();
        }
        int index = getIndex(element, table.length);
        Node<E> current = table[index];
        //Ищем элемент в текущей цепочке (списке)
        while (current != null) {
            if (Objects.equals(current.data, element)) {
                return false;
            }
            current = current.next;
        }
        //Если не нашли, добавляем в начало списка
        Node<E> newNode = new Node<>(element);
        newNode.next = table[index];
        table[index] = newNode;
        size++;

        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o, table.length);
        Node<E> current = table[index];
        Node<E> prev = null;
        //Ищем элемент в списке
        while (current != null) {
            if (Objects.equals(current.data, o)) {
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

    @Override
    public boolean contains(Object o) {
        int index = getIndex(o, table.length);
        Node<E> current = table[index];
        //Ищем элемент в списке
        while (current != null) {
            if (Objects.equals(current.data, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        boolean isFirst = true;
        //Проходим по всем корзинам
        for (Node<E> head : table) {
            Node<E> current = head;
            //Проходим по списку внутри корзины
            while (current != null) {
                if (!isFirst) {
                    sb.append(", ");
                }
                sb.append(current.data);
                isFirst = false;
                current = current.next;
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) return false;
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
        for (Object e : c) {
            if (remove(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        MyHashSet<E> temp = new MyHashSet<>();
        for (Object e : c) {
            if (contains(e)) {
                @SuppressWarnings("unchecked")
                E casted = (E) e;
                temp.add(casted);
            }
        }
        if (temp.size() != this.size()) {
            modified = true;
            this.table = temp.table;
            this.size = temp.size;
        }
        return modified;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
}
