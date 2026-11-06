package by.it.group510901.kushnerevich.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    /** Узел участвует одновременно в бакете (next) и в списке порядка (before/after). */
    private static class Node<E> {
        E value;
        int hash;
        Node<E> next;            // коллизии в бакете
        Node<E> before, after;   // порядок добавления

        Node(E value, int hash, Node<E> next) {
            this.value = value;
            this.hash = hash;
            this.next = next;
        }
    }

    private Node<E>[] buckets;   // массив голов цепочек
    private Node<E> head;        // первый добавленный
    private Node<E> tail;        // последний добавленный
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        buckets = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        head = tail = null;
        size = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        while (cur != null) {
            sb.append(cur.value);
            if (cur.after != null) sb.append(", ");
            cur = cur.after;
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < buckets.length; i++) buckets[i] = null;
        head = tail = null;
        size = 0;
    }


    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException("null не разрешён");

        if (size + 1 > buckets.length * LOAD_FACTOR) resize();

        int hash = spread(element.hashCode());
        int index = indexFor(hash, buckets.length);

        // проверяем, нет ли уже такого в бакете
        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.hash == hash && Objects.equals(cur.value, element)) return false;
            cur = cur.next;
        }

        // создаём узел и вставляем в голову бакета
        Node<E> node = new Node<>(element, hash, buckets[index]);
        buckets[index] = node;

        // добавляем в конец списка порядка
        if (tail == null) {
            head = tail = node;
        } else {
            tail.after = node;
            node.before = tail;
            tail = node;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;

        int hash = spread(o.hashCode());
        int index = indexFor(hash, buckets.length);

        Node<E> prev = null;
        Node<E> cur = buckets[index];
        while (cur != null) {
            if (cur.hash == hash && Objects.equals(cur.value, o)) {
                // 1) вырезаем из цепочки бакета
                if (prev == null) buckets[index] = cur.next;
                else prev.next = cur.next;

                // 2) вырезаем из списка порядка
                if (cur.before == null) head = cur.after;
                else cur.before.after = cur.after;

                if (cur.after == null) tail = cur.before;
                else cur.after.before = cur.before;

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

    // методы Collection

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
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.after;   // запоминаем заранее — remove() поменяет ссылки
            if (!c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                       ///////
    /////////////////////////////////////////////////////////////////////////

    private int spread(int h) { return h ^ (h >>> 16); }

    private int indexFor(int hash, int length) { return hash & (length - 1); }

    /** Расширяет таблицу вдвое и перекладывает элементы (порядок сохраняется, т.к. список не трогаем). */
    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] old = buckets;
        buckets = (Node<E>[]) new Node[old.length * 2];

        // Обходим СТАРЫЕ бакеты и перевешиваем каждый узел в новый массив.
        // Ссылки before/after НЕ трогаем — они формируют порядок добавления,
        // который от размеров таблицы не зависит.
        for (Node<E> bucket : old) {
            Node<E> cur = bucket;
            while (cur != null) {
                Node<E> nextInOldBucket = cur.next;   // запомнили, т.к. cur.next перезапишется

                int newIndex = indexFor(cur.hash, buckets.length);
                cur.next = buckets[newIndex];
                buckets[newIndex] = cur;

                cur = nextInOldBucket;
            }
        }
        // size не меняется
    }

    /////////////////////////////////////////////////////////////////////////
    //////     Остальные методы Set — короткие (для компиляции)       ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Object[] toArray() {
        Object[] r = new Object[size];
        Node<E> cur = head;
        int i = 0;
        while (cur != null) { r[i++] = cur.value; cur = cur.after; }
        return r;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size) {
            arr = (T[]) java.lang.reflect.Array.newInstance(
                    arr.getClass().getComponentType(), size);
        }
        Node<E> cur = head;
        int i = 0;
        while (cur != null) { arr[i++] = (T) cur.value; cur = cur.after; }
        if (arr.length > size) arr[size] = null;
        return arr;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            Node<E> cur = head;
            @Override public boolean hasNext() { return cur != null; }
            @Override public E next() {
                if (cur == null) throw new NoSuchElementException();
                E val = cur.value;
                cur = cur.after;
                return val;
            }
        };
    }
}