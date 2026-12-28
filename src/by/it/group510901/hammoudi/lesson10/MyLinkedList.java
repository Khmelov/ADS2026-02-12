package by.it.group510901.hammoudi.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

//Реализация двусторонней очереди (Deque) на основе двусвязного списка.
public class MyLinkedList<E> implements Deque<E> {

    // Внутренний класс для узла списка
    private class Node {
        E data;
        Node prev;
        Node next;

        Node(E data) {
            this.data = data;
            this.prev = null;
            this.next = null;
        }
    }

    // Указатель на первый элемент
    private Node head;
    // Указатель на последний элемент
    private Node tail;
    // Количество элементов
    private int size;

    public MyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    //Возвращает строковое представление списка.
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        Node current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) {
                sb.append(", ");
            }
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }

    //Возвращает количество элементов в списке.
    @Override
    public int size() {
        return size;
    }

    //Добавляет элемент в начало списка.
    @Override
    public void addFirst(E element) {
        Node newNode = new Node(element);
        if (size == 0) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    //Добавляет элемент в конец списка.
    @Override
    public void addLast(E element) {
        Node newNode = new Node(element);
        if (size == 0) {
            head = newNode;
            tail = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    //Добавляет элемент в конец списка
    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    //Возвращает первый элемент списка (не удаляя его).
    @Override
    public E getFirst() {
        if (size == 0) {
            throw new NoSuchElementException("List is empty");
        }
        return head.data;
    }

    //Возвращает последний элемент списка (не удаляя его).
    @Override
    public E getLast() {
        if (size == 0) {
            throw new NoSuchElementException("List is empty");
        }
        return tail.data;
    }

    //Возвращает первый элемент списка.
    @Override
    public E element() {
        return getFirst();
    }

    //Удаляет и возвращает первый элемент списка.
    @Override
    public E pollFirst() {
        if (size == 0) {
            return null;
        }
        E data = head.data;
        if (size == 1) {
            head = null;
            tail = null;
        } else {
            head = head.next;
            head.prev = null;
        }
        size--;
        return data;
    }

    //Удаляет и возвращает последний элемент списка.
    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }
        E data = tail.data;
        if (size == 1) {
            head = null;
            tail = null;
        } else {
            tail = tail.prev;
            tail.next = null;
        }
        size--;
        return data;
    }

    //Удаляет и возвращает первый элемент.
    @Override
    public E poll() {
        return pollFirst();
    }

    //Удаление по индексу
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        Node current;
        // идем с начала, если индекс в первой половине, иначе с конца
        if (index < size / 2) {
            current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
        } else {
            current = tail;
            for (int i = size - 1; i > index; i--) {
                current = current.prev;
            }
        }

        E data = current.data;
        unlink(current);
        return data;
    }

    //Удаление по значению
    @Override
    public boolean remove(Object o) {
        Node current = head;
        while (current != null) {
            if (Objects.equals(o, current.data)) {
                unlink(current);
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // Вспомогательный метод для удаления конкретного узла
    private void unlink(Node node) {
        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next; // Удаляем head
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev; // Удаляем tail
        }

        node.prev = null;
        node.next = null;
        size--;
    }

    @Override public boolean isEmpty() { return size == 0; }
    @Override public E removeFirst() { if (size == 0) throw new NoSuchElementException(); return pollFirst(); }
    @Override public E removeLast() { if (size == 0) throw new NoSuchElementException(); return pollLast(); }
    @Override public E remove() { return removeFirst(); }
    @Override public E peekFirst() { return size == 0 ? null : head.data; }
    @Override public E peekLast() { return size == 0 ? null : tail.data; }
    @Override public E peek() { return peekFirst(); }
    @Override public boolean offerFirst(E e) { addFirst(e); return true; }
    @Override public boolean offerLast(E e) { addLast(e); return true; }
    @Override public boolean offer(E e) { return add(e); }
    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { return removeFirst(); }

    @Override
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        Node current = head;
        while (current != null) {
            if (Objects.equals(o, current.data)) return true;
            current = current.next;
        }
        return false;
    }

    // Остальные методы оставляем как заглушки, чтобы класс компилировался
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { return remove(o); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}
