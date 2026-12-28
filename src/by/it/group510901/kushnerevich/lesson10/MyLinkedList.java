package by.it.group510901.kushnerevich.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> implements Deque<E> {

    // узел списка
    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;

        Node(E item) { this.item = item; }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        while (cur != null) {
            sb.append(cur.item);
            if (cur.next != null) sb.append(", ");
            cur = cur.next;
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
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
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (head == null) throw new NoSuchElementException("Список пуст");
        return head.item;
    }

    @Override
    public E getLast() {
        if (tail == null) throw new NoSuchElementException("Список пуст");
        return tail.item;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (head == null) return null;
        E item = head.item;
        head = head.next;
        if (head == null) tail = null;
        else head.prev = null;
        size--;
        return item;
    }

    @Override
    public E pollLast() {
        if (tail == null) return null;
        E item = tail.item;
        tail = tail.prev;
        if (tail == null) head = null;
        else tail.next = null;
        size--;
        return item;
    }

    @Override
    public int size() {
        return size;
    }

    public E remove(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("Индекс: " + index);

        // решаем, с какого конца идти — так быстрее
        Node<E> cur;
        if (index < size / 2) {
            cur = head;
            for (int i = 0; i < index; i++) cur = cur.next;
        } else {
            cur = tail;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
        }

        return unlink(cur);
    }

    public boolean remove(Object o) {
        Node<E> cur = head;
        while (cur != null) {
            if (Objects.equals(cur.item, o)) {
                unlink(cur);
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    /** Вырезает узел из списка и возвращает его значение. */
    private E unlink(Node<E> node) {
        E item = node.item;
        Node<E> p = node.prev;
        Node<E> nx = node.next;

        if (p == null) head = nx;
        else { p.next = nx; node.prev = null; }

        if (nx == null) tail = p;
        else { nx.prev = p; node.next = null; }

        node.item = null;
        size--;
        return item;
    }

    // остальные методы (для компиляции)

    @Override public boolean isEmpty()                        { return size == 0; }
    @Override public boolean offer(E e)                       { return offerLast(e); }
    @Override public boolean offerFirst(E e)                  { addFirst(e); return true; }
    @Override public boolean offerLast(E e)                   { addLast(e);  return true; }

    @Override public E remove()                               { return removeFirst(); }
    @Override public E removeFirst()                          { E e = pollFirst(); if (e == null) throw new NoSuchElementException(); return e; }
    @Override public E removeLast()                           { E e = pollLast();  if (e == null) throw new NoSuchElementException(); return e; }

    @Override public E peek()                                 { return peekFirst(); }
    @Override public E peekFirst()                            { return head == null ? null : head.item; }
    @Override public E peekLast()                             { return tail == null ? null : tail.item; }

    @Override public void push(E e)                           { addFirst(e); }
    @Override public E pop()                                  { return removeFirst(); }

    @Override public void clear() {
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.next;
            cur.item = null; cur.prev = null; cur.next = null;
            cur = next;
        }
        head = tail = null;
        size = 0;
    }

    @Override public boolean contains(Object o)               { return indexOf(o) >= 0; }
    @Override public boolean removeFirstOccurrence(Object o)  { return remove(o); }
    @Override public boolean removeLastOccurrence(Object o)   { return false; }

    private int indexOf(Object o) {
        Node<E> cur = head;
        int i = 0;
        while (cur != null) {
            if (Objects.equals(cur.item, o)) return i;
            cur = cur.next; i++;
        }
        return -1;
    }

    @Override public boolean containsAll(Collection<?> c)     { for (Object x : c) if (!contains(x)) return false; return true; }
    @Override public boolean addAll(Collection<? extends E> c) { for (E x : c) add(x); return !c.isEmpty(); }
    @Override public boolean removeAll(Collection<?> c)       { boolean ch = false; for (Object x : c) while (remove(x)) ch = true; return ch; }
    @Override public boolean retainAll(Collection<?> c)       { boolean ch = false; Node<E> cur = head; while (cur != null) { Node<E> nxt = cur.next; if (!c.contains(cur.item)) { unlink(cur); ch = true; } cur = nxt; } return ch; }

    @Override public Object[] toArray() {
        Object[] r = new Object[size];
        Node<E> cur = head;
        for (int i = 0; i < size; i++) { r[i] = cur.item; cur = cur.next; }
        return r;
    }

    @Override @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size)
            arr = (T[]) java.lang.reflect.Array.newInstance(arr.getClass().getComponentType(), size);
        Node<E> cur = head;
        for (int i = 0; i < size; i++) { arr[i] = (T) cur.item; cur = cur.next; }
        if (arr.length > size) arr[size] = null;
        return arr;
    }

    @Override public Iterator<E> iterator() {
        return new Iterator<E>() {
            Node<E> cur = head;
            public boolean hasNext() { return cur != null; }
            public E next() {
                if (cur == null) throw new NoSuchElementException();
                E item = cur.item;
                cur = cur.next;
                return item;
            }
        };
    }

    @Override public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            Node<E> cur = tail;
            public boolean hasNext() { return cur != null; }
            public E next() {
                if (cur == null) throw new NoSuchElementException();
                E item = cur.item;
                cur = cur.prev;
                return item;
            }
        };
    }
}