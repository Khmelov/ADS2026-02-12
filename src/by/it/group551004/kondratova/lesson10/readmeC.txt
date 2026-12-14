import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E data;
        Node<E> prev;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node<E> head;   // первый узел
    private Node<E> tail;   // последний узел
    private int size;       // количество элементов

    // ==================== toString / size ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) sb.append(", ");
            current = current.next;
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

    // ==================== Добавление ====================

    @Override
    public void add(E element) {
        addLast(element);
    }

    @Override
    public void addFirst(E element) {
        Node<E> newNode = new Node<>(element);
        if (head == null) {
            head = tail = newNode;
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    @Override
    public void addLast(E element) {
        Node<E> newNode = new Node<>(element);
        if (tail == null) {
            head = tail = newNode;
        } else {
            newNode.prev = tail;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    @Override
    public boolean offer(E e) { addLast(e); return true; }

    @Override
    public boolean offerFirst(E e) { addFirst(e); return true; }

    @Override
    public boolean offerLast(E e) { addLast(e); return true; }

    // ==================== Просмотр ====================

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (head == null) throw new NoSuchElementException("List is empty");
        return head.data;
    }

    @Override
    public E getLast() {
        if (tail == null) throw new NoSuchElementException("List is empty");
        return tail.data;
    }

    @Override
    public E peek() { return peekFirst(); }

    @Override
    public E peekFirst() { return head == null ? null : head.data; }

    @Override
    public E peekLast() { return tail == null ? null : tail.data; }

    // ==================== Удаление ====================

    @Override
    public E poll() { return pollFirst(); }

    @Override
    public E pollFirst() {
        if (head == null) return null;
        E data = head.data;
        head = head.next;
        if (head != null) head.prev = null;
        else tail = null;
        size--;
        return data;
    }

    @Override
    public E pollLast() {
        if (tail == null) return null;
        E data = tail.data;
        tail = tail.prev;
        if (tail != null) tail.next = null;
        else head = null;
        size--;
        return data;
    }

    @Override
    public E remove() { return removeFirst(); }

    @Override
    public E removeFirst() {
        if (head == null) throw new NoSuchElementException("List is empty");
        return pollFirst();
    }

    @Override
    public E removeLast() {
        if (tail == null) throw new NoSuchElementException("List is empty");
        return pollLast();
    }

    // Удаление по индексу
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index);
        }
        if (index == 0) return pollFirst();
        if (index == size - 1) return pollLast();

        Node<E> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        E data = current.data;
        current.prev.next = current.next;
        current.next.prev = current.prev;
        size--;
        return data;
    }

    // Удаление по значению
    public boolean remove(E element) {
        Node<E> current = head;
        while (current != null) {
            if ((element == null && current.data == null) ||
                (element != null && element.equals(current.data))) {

                if (current.prev != null) current.prev.next = current.next;
                else head = current.next;

                if (current.next != null) current.next.prev = current.prev;
                else tail = current.prev;

                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    // ==================== Остальные методы Deque ====================

    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { return removeFirst(); }
    @Override public void clear() { head = tail = null; size = 0; }
    @Override public boolean contains(Object o) { return false; }
    @Override public Iterator<E> iterator() { return null; }
    @Override public Iterator<E> descendingIterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return a; }
    @Override public boolean remove(Object o) { return false; }
    @Override public boolean containsAll(java.util.Collection<?> c) { return false; }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { return false; }
    @Override public boolean removeAll(java.util.Collection<?> c) { return false; }
    @Override public boolean retainAll(java.util.Collection<?> c) { return false; }
    @Override public boolean removeFirstOccurrence(Object o) { return false; }
    @Override public boolean removeLastOccurrence(Object o) { return false; }
}