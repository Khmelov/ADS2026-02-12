package by.it.group551002.zolotenkov.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private Node<E>[] elements;

    private Node<E> head;
    private Node<E> tail;

    public MyLinkedHashSet(){
        elements = new Node[16];
    }

    private static class Node<E> {
        E item;
        Node<E> next;
        Node<E> before;
        Node<E> after;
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
        head = tail = null;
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

        Node<E> node = new Node<>(key, e, elements[index]);

        elements[index] = node;

        node.before = tail;
        if (tail != null) tail.after = node;
        else head = node;
        tail = node;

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

                    if (curr.before != null) curr.before.after = curr.after;
                    else head = curr.after;

                    if (curr.after != null)  curr.after.before = curr.before;
                    else tail = curr.before;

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
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.after) {
            sb.append(n.item);
            if (n.after != null) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for(Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        int flag = size;
        for(E e : c) add(e);
        return flag != size;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        int flag = size;
        for(Object o : c) remove(o);
        return flag != size;
    }

    @Override
    public boolean retainAll(Collection<?> c) {

        int flag = size;

        for (int i = 0; i < 16; i++){
            Node<E> curr = elements[i];
            Node<E> prev = null;
            while (curr != null) {
                if (!c.contains(curr.item)){
                    if (prev == null){
                        elements[i] = elements[i].next;
                    } else prev.next = curr.next;
                    if (curr.before != null) curr.before.after = curr.after;
                    else head = curr.after;
                    if (curr.after != null)  curr.after.before = curr.before;
                    else tail = curr.before;
                    size--;
                } else prev = curr;

                curr = curr.next;
            }
        }
        return flag != size;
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
}

