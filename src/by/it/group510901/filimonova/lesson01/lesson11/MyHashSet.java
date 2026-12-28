package by.it.group510901.filimonova.lesson01.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> { //в произвольном порядке
    // В каждой ячейке массива хранится начало списка элементов с одинаковым индексом.
    private static class Node<E> {
        E value;
        Node<E> next; //ссылка на след узел корзины

        Node(E value, Node<E> next) { //заполняет поля
            this.value = value; //сохраняет значение элемента в поле  текущего узла.
            this.next = next; //на след узел
        }
    }

    @SuppressWarnings("unchecked")
    private Node<E>[] table = (Node<E>[]) new Node<?>[16];
    private int size;

    private int index(Object value) {
        int result = value == null ? 0 : value.hashCode() % table.length;
        if (result < 0) {
            result += table.length;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        Node<E>[] oldTable = table;
        table = (Node<E>[]) new Node<?>[oldTable.length * 2];
        for (Node<E> node : oldTable) {
            while (node != null) { //заново распределяет узлы по корзинам
                Node<E> next = node.next;
                int index = index(node.value);
                node.next = table[index];
                table[index] = node;
                node = next;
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
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean contains(Object value) {
        Node<E> node = table[index(value)];
        while (node != null) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                return true;
            }
            node = node.next;
        }
        return false;
    }

    @Override
    public boolean add(E value) {
        if (contains(value)) {
            return false;
        }
        if (size == table.length) {
            grow();
        }
        int index = index(value);
        table[index] = new Node<>(value, table[index]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object value) {
        int index = index(value);
        Node<E> node = table[index];
        Node<E> previous = null;
        while (node != null) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                if (previous == null) {
                    table[index] = node.next;
                } else {
                    previous.next = node.next;
                }
                size--;
                return true;
            }
            previous = node;
            node = node.next;
        }
        return false;
    }

    @Override
    public String toString() {
        String result = "[";
        boolean first = true;
        for (Node<E> node : table) {
            while (node != null) {
                if (!first) {
                    result += ", ";
                }
                result += node.value;
                first = false;
                node = node.next;
            }
        }
        return result + "]";
    }

    // Эти методы нужны для интерфейса Set, но не входят в задание уровня A.
    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        throw new UnsupportedOperationException();
    }
}
