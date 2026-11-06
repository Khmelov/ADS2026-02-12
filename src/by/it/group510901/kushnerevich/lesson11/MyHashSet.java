package by.it.group510901.kushnerevich.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;   // степень двойки — удобно
    private static final double LOAD_FACTOR = 0.75;   // порог заполнения

    /** Узел односвязного списка (для цепочек коллизий). */
    private static class Node<E> {
        E value;
        int hash;              // кэшируем hashCode, чтобы не считать каждый раз
        Node<E> next;

        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] buckets;   // массив «голов» цепочек
    private int size;            // количество элементов

    @SuppressWarnings("unchecked")
    public MyHashSet() {
        buckets = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** Добавить элемент. true — если его раньше не было. */
    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException("null не разрешён");

        // при переполнении — расширяем
        if (size + 1 > buckets.length * LOAD_FACTOR) resize();

        return addToBucket(element, buckets);
    }

    /** Удалить элемент. true — если он был. */
    @Override
    public boolean remove(Object o) {
        if (o == null) return false;

        int hash = spread(o.hashCode());
        int index = indexFor(hash, buckets.length);

        Node<E> prev = null;
        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.hash == hash && Objects.equals(cur.value, o)) {
                // вырезаем узел из цепочки
                if (prev == null) buckets[index] = cur.next;
                else prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;

        int hash = spread(o.hashCode());
        int index = indexFor(hash, buckets.length);

        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.hash == hash && Objects.equals(cur.value, o)) return true;
            cur = cur.next;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> bucket : buckets) {
            Node<E> cur = bucket;
            while (cur != null) {
                if (!first) sb.append(", ");
                sb.append(cur.value);
                first = false;
                cur = cur.next;
            }
        }
        return sb.append("]").toString();
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                       ///////
    /////////////////////////////////////////////////////////////////////////


    private int spread(int h) {
        return h ^ (h >>> 16);
    }

    private int indexFor(int hash, int length) {
        return hash & (length - 1);
    }

    private boolean addToBucket(E element, Node<E>[] table) {
        int hash = spread(element.hashCode());
        int index = indexFor(hash, table.length);

        // проверяем, нет ли уже такого элемента в цепочке
        Node<E> cur = table[index];
        while (cur != null) {
            if (cur.hash == hash && Objects.equals(cur.value, element)) return false;
            cur = cur.next;
        }

        // вставляем в голову цепочки — O(1)
        table[index] = new Node<>(element, hash, table[index]);
        size++;
        return true;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];
        int oldSize = size;
        size = 0;

        for (Node<E> bucket : old) {
            Node<E> cur = bucket;
            while (cur != null) {
                addToBucket(cur.value, buckets);
                cur = cur.next;
            }
        }
        // size после addToBucket станет равным oldSize — на всякий случай
        // (если вдруг что-то потерялось, тут бы это заметили)
        if (size != oldSize) size = oldSize;
    }

    // остальные методы (для компиляции)

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) if (add(e)) changed = true;
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) if (remove(o)) changed = true;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (Node<E> bucket : buckets) {
            Node<E> prev = null;
            Node<E> cur = bucket;
            while (cur != null) {
                Node<E> next = cur.next;
                if (!c.contains(cur.value)) {
                    if (prev == null) buckets[indexFor(cur.hash, buckets.length)] = next;
                    else prev.next = next;
                    size--;
                    changed = true;
                } else {
                    prev = cur;
                }
                cur = next;
            }
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] r = new Object[size];
        int i = 0;
        for (Node<E> bucket : buckets) {
            Node<E> cur = bucket;
            while (cur != null) { r[i++] = cur.value; cur = cur.next; }
        }
        return r;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size) {
            arr = (T[]) java.lang.reflect.Array.newInstance(
                    arr.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Node<E> bucket : buckets) {
            Node<E> cur = bucket;
            while (cur != null) { arr[i++] = (T) cur.value; cur = cur.next; }
        }
        if (arr.length > size) arr[size] = null;
        return arr;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int bucketIndex = 0;
            Node<E> cur = null;
            Node<E> next = advance();

            private Node<E> advance() {
                while (bucketIndex < buckets.length) {
                    if (cur != null && cur.next != null) return cur.next;
                    cur = buckets[bucketIndex++];
                    if (cur != null) return cur;
                }
                return null;
            }

            @Override public boolean hasNext() { return next != null; }
            @Override public E next() {
                if (next == null) throw new NoSuchElementException();
                E val = next.value;
                cur = next;
                next = advance();
                return val;
            }
        };
    }
}