package by.it.group510901.pshanichny.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    // Внутренний узел односвязного списка
    private static class Node<E> {
        E data;
        Node<E> next;          // цепочка коллизий внутри списка
        Node<E> before, after; // глобальная цепочка порядка вставки

        Node(E data, Node<E> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<E>[] table;
    private int count;

    // Указатели на начало и конец порядка вставки
    private Node<E> head;
    private Node<E> tail;

    public MyLinkedHashSet() {
        // Создаем массив с обходом стирания типов
        this.table = (Node<E>[]) new Node[16];
        this.count = 0;
        this.head = null;
        this.tail = null;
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

        // Проверяем дубликаты в цепочке коллизий
        Node<E> current = table[index];
        while (current != null) {
            if (element == null ? current.data == null : element.equals(current.data)) {
                return false;
            }
            current = current.next;
        }

        // Создаем узел и вставляем в голову
        Node<E> newNode = new Node<>(element, table[index]);
        table[index] = newNode;

        // Добавляем в конец списка порядка обхода
        linkLast(newNode);

        count++;
        return true;
    }

    // Добавление узла в конец двусвязного списка порядка
    private void linkLast(Node<E> newNode) {
        if (tail == null) {
            // список был пуст
            head = newNode;
            tail = newNode;
        } else {
            // в списке уже есть элементы
            tail.after = newNode;  // старый хвост указывает вперед на новый узел
            newNode.before = tail; // новый узел указывает назад на старый хвост
            tail = newNode;        // хвостом становится новый узел
        }
    }

    // Вырезание узла из двусвязного списка порядка
    private void unlink(Node<E> node) {
        if (node.before != null) {
            node.before.after = node.after;
        } else {
            head = node.after;
        }

        if (node.after != null) {
            node.after.before = node.before;
        } else {
            tail = node.before;
        }

        node.before = null;
        node.after = null;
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
            if (o == null ? current.data == null : o.equals(current.data)) {
                // Удаляем из цепочки коллизий
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }

                // Удаляем из списка порядка обхода
                unlink(current);

                count--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    // Метод очистки списка
    @Override
    public void clear() {
        this.table = (Node<E>[]) new Node[16];
        this.head = null;
        this.tail = null;
        this.count = 0;
    }

    // Метод для вывода списка элементов
    @Override
    public String toString() {
        if (count == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;

        while (current != null) {
            sb.append(current.data);
            if (current.after != null) {
                sb.append(", ");
            }
            current = current.after;
        }

        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E item : c) {
            if (add(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object item : c) {
            if (remove(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = head;

        while (current != null) {
            Node<E> next = current.after;
            if (!c.contains(current.data)) {
                remove(current.data);
                modified = true;
            }
            current = next;
        }
        return modified;
    }

    // Заглушки
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
