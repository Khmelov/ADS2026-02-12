package by.it.group510901.kushnerevich.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private E[] elements;    // всегда отсортирован по возрастанию
    private int size;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    /** Элементы в порядке возрастания: [1, 2, 3]. */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Добавить элемент.
     * true — если раньше такого не было; false — если уже есть.
     */
    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException("null не разрешён");

        int pos = binarySearch(element);
        if (pos >= 0) return false; // уже есть — позиция найдена

        int insertAt = -(pos + 1);   // см. контракт binarySearch
        ensureCapacity();

        // сдвигаем всё справа от insertAt на одну позицию
        System.arraycopy(elements, insertAt, elements, insertAt + 1, size - insertAt);
        elements[insertAt] = element;
        size++;
        return true;
    }

    /** Удалить элемент. true — если он был. */
    @Override
    @SuppressWarnings("unchecked")
    public boolean remove(Object o) {
        if (o == null) return false;

        int pos;
        try {
            pos = binarySearch((E) o);
        } catch (ClassCastException ex) {
            return false; // несравнимый тип
        }
        if (pos < 0) return false;

        // сдвигаем всё справа на одну позицию влево
        System.arraycopy(elements, pos + 1, elements, pos, size - pos - 1);
        elements[size - 1] = null;
        size--;
        return true;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        try {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return binarySearch(e) >= 0;
        } catch (ClassCastException ex) {
            return false;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Методы из Collection                          ///////
    /////////////////////////////////////////////////////////////////////////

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

    /**
     * Оставить только элементы, входящие в c.
     * Идём с конца, чтобы после удаления не сбиться с индексов.
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = size - 1; i >= 0; i--) {
            if (!c.contains(elements[i])) {
                // сдвигаем всё справа влево
                System.arraycopy(elements, i + 1, elements, i, size - i - 1);
                elements[size - 1] = null;
                size--;
                changed = true;
            }
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Вспомогательные методы                       ///////
    /////////////////////////////////////////////////////////////////////////

    /**
     * Бинарный поиск в отсортированном массиве.
     * Контракт (как у Arrays.binarySearch):
     *   >= 0 — индекс найденного элемента;
     *   < 0  — позиция вставки = -(результат) - 1.
     */
    @SuppressWarnings("unchecked")
    private int binarySearch(E key) {
        int lo = 0, hi = size - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int c = ((Comparable<? super E>) key).compareTo(elements[mid]);
            if (c < 0) hi = mid - 1;
            else if (c > 0) lo = mid + 1;
            else return mid;
        }
        return -(lo + 1);
    }

    /** Расширяет массив вдвое, когда он заполнен. */
    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size < elements.length) return;
        E[] bigger = (E[]) new Object[elements.length * 2];
        System.arraycopy(elements, 0, bigger, 0, size);
        elements = bigger;
    }

    /////////////////////////////////////////////////////////////////////////
    //////     Остальные методы Set — короткие (для компиляции)       ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Object[] toArray() {
        Object[] r = new Object[size];
        System.arraycopy(elements, 0, r, 0, size);
        return r;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] arr) {
        if (arr.length < size) {
            arr = (T[]) java.lang.reflect.Array.newInstance(
                    arr.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) arr[i] = (T) elements[i];
        if (arr.length > size) arr[size] = null;
        return arr;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            int i = 0;
            @Override public boolean hasNext() { return i < size; }
            @Override public E next() {
                if (i >= size) throw new NoSuchElementException();
                return elements[i++];
            }
        };
    }
}