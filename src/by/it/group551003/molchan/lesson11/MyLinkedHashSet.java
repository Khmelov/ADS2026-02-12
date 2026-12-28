package by.it.group551003.molchan.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    //Создайте class MyLinkedHashSet<E>, который реализует интерфейс Set<E>
    //и работает на основе массива с адресацией по хеш-коду
    //и односвязным списком для элементов с коллизиями
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private class Node {
        Object key;
        Node hashNext;
        Node orderPrev;
        Node orderNext;

        Node(Object key) {
            this.key = key;
        }
    }

    private Object[] buckets = new Object[16];
    private int size = 0;
    private Node head;
    private Node tail;

    private boolean equalsKey(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    private int indexFor(Object key) {
        if (key == null) {
            return 0;
        }
        int hash = key.hashCode();
        if (hash < 0) {
            hash = -hash;
        }
        return hash % buckets.length;
    }

    private void resize() {
        buckets = new Object[buckets.length * 2];
        Node node = head;
        while (node != null) {
            int idx = indexFor(node.key);
            node.hashNext = (Node) buckets[idx];
            buckets[idx] = node;
            node = node.orderNext;
        }
    }

    private Node findNode(Object key) {
        int idx = indexFor(key);
        Node node = (Node) buckets[idx];
        while (node != null) {
            if (equalsKey(node.key, key)) {
                return node;
            }
            node = node.hashNext;
        }
        return null;
    }

    @Override
    public String toString() {
        String result = "[";
        Node node = head;
        while (node != null) {
            result += node.key;
            if (node.orderNext != null) {
                result += ", ";
            }
            node = node.orderNext;
        }
        result += "]";
        return result;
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
        buckets = new Object[16];
        size = 0;
        head = null;
        tail = null;
    }

    @Override
    public boolean add(E e) {
        if (findNode(e) != null) {
            return false;
        }
        Node node = new Node(e);
        int idx = indexFor(e);
        node.hashNext = (Node) buckets[idx];
        buckets[idx] = node;
        if (tail == null) {
            head = node;
            tail = node;
        } else {
            tail.orderNext = node;
            node.orderPrev = tail;
            tail = node;
        }
        size = size + 1;
        if (size > buckets.length * 3 / 4) {
            resize();
        }
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = indexFor(o);
        Node node = (Node) buckets[idx];
        Node prevHash = null;
        while (node != null) {
            if (equalsKey(node.key, o)) {
                if (prevHash == null) {
                    buckets[idx] = node.hashNext;
                } else {
                    prevHash.hashNext = node.hashNext;
                }
                if (node.orderPrev != null) {
                    node.orderPrev.orderNext = node.orderNext;
                } else {
                    head = node.orderNext;
                }
                if (node.orderNext != null) {
                    node.orderNext.orderPrev = node.orderPrev;
                } else {
                    tail = node.orderPrev;
                }
                size = size - 1;
                return true;
            }
            prevHash = node;
            node = node.hashNext;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        return findNode(o) != null;
    }

    @Override
    public boolean containsAll(Collection c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection c) {
        boolean modified = false;
        for (Object o : c) {
            if (add((E) o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection c) {
        boolean modified = false;
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection c) {
        Object[] snapshot = new Object[size];
        int idx = 0;
        Node node = head;
        while (node != null) {
            snapshot[idx] = node.key;
            idx = idx + 1;
            node = node.orderNext;
        }
        boolean modified = false;
        for (int i = 0; i < snapshot.length; i++) {
            if (!c.contains(snapshot[i])) {
                remove(snapshot[i]);
                modified = true;
            }
        }
        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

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