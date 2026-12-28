package by.it.group510901.hammoudi.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    // Внутренний класс узла
    private static class Node<E> {
        E data;
        int hash;
        Node<E> next;
        Node<E> before;
        Node<E> after;
        Node(E data, int hash) {
            this.data = data;
            this.hash = hash;
        }
    }

    private Node<E>[] table;
    private int size;

    // Указатели для глобального списка порядка добавления
    private Node<E> head;
    private Node<E> tail;

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        this.table = new Node[DEFAULT_CAPACITY];
        this.size = 0;
        this.head = null;
        this.tail = null;
    }

    private int getHash(Object o) {
        return (o == null) ? 0 : (o.hashCode() & 0x7fffffff);
    }

    private int getIndex(int hash, int capacity) {
        return hash % capacity;
    }

    //Увеличение емкости таблицы с перераспределением элементов.
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] oldTable = table;
        table = new Node[oldTable.length * 2];
        // Перебираем элементы в порядке их добавления
        Node<E> current = head;
        while (current != null) {
            int index = getIndex(current.hash, table.length);
            // Вставляем в новую корзину
            current.next = table[index];
            table[index] = current;

            current = current.after;
        }
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";

        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head; // Идем строго по порядку добавления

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
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean add(E element) {
        int hash = getHash(element);
        int index = getIndex(hash, table.length);
        //Проверяем, нет ли уже такого элемента (идем по цепочке коллизий)
        Node<E> current = table[index];
        while (current != null) {
            if (current.hash == hash && Objects.equals(current.data, element)) {
                return false; // Дубликат, ничего не добавляем
            }
            current = current.next;
        }
        //Если нужно, расширяем таблицу
        if (size >= table.length * LOAD_FACTOR) {
            resize();
            index = getIndex(hash, table.length); // Пересчитываем индекс после расширения
        }
        //Создаем новый узел и добавляем в корзину (в начало списка коллизий)
        Node<E> newNode = new Node<>(element, hash);
        newNode.next = table[index];
        table[index] = newNode;
        //Добавляем в глобальный список порядка (в конец)
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.after = newNode;
            newNode.before = tail;
            tail = newNode;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int hash = getHash(o);
        int index = getIndex(hash, table.length);

        Node<E> current = table[index];
        Node<E> prevBucket = null;

        // Ищем элемент в корзине
        while (current != null) {
            if (current.hash == hash && Objects.equals(current.data, o)) {
                //Удаляем из цепочки коллизий (корзины)
                if (prevBucket == null) {
                    table[index] = current.next;
                } else {
                    prevBucket.next = current.next;
                }
                // Удаляем из глобального списка порядка
                if (current.before == null) {
                    head = current.after; // Удаляем самый первый элемент
                } else {
                    current.before.after = current.after;
                }

                if (current.after == null) {
                    tail = current.before; // Удаляем самый последний элемент
                } else {
                    current.after.before = current.before;
                }

                size--;
                return true;
            }
            prevBucket = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int hash = getHash(o);
        int index = getIndex(hash, table.length);

        Node<E> current = table[index];
        while (current != null) {
            if (current.hash == hash && Objects.equals(current.data, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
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
            // Если удалили хотя бы один элемент, меняем флаг
            if (remove(e)) modified = true;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        // Идем по нашему списку порядка. Если элемента нет в c - удаляем.
        Node<E> current = head;
        while (current != null) {
            Node<E> nextNode = current.after; // Запоминаем следующий, так как текущий можем удалить
            if (!c.contains(current.data)) {
                remove(current.data);
                modified = true;
            }
            current = nextNode;
        }
        return modified;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
}
