
package by.it.group510902.kozak.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;

    public MyTreeSet() {
        elements = new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    // Сравнение двух элементов
    @SuppressWarnings("unchecked")
    private int compare(E first, E second) {
        return ((Comparable<? super E>) first).compareTo(second);
    }

    // Поиск индекса элемента бинарным поиском
    @SuppressWarnings("unchecked")
    private int binarySearch(Object value) {
        int left = 0;
        int right = size - 1;

        while (left <= right) {
            int middle = left + (right - left) / 2;
            E current = (E) elements[middle];

            int result = compare(current, (E) value);

            if (result == 0) {
                return middle;
            } else if (result < 0) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }

        // Если элемент не найден, возвращаем позицию вставки
        return -(left + 1);
    }

    // Увеличение массива при необходимости
    private void grow() {
        Object[] newElements = new Object[elements.length * 2];

        for (int i = 0; i < size; i++) {
            newElements[i] = elements[i];
        }

        elements = newElements;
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
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }

        size = 0;
    }

    @Override
    public boolean contains(Object value) {
        if (value == null || size == 0) {
            return false;
        }

        return binarySearch(value) >= 0;
    }

    @Override
    public boolean add(E value) {
        if (value == null) {
            return false;
        }

        if (!(value instanceof Comparable<?>)) {
            throw new IllegalArgumentException(
                    "Elements must implement Comparable"
            );
        }

        int index = binarySearch(value);

        // Такой элемент уже существует
        if (index >= 0) {
            return false;
        }

        // Восстанавливаем индекс вставки
        index = -(index + 1);

        if (size == elements.length) {
            grow();
        }

        // Сдвигаем элементы вправо
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }

        elements[index] = value;
        size++;

        return true;
    }

    @Override
    public boolean remove(Object value) {
        if (value == null || size == 0) {
            return false;
        }

        int index = binarySearch(value);

        if (index < 0) {
            return false;
        }

        // Сдвигаем элементы влево
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }

        elements[size - 1] = null;
        size--;

        return true;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object value : c) {
            if (!contains(value)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;

        for (E value : c) {
            if (add(value)) {
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;

        // Удаляем с конца, чтобы индексы оставшихся
        // элементов перед текущим не менялись
        for (int i = size - 1; i >= 0; i--) {
            if (c.contains(elements[i])) {
                for (int j = i; j < size - 1; j++) {
                    elements[j] = elements[j + 1];
                }

                elements[size - 1] = null;
                size--;
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int i = 0;

        while (i < size) {
            if (!c.contains(elements[i])) {
                for (int j = i; j < size - 1; j++) {
                    elements[j] = elements[j + 1];
                }

                elements[size - 1] = null;
                size--;
                changed = true;
            } else {
                i++;
            }
        }

        return changed;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");

        for (int i = 0; i < size; i++) {
            if (i > 0) {
                result.append(", ");
            }

            result.append(elements[i]);
        }

        result.append("]");
        return result.toString();
    }

    // Заглушки остальных обязательных методов Set

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}

