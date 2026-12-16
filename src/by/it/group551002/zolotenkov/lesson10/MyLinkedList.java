package by.it.group551002.zolotenkov.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        Node<E> prev;

        Node(Node<E> prev, E element, Node<E> next) {
            this.item = element;
            this.next = next;
            this.prev = prev;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;

    public MyLinkedList() {
        head = null;
        tail = null;
        size = 0;
    }

    // =========================================================
    // ОБЯЗАТЕЛЬНЫЕ МЕТОДЫ ПО ТЗ
    // =========================================================

    @Override
    public String toString() {
        String result = "[]";

        if (size != 0) {
            result = "[";
            Node<E> counter = head;
            while (counter.next != null) {
                result += counter.item + ", ";
                counter = counter.next;
            }
            result += counter.item + "]";
        }

        return result;
    }

    @Override
    public boolean add(E e) {
        Node<E> second = tail;
        Node<E> newNode = new Node<>(second,e,null);

        if (size == 0) { head = tail = newNode; newNode.prev = null; }
        else { tail = newNode; second.next = newNode; newNode.prev = second;  }

        size++;
        return true;
    }


    public E remove(int index) {
        Node<E> TempNode = head;

        if (index < 0 || index >= size) { return null; }
        if (size/2 > index) {
            for (int i = 0; i < index; i++) { TempNode = TempNode.next; }
        }
        else {
            TempNode = tail;
            for (int i = size - 1; i > index; i--) { TempNode = TempNode.prev; }
        }

        E result;
        result = TempNode.item;

        Node<E> PrevNode = TempNode.prev;
        Node<E> NextNode = TempNode.next;

        if (PrevNode != null ) {PrevNode.next = NextNode;}
        if (NextNode != null ) {NextNode.prev = PrevNode;}
        if (index == 0) {head = NextNode;}
        if (index == size - 1) {tail = PrevNode;}

        TempNode.next = null;
        TempNode.prev = null;
        TempNode.item = null;

        size--;

        if (size == 0) {head = null; tail = null;}

        return result;
    }

    @Override
    public boolean remove(Object o) {
        int i = 0;
        boolean flag = true;
        Node<E> TempNode = head;

        while (i < size && flag) {
            flag = !(TempNode.item.equals(o));
            TempNode = TempNode.next;
            ++i;
        }

        if (!flag) {remove(i-1);}

        return !flag;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void addFirst(E e) {
        Node<E> second = head;
        Node<E> newNode = new Node<>(null,e,second);

        if (size == 0) { head = tail = newNode; newNode.next = null; }
        else { head = newNode; second.prev = newNode; newNode.next = second;  }

        size++;
    }

    @Override
    public void addLast(E e) {
        Node<E> second = tail;
        Node<E> newNode = new Node<>(second,e,null);

        if (size == 0) { head = tail = newNode; newNode.prev = null; }
        else { tail = newNode; second.next = newNode; newNode.prev = second;  }
        size++;
    }

    @Override
    public E element() {
        if (size == 0) {throw new NoSuchElementException();}
        return head.item;
    }

    @Override
    public E getFirst() {
        if (size == 0) {throw new NoSuchElementException();}
        return head.item;
    }

    @Override
    public E getLast() {
        if (size == 0) {throw new NoSuchElementException();}
        return tail.item;
    }

    @Override
    public E poll() {
        return remove(0);
    }

    @Override
    public E pollFirst() {
        return remove(0);
    }

    @Override
    public E pollLast() {
        return remove(size - 1);
    }

    // =========================================================
    // ОСТАЛЬНЫЕ МЕТОДЫ Deque — ЗАГЛУШКИ
    // =========================================================

    @Override
    public boolean offerFirst(E e) {
        return false;
    }

    @Override
    public boolean offerLast(E e) {
        return false;
    }

    @Override
    public E removeFirst() {
        return null;
    }

    @Override
    public E removeLast() {
        return null;
    }

    @Override
    public E peekFirst() {
        return null;
    }

    @Override
    public E peekLast() {
        return null;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        return false;
    }

    @Override
    public boolean offer(E e) {
        return false;
    }

    @Override
    public E remove() {
        return null;
    }

    @Override
    public E peek() {
        return null;
    }

    @Override
    public void push(E e) {

    }

    @Override
    public E pop() {
        return null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public void clear() {

    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return false;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Iterator<E> descendingIterator() {
        return null;
    }
}