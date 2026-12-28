
package by.it.group510902.kozak.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Node<E>[] table;
    private int size;

    // Начало и конец списка в порядке добавления
    private Node<E> first;
    private Node<E> last;

    private static class Node<E> {
        E value;

        // Связь для хеш-таблицы
        Node<E> bucketNext;

        // Связи для порядка добавления
        Node<E> orderNext;
        Node<E> orderPrev;

        Node(E value) {
            this.value = value;
        }
    }

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
        first = null;
        last = null;
    }

    // Вычисление индекса массива
    private int hash(Object value) {
        if (value == null) {
            return 0;
        }

        return (value.hashCode() & 0x7fffffff) % table.length;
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

            current = current.bucketNext;
        }

        return false;
    }

    @Override
    public boolean add(E value) {
        int index = hash(value);
        Node<E> current = table[index];

        // Не допускаем дубликаты
        while (current != null) {
            if (value == null) {
                if (current.value == null) {
                    return false;
                }
            } else if (value.equals(current.value)) {
                return false;
            }

            current = current.bucketNext;
        }


        Node<E> node = new Node<>(value);


        node.bucketNext = table[index];
        table[index] = node;


        if (first == null) {
            first = node;
            last = node;
        } else {
            last.orderNext = node;
            node.orderPrev = last;
            last = node;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object value) {
        int index = hash(value);

        Node<E> current = table[index];
        Node<E> previous = null;

        // Ищем элемент в цепочке хеш-таблицы
        while (current != null) {
            boolean matches;

            if (value == null) {
                matches = current.value == null;
            } else {
                matches = value.equals(current.value);
            }

            if (matches) {

                if (previous == null) {
                    table[index] = current.bucketNext;
                } else {
                    previous.bucketNext = current.bucketNext;
                }


                if (current.orderPrev == null) {
                    first = current.orderNext;
                } else {
                    current.orderPrev.orderNext = current.orderNext;
                }

                if (current.orderNext == null) {
                    last = current.orderPrev;
                } else {
                    current.orderNext.orderPrev = current.orderPrev;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.bucketNext;
        }

        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }

        first = null;
        last = null;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        Node<E> current = first;

        while (current != null) {
            result.append(current.value);

            current = current.orderNext;

            if (current != null) {
                result.append(", ");
            }
        }

        result.append("]");
        return result.toString();
    }

    // Проверяет, содержатся ли все элементы коллекции
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object value : c) {
            if (!contains(value)) {
                return false;
            }
        }

        return true;
    }

    // Добавляет все элементы коллекции
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;

        for (E value : c) {
            if (add(value)) {
                changed = true;
            }
        }

        return changed;
    }

    // Удаляет все элементы, присутствующие в коллекции
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;

        for (Object value : c) {
            if (remove(value)) {
                changed = true;
            }
        }

        return changed;
    }

    // Оставляет только элементы, присутствующие в коллекции
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> current = first;

        while (current != null) {
            Node<E> next = current.orderNext;

            if (!c.contains(current.value)) {
                remove(current.value);
                changed = true;
            }

            current = next;
        }

        return changed;
    }

    // Итератор проходит элементы в порядке добавления
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> current = first;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (current == null) {
                    throw new java.util.NoSuchElementException();
                }

                E value = current.value;
                current = current.orderNext;
                return value;
            }
        };
    }

    // Заглушки методов интерфейса Set,
    // не входящих в обязательный список задания

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
