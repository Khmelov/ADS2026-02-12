package by.it.group510901.parkhomenko.lesson11;

import java.util.*;
//множество на отсортированном массиве: элементы всегда лежат по возрастанию,
//поэтому искать можно двоичным поиском, а печатать - просто подряд


@SuppressWarnings("unchecked")


public class MyTreeSet<E> implements Set<E> {

    //создание объекта
    private E[] data = (E[]) new Object[10];
    private int size = 0;


    // Если массив заполнен - переносим элементы в массив вдвое больше.
    private void grow() {
        if (size == data.length) {
            E[] bigger = (E[]) new Object[size * 2];
            for (int i = 0; i < size; i++) bigger[i] = data[i];
            data = bigger;
        }
    }

    // Сравнивает два элемента: меньше нуля - a меньше b.
    private int compare(Object a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    // Двоичный поиск o: если нашли - его номер; если нет - (-(место, куда его вставить) - 1).
    private int indexOf(Object o) {
        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = compare(o, data[mid]);
            if (cmp == 0) return mid;
            if (cmp > 0) lo = mid + 1; else hi = mid - 1;
        }
        return -(lo + 1);
    }

    // Убирает элементы, у которых «есть в c» совпадает с inC, сдвигая оставшихся влево (порядок не ломается).
    private boolean removeIf(Collection<?> c, boolean inC) {
        int w = 0;
        for (int i = 0; i < size; i++)
            if (c.contains(data[i]) != inC) data[w++] = data[i];
        if (w == size) return false;
        for (int i = w; i < size; i++) data[i] = null;
        size = w;
        return true;
    }

    // Превращает множество в текст вида "[3, 5, 7]" - по возрастанию, как у TreeSet.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(data[i]);
        }
        return sb.append(']').toString();
    }

    // Возвращает, сколько элементов сейчас в множестве.
    @Override
    public int size() {
        return size;
    }

    // Удаляет все элементы.
    @Override
    public void clear() {
        for (int i = 0; i < size; i++) data[i] = null;
        size = 0;
    }

    // Отвечает, пусто ли множество.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Добавляет e на его место по возрастанию: всё, что правее, сдвигаем на одну ячейку вправо.
    @Override
    public boolean add(E e) {
        int i = indexOf(e);
        if (i >= 0) return false;
        i = -i - 1;
        grow();
        for (int j = size; j > i; j--) data[j] = data[j - 1];
        data[i] = e;
        size++;
        return true;
    }

    // Удаляет o: находим двоичным поиском и сдвигаем всё, что правее, на одну ячейку влево.
    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i < 0) return false;
        for (int j = i; j < size - 1; j++) data[j] = data[j + 1];
        data[--size] = null;
        return true;
    }

    // Отвечает, есть ли o (двоичный поиск).
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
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
