package by.it.group551001.gaiduk.lesson11;

import java.util.Set;
import java.util.Iterator;
import java.util.Collection;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    // Внутренний класс для узла хеш-таблицы (односвязный список для коллизий)
    private static class Node<E> {
        E element;
        Node<E> next;       // следующий элемент в цепочке коллизий
        Node<E> orderNext;  // следующий элемент в порядке добавления
        Node<E> orderPrev;  // предыдущий элемент в порядке добавления

        Node(E element) {
            this.element = element;
            this.next = null;
            this.orderNext = null;
            this.orderPrev = null;
        }
    }

    private Node<E>[] table;
    private int size;
    private Node<E> orderHead;  // первый добавленный элемент
    private Node<E> orderTail;  // последний добавленный элемент

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = new Node[DEFAULT_CAPACITY];
        size = 0;
        orderHead = null;
        orderTail = null;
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
        size = 0;
        orderHead = null;
        orderTail = null;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException("Null elements are not supported");
        }

        // Проверяем необходимость увеличения размера таблицы
        if (size >= table.length * LOAD_FACTOR) {
            resize();
        }

        int index = getIndex(element);
        Node<E> current = table[index];

        // Проверяем, есть ли уже такой элемент
        while (current != null) {
            if (current.element.equals(element)) {
                return false; // Элемент уже существует
            }
            current = current.next;
        }

        // Создаем новый узел
        Node<E> newNode = new Node<>(element);

        // Добавляем в хеш-таблицу (в начало цепочки коллизий)
        newNode.next = table[index];
        table[index] = newNode;

        // Добавляем в конец списка порядка добавления
        if (orderTail == null) {
            orderHead = newNode;
            orderTail = newNode;
        } else {
            orderTail.orderNext = newNode;
            newNode.orderPrev = orderTail;
            orderTail = newNode;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        if (element == null) {
            return false;
        }

        int index = getIndex(element);
        Node<E> current = table[index];
        Node<E> previous = null;

        while (current != null) {
            if (current.element.equals(element)) {
                // Удаляем из цепочки коллизий
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }

                // Удаляем из списка порядка добавления
                if (current.orderPrev == null) {
                    orderHead = current.orderNext;
                } else {
                    current.orderPrev.orderNext = current.orderNext;
                }

                if (current.orderNext == null) {
                    orderTail = current.orderPrev;
                } else {
                    current.orderNext.orderPrev = current.orderPrev;
                }

                size--;
                return true;
            }
            previous = current;
            current = current.next;
        }

        return false;
    }

    @Override
    public boolean contains(Object element) {
        if (element == null) {
            return false;
        }

        int index = getIndex(element);
        Node<E> current = table[index];

        while (current != null) {
            if (current.element.equals(element)) {
                return true;
            }
            current = current.next;
        }

        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E element : c) {
            if (add(element)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object element : c) {
            if (remove(element)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = orderHead;

        while (current != null) {
            Node<E> next = current.orderNext; // сохраняем ссылку до удаления
            if (!c.contains(current.element)) {
                remove(current.element);
                modified = true;
            }
            current = next;
        }

        return modified;
    }

    private int getIndex(Object element) {
        int hashCode = element.hashCode();
        return Math.abs(hashCode) % table.length;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = new Node[oldTable.length * 2];

        // Перераспределяем только хеш-таблицу, порядок добавления сохраняется
        for (Node<E> head : oldTable) {
            Node<E> current = head;
            while (current != null) {
                Node<E> next = current.next;
                int newIndex = getIndex(current.element);
                current.next = table[newIndex];
                table[newIndex] = current;
                current = next;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");

        Node<E> current = orderHead;
        boolean first = true;
        while (current != null) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(current.element);
            first = false;
            current = current.orderNext;
        }

        sb.append("]");
        return sb.toString();
    }

    // Остальные методы интерфейса Set - заглушки
    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException("Not implemented");
    }
}