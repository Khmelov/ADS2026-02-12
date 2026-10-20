package by.it.group551003.molchan.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    //Создайте class MyHashSet<E>, который реализует интерфейс Set<E>
    //и работает на основе массива с адресацией по хеш-коду
    //и односвязным списком для элементов с коллизиями
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private class Node {
        Object key;
        Node next;

        Node(Object key, Node next) {
            this.key = key;
            this.next = next;
        }
    }

    private Object[] buckets = new Object[16];
    private int size = 0;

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
        Object[] oldBuckets = buckets;
        buckets = new Object[oldBuckets.length * 2];
        for (int i = 0; i < oldBuckets.length; i++) {
            Node node = (Node) oldBuckets[i];
            while (node != null) {
                Node nextNode = node.next;
                int idx = indexFor(node.key);
                node.next = (Node) buckets[idx];
                buckets[idx] = node;
                node = nextNode;
            }
        }
    }

    @Override
    public String toString() {
        String result = "[";
        boolean first = true;
        for (int i = 0; i < buckets.length; i++) {
            Node node = (Node) buckets[i];
            while (node != null) {
                if (!first) {
                    result += ", ";
                }
                result += node.key;
                first = false;
                node = node.next;
            }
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
    }

    @Override
    public boolean add(E e) {
        int idx = indexFor(e);
        Node node = (Node) buckets[idx];
        while (node != null) {
            if (equalsKey(node.key, e)) {
                return false;
            }
            node = node.next;
        }
        buckets[idx] = new Node(e, (Node) buckets[idx]);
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
        Node prev = null;
        while (node != null) {
            if (equalsKey(node.key, o)) {
                if (prev == null) {
                    buckets[idx] = node.next;
                } else {
                    prev.next = node.next;
                }
                size = size - 1;
                return true;
            }
            prev = node;
            node = node.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        int idx = indexFor(o);
        Node node = (Node) buckets[idx];
        while (node != null) {
            if (equalsKey(node.key, o)) {
                return true;
            }
            node = node.next;
        }
        return false;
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

    @Override
    public boolean containsAll(Collection c) {
        return false;
    }

    @Override
    public boolean addAll(Collection c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection c) {
        return false;
    }

}