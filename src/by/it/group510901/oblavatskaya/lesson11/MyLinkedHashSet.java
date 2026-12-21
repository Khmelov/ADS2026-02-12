package by.it.group510901.oblavatskaya.lesson11;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;

public class MyLinkedHashSet<E> implements Set<E> {

    // Узел: хранит значение и ссылки для порядка добавления и коллизий
    private static class Node<E> {
        E value;
        Node<E> next;     // (при коллизии)
        Node<E> before;   // (порядок добавления)
        Node<E> after;    // (порядок добавления)

        Node(E value) { this.value = value; }
    }

    private Node<E>[] table;
    private Node<E> head;     // Первый добавленный
    private Node<E> tail;     // Последний добавленный
    private int size;

    private static final int CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[CAPACITY];
    }


    private int getIndex(Object o) {
        if (o == null) return 0;
        int h = o.hashCode();
        h ^= (h >>> 16);             // перемешиваем биты
        return (h & 0x7fffffff) % CAPACITY; // убираем минус и берем остаток
    }

    // Сравнение с учетом null
    private boolean eq(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        table = (Node<E>[]) new Node[CAPACITY]; // просто пересоздаем массив
        head = tail = null;                     // обнуляем порядок
        size = 0;
    }

    @Override
    public boolean add(E e) {
        int idx = getIndex(e);
        Node<E> cur = table[idx];

        // Проверяем, нет ли уже такого элемента в корзине
        while (cur != null) {
            if (eq(cur.value, e)) return false;
            cur = cur.next;
        }
        Node<E> node = new Node<>(e);       // Новый узел
        node.next = table[idx];             // Вставка в корзину
        table[idx] = node;                  // Новая голова
        node.before = tail;                 // Вставка в конец списка порядка
        if (tail == null) head = node;      // Если пусто - голова
        else tail.after = node;             // Иначе хвост ссылается
        tail = node;                        // Новый хвост

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int idx = getIndex(o);
        Node<E> cur = table[idx];           // Голова
        Node<E> prev = null;                // Предыдущий

        while (cur != null) {               // Ищем
            if (eq(cur.value, o)) {         // Нашли
                // Удаляем из корзины
                if (prev == null) table[idx] = cur.next;
                else prev.next = cur.next;

                // Удаляем из списка порядка
                if (cur.before != null) cur.before.after = cur.after;
                else head = cur.after;

                if (cur.after != null) cur.after.before = cur.before;
                else tail = cur.before;

                size--;
                return true;
            }
            prev = cur;                     // Сдвиг
            cur = cur.next;                 // Дальше
        }
        return false;
    }

    // Поиск элемента
    @Override
    public boolean contains(Object o) {
        int idx = getIndex(o);
        Node<E> cur = table[idx];
        while (cur != null) {
            if (eq(cur.value, o)) return true;
            cur = cur.next;
        }
        return false;
    }

    // Вывод в порядке добавления
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        boolean first = true;
        while (cur != null) {
            if (!first) sb.append(", ");
            sb.append(cur.value);
            first = false;
            cur = cur.after;
        }
        return sb.append("]").toString();
    }

    // Итератор (в порядке добавления)
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {          // Анонимный
            private Node<E> cur = head;     // Текущий
            @Override public boolean hasNext() { return cur != null; } // Есть ли следующий
            @Override public E next() {     // Получить
                E v = cur.value;            // Значение
                cur = cur.after;            // Дальше
                return v;
            }
        };
    }

    // Превращение в массив
    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size];
        int i = 0;
        for (E e : this) arr[i++] = e;
        return arr;
    }

    // Типизированный массив
    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (E e : this) a[i++] = (T) e;
        if (a.length > size) a[size] = null;
        return a;
    }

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
            Node<E> nxt = cur.after; // Запоминаем следующий до удаления
            if (!c.contains(cur.value)) {
                remove(cur.value);
                changed = true;
            }
            cur = nxt;
        }
        return changed;
    }
}