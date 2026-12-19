package by.it.group551002.mazin.lesson11;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;
    private final Comparator<? super E> comparator;

    public MyTreeSet() {
        this(null);
    }

    public MyTreeSet(Comparator<? super E> comparator) {
        this.elements = new Object[DEFAULT_CAPACITY];
        this.size = 0;
        this.comparator = comparator;
    }

    // Универсальное сравнение двух элементов (через Comparator или Comparable)
    @SuppressWarnings("unchecked")
    private int compare(Object k1, Object k2) {
        if (comparator != null) {
            return comparator.compare((E) k1, (E) k2);
        }
        return ((Comparable<? super E>) k1).compareTo((E) k2);
    }

    // Бинарный поиск: возвращает индекс элемента, если он найден,
    // или (-(точка_вставки) - 1), если элемента нет в массиве
    private int binarySearch(Object key) {
        if (key == null && comparator == null) {
            throw new NullPointerException("Null elements are not allowed without a Comparator");
        }

        int low = 0;
        int high = size - 1;

        while (low <= high) {
            int mid = (low + high) >>> 1;
            int cmp = compare(elements[mid], key);

            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                high = mid - 1;
            } else {
                return mid; // Элемент найден
            }
        }
        return -(low + 1); // Элемент не найден, low — позиция для вставки
    }

    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCapacity = elements.length * 2;
            if (newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }
            Object[] newElements = new Object[newCapacity];
            System.arraycopy(elements, 0, newElements, 0, size);
            elements = newElements;
        }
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
    public boolean contains(Object o) {
        if (o == null && comparator == null) {
            return false;
        }
        try {
            return binarySearch(o) >= 0;
        } catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public boolean add(E e) {
        int index = binarySearch(e);
        if (index >= 0) {
            return false; // Дубликат уже существует
        }

        int insertionPoint = -(index + 1);
        ensureCapacity(size + 1);

        // Сдвигаем элементы вправо, освобождая место для вставки
        System.arraycopy(elements, insertionPoint, elements, insertionPoint + 1, size - insertionPoint);
        elements[insertionPoint] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null && comparator == null) {
            return false;
        }
        int index;
        try {
            index = binarySearch(o);
        } catch (ClassCastException e) {
            return false;
        }

        if (index < 0) {
            return false; // Элемент не найден
        }

        // Сдвигаем элементы влево, затирая удаляемый элемент
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null; // Помощь сборщику мусора
        return true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    // =========================================================================
    // Массовые операции уровня C
    // =========================================================================

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E item : c) {
            if (add(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object item : c) {
            if (remove(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        int writeIndex = 0;

        // Проходим по массиву за один проход и оставляем только общие элементы
        for (int readIndex = 0; readIndex < size; readIndex++) {
            Object current = elements[readIndex];
            if (c.contains(current)) {
                elements[writeIndex++] = current;
            } else {
                modified = true;
            }
        }

        // Очищаем оставшийся хвост массива
        for (int i = writeIndex; i < size; i++) {
            elements[i] = null;
        }
        size = writeIndex;
        return modified;
    }

    // =========================================================================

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

