package by.it.group551004.kondratova.lesson11;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;

public class MyTreeSet<E extends Comparable<E>> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private E[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        elements = (E[]) new Comparable[DEFAULT_CAPACITY];
        size = 0;
    }

    // ==================== Вспомогательные ====================

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            E[] newElements = (E[]) new Comparable[elements.length * 2];
            for (int i = 0; i < size; i++) newElements[i] = elements[i];
            elements = newElements;
        }
    }

    // Бинарный поиск: возвращает индекс элемента или -(точка вставки) - 1
    private int binarySearch(Object element) {
        int left = 0;
        int right = size - 1;

        while (left <= right) {
            int mid = (left + right) / 2;
            @SuppressWarnings("unchecked")
            int cmp = ((Comparable<E>) element).compareTo(elements[mid]);

            if (cmp == 0) return mid;
            if (cmp < 0) right = mid - 1;
            else left = mid + 1;
        }
        return -(left + 1);
    }

    // ==================== size / clear / isEmpty ====================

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
        for (int i = 0; i < size; i++) elements[i] = null;
        size = 0;
    }

    // ==================== add ====================

    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException();

        int pos = binarySearch(element);
        if (pos >= 0) return false;    // уже есть

        int insertIndex = -(pos + 1);

        ensureCapacity();

        // Сдвигаем элементы вправо, освобождая место
        for (int i = size; i > insertIndex; i--) {
            elements[i] = elements[i - 1];
        }
        elements[insertIndex] = element;
        size++;
        return true;
    }

    // ==================== remove ====================

    @Override
    public boolean remove(Object element) {
        if (element == null) return false;

        int pos = binarySearch(element);
        if (pos < 0) return false;   // не найден

        // Сдвигаем элементы влево, закрывая дырку
        for (int i = pos; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
        elements[size - 1] = null;
        size--;
        return true;
    }

    // ==================== contains ====================

    @Override
    public boolean contains(Object element) {
        if (element == null) return false;
        return binarySearch(element) >= 0;
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    // ==================== Массовые операции ====================

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            if (add(e)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) {
            if (remove(o)) changed = true;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        for (int i = 0; i < size; ) {
            if (!c.contains(elements[i])) {
                // Удаляем elements[i] — сдвигаем влево
                for (int j = i; j < size - 1; j++) {
                    elements[j] = elements[j + 1];
                }
                elements[size - 1] = null;
                size--;
                changed = true;
                // i НЕ увеличиваем — на этом месте теперь новый элемент
            } else {
                i++;
            }
        }
        return changed;
    }

    // ==================== Заглушки ====================

    @Override
    public Iterator<E> iterator() { return null; }

    @Override
    public Object[] toArray() { return new Object[0]; }

    @Override
    public <T> T[] toArray(T[] a) { return a; }
}