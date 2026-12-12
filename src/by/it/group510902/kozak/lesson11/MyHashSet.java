package by.it.group510902.kozak.lesson11;



import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private Node<E>[] table;
    private int size;

    // Узел односвязного списка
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
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    // Вычисление индекса массива
    private int hash(Object value) {
        if (value == null) {
            return 0;
        }

        int hashCode = value.hashCode();
        return (hashCode & 0x7fffffff) % table.length;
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
        int index = hash(value);
        Node<E> current = table[index];

        while (current != null) {
            if (value == null) {
                if (current.value == null) {
                    return true;
                }
            } else if (value.equals(current.value)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    @Override
    public boolean add(E value) {
        int index = hash(value);
        Node<E> current = table[index];

        // Проверяем, нет ли такого элемента
        while (current != null) {
            if (value == null) {
                if (current.value == null) {
                    return false;
                }
            } else if (value.equals(current.value)) {
                return false;
            }

            current = current.next;
        }

        // Добавляем новый узел в начало цепочки
        table[index] = new Node<>(value, table[index]);
        size++;

        return true;
    }

    @Override
    public boolean remove(Object value) {
        int index = hash(value);

        Node<E> current = table[index];
        Node<E> previous = null;

        while (current != null) {
            boolean matches;

            if (value == null) {
                matches = current.value == null;
            } else {
                matches = value.equals(current.value);
            }

            if (matches) {
                if (previous == null) {
                    // Удаляем первый узел цепочки
                    table[index] = current.next;
                } else {
                    // Удаляем узел из середины или конца
                    previous.next = current.next;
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
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        boolean first = true;

        for (int i = 0; i < table.length; i++) {
            Node<E> current = table[i];

            while (current != null) {
                if (!first) {
                    result.append(", ");
                }

                result.append(current.value);
                first = false;

                current = current.next;
            }
        }

        result.append("]");
        return result.toString();
    }

    @Override
    public java.util.Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean containsAll(java.util.Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(java.util.Collection<? extends E> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(java.util.Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(java.util.Collection<?> c) {
        throw new UnsupportedOperationException();
    }
}
