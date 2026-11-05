package by.it.group510901.parkhomenko.lesson11;

import java.util.*;
//множество на хеш-таблице, которое помнит порядок добавления:
//узлы лежат в корзинах (для быстрого поиска) и одновременно в двусвязной «очереди» (для порядка)


@SuppressWarnings("unchecked")


public class MyLinkedHashSet<E> implements Set<E> {


    // Узел: значение, следующий в корзине (next) и соседи по порядку добавления (before/after).
    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private Node<E> head;
    private Node<E> tail;
    private int size = 0;


    // Номер корзины для o: хеш-код без знака по модулю длины массива (null всегда в корзину 0).
    private int index(Object o, int length) {
        return o == null ? 0 : (o.hashCode() & 0x7fffffff) % length;
    }

    // Если элементов больше 3/4 от числа корзин - раскладываем узлы по массиву вдвое больше.
    // Порядок добавления (before/after) при этом не меняется.
    private void grow() {
        if (size * 4 <= table.length * 3) return;
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        for (Node<E> x = head; x != null; x = x.after) {
            int i = index(x.value, bigger.length);
            x.next = bigger[i];
            bigger[i] = x;
        }
        table = bigger;
    }

    // Выкидывает узел из цепочки порядка: соседи начинают ссылаться друг на друга.
    private void unlinkOrder(Node<E> x) {
        if (x.before == null) head = x.after; else x.before.after = x.after;
        if (x.after == null) tail = x.before; else x.after.before = x.before;
    }

    // Удаляет все элементы, у которых «есть в c» совпадает с inC. true, если что-то удалили.
    private boolean removeIf(Collection<?> c, boolean inC) {
        boolean changed = false;
        for (Node<E> x = head; x != null; ) {
            Node<E> after = x.after;
            if (c.contains(x.value) == inC) {
                remove(x.value);
                changed = true;
            }
            x = after;
        }
        return changed;
    }

    // Превращает множество в текст вида "[5, 7, 3]" - в порядке добавления, как у LinkedHashSet.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> x = head; x != null; x = x.after) {
            if (x != head) sb.append(", ");
            sb.append(x.value);
        }
        return sb.append(']').toString();
    }

    // Возвращает, сколько элементов сейчас в множестве.
    @Override
    public int size() {
        return size;
    }

    // Удаляет все элементы: обнуляем корзины и цепочку порядка.
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        head = tail = null;
        size = 0;
    }

    // Отвечает, пусто ли множество.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Добавляет e, если такого ещё нет: в начало корзины и в конец цепочки порядка.
    @Override
    public boolean add(E e) {
        if (contains(e)) return false;
        int i = index(e, table.length);
        Node<E> x = new Node<>(e, table[i]);
        table[i] = x;
        x.before = tail;
        if (tail == null) head = x; else tail.after = x;
        tail = x;
        size++;
        grow();
        return true;
    }

    // Удаляет o: убираем узел и из корзины, и из цепочки порядка. true, если удалил.
    @Override
    public boolean remove(Object o) {
        int i = index(o, table.length);
        Node<E> prev = null;
        for (Node<E> x = table[i]; x != null; prev = x, x = x.next) {
            if (Objects.equals(o, x.value)) {
                if (prev == null) table[i] = x.next; else prev.next = x.next;
                unlinkOrder(x);
                size--;
                return true;
            }
        }
        return false;
    }

    // Отвечает, есть ли o: смотрим только одну корзину.
    @Override
    public boolean contains(Object o) {
        for (Node<E> x = table[index(o, table.length)]; x != null; x = x.next)
            if (Objects.equals(o, x.value)) return true;
        return false;
    }

    // Есть ли в множестве все элементы из c.
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c)
            if (!contains(o)) return false;
        return true;
    }

    // Добавляет по одному все элементы из c. true, если хоть один был новым.
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c)
            if (add(e)) changed = true;
        return changed;
    }

    // Удаляет все элементы, которые есть в c.
    @Override
    public boolean removeAll(Collection<?> c) {
        return removeIf(c, true);
    }

    // Оставляет только элементы, которые есть в c.
    @Override
    public boolean retainAll(Collection<?> c) {
        return removeIf(c, false);
    }



    // скопировать элементы в массив Object
    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    // скопировать элементы в массив типа T
    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }

    // «указка» для перебора элементов по одному (нужна для цикла for-each)
    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

}
