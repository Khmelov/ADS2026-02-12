package by.it.group551002.zolotenkov.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private Node<E>[] elements;

    public MyHashSet(){
        elements = new Node[16];
    }

    private static class Node<E> {
        E item;
        Node<E> next;
        int key;

        Node(int key, E element, Node<E> next) {
            this.item = element;
            this.next = next;
            this.key = key;
        }
    }

    private int size = 0;

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < 16; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        int key = e.hashCode();
        int index = key & 15;

        for (Node<E> curr = elements[index]; curr != null; curr = curr.next)
            if (key == curr.key) if(e.equals(curr.item)) return false;

        elements[index] = new Node<>(key, e, elements[index]);

        size++;

        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) throw new NullPointerException();
        int key = o.hashCode();
        int index = key & 15;
        Node<E> prev = null;

        for (Node<E> curr = elements[index]; curr != null; curr = curr.next) {
            if (key == curr.key) {
                if (o.equals(curr.item)) {
                    if (prev == null) elements[index] = elements[index].next;
                    else prev.next = curr.next;
                    size--;
                    return true;
                }
            }
            prev = curr;
        }

        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) throw new NullPointerException();
        int key = o.hashCode();
        int index = key & 15;

        for (Node<E> curr = elements[index]; curr != null; curr = curr.next)
            if (key == curr.key) if(o.equals(curr.item)) return true;

        return false;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");

        for (int i = 0; i < 16; i++)
            for (Node<E> curr = elements[i]; curr != null; curr = curr.next) {
                if (result.toString().equals("[")) result.append(curr.item);
                else result.append(", ").append(curr.item);
            }

        result.append("]");

        return result.toString();
    }

    /// ///////////////////////////////////////////////////////////
    /// то что надо и не адо
    /// //////////////////////////////////////////////////////////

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
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }
}
