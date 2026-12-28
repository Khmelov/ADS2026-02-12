package by.it.group510901.parkhomenko.lesson11;

import java.util.*;
//множество на хеш-таблице: массив «корзин», в каждой корзине - односвязный список (цепочка коллизий)


@SuppressWarnings("unchecked")


public class MyHashSet<E> implements Set<E> {


    // Узел цепочки: значение и ссылка на следующий узел в той же корзине.
    private static class Node<E> {
        E value;
        Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] table = (Node<E>[]) new Node[16];
    private int size = 0;


    // Номер корзины для o: хеш-код без знака по модулю длины массива (null всегда в корзину 0).
    private int index(Object o, int length) {
        return o == null ? 0 : (o.hashCode() & 0x7fffffff) % length;
    }

    // Если элементов больше 3/4 от числа корзин - переносим все узлы в массив вдвое больше.
    private void grow() {
        if (size * 4 <= table.length * 3) return;
        Node<E>[] bigger = (Node<E>[]) new Node[table.length * 2];
        for (Node<E> bucket : table) {
            Node<E> x = bucket;
            while (x != null) {
                Node<E> next = x.next;
                int i = index(x.value, bigger.length);
                x.next = bigger[i];
                bigger[i] = x;
                x = next;
            }
        }
        table = bigger;
    }

    // Превращает множество в текст вида "[3, 5, 7]" - порядок любой (тест сравнивает сумму символов).
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Node<E> bucket : table) {
            for (Node<E> x = bucket; x != null; x = x.next) {
                if (!first) sb.append(", ");
                sb.append(x.value);
                first = false;
            }
        }
        return sb.append(']').toString();
    }

    // Возвращает, сколько элементов сейчас в множестве.
    @Override
    public int size() {
        return size;
    }

    // Удаляет все элементы: просто обнуляем все корзины.
    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) table[i] = null;
        size = 0;
    }

    // Отвечает, пусто ли множество.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Добавляет e, если такого ещё нет: новый узел ставим в начало своей корзины.
    @Override
    public boolean add(E e) {
        if (contains(e)) return false;
        int i = index(e, table.length);
        table[i] = new Node<>(e, table[i]);
        size++;
        grow();
        return true;
    }

    // Удаляет o: ищем в его корзине и «перешагиваем» найденный узел. true, если удалил.
    @Override
    public boolean remove(Object o) {
        int i = index(o, table.length);
        Node<E> prev = null;
        for (Node<E> x = table[i]; x != null; prev = x, x = x.next) {
            if (Objects.equals(o, x.value)) {
                if (prev == null) table[i] = x.next; else prev.next = x.next;
                size--;
                return true;
            }
        }
        return false;
    }

    // Отвечает, есть ли o: смотрим только одну корзину, поэтому в среднем это очень быстро.
    @Override
    public boolean contains(Object o) {
        for (Node<E> x = table[index(o, table.length)]; x != null; x = x.next)
            if (Objects.equals(o, x.value)) return true;
        return false;
    }



    // есть ли в множестве все элементы из c
    @Override
    public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    // добавить все элементы из c
    @Override
    public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }

    // удалить все элементы, которые есть в c
    @Override
    public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    // оставить только элементы, которые есть в c
    @Override
    public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }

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
