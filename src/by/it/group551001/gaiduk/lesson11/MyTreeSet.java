package by.it.group551001.gaiduk.lesson11;

import java.util.Set;
import java.util.Iterator;
import java.util.Collection;

public class MyTreeSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;

    public MyTreeSet() {
        elements = new Object[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException("Null elements are not supported");
        }

        // Бинарный поиск позиции для вставки
        int left = 0;
        int right = size;

        while (left < right) {
            int mid = (left + right) >>> 1;
            int cmp = compare(element, (E) elements[mid]);
            if (cmp > 0) {
                left = mid + 1;
            } else if (cmp < 0) {
                right = mid;
            } else {
                return false; // Элемент уже существует
            }
        }

        // left - позиция для вставки
        ensureCapacity();
        // Сдвигаем элементы вправо, чтобы освободить место
        System.arraycopy(elements, left, elements, left + 1, size - left);
        elements[left] = element;
        size++;

        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean remove(Object element) {
        if (element == null) {
            return false;
        }

        int index = indexOf(element);
        if (index < 0) {
            return false;
        }

        // Сдвигаем элементы влево
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[size - 1] = null;
        size--;

        return true;
    }

    @Override
    public boolean contains(Object element) {
        if (element == null) {
            return false;
        }
        return indexOf(element) >= 0;
    }

    @SuppressWarnings("unchecked")
    private int indexOf(Object element) {
        int left = 0;
        int right = size - 1;

        while (left <= right) {
            int mid = (left + right) >>> 1;
            int cmp = compare((E) element, (E) elements[mid]);
            if (cmp > 0) {
                left = mid + 1;
            } else if (cmp < 0) {
                right = mid - 1;
            } else {
                return mid;
            }
        }

        return -1;
    }

    @SuppressWarnings("unchecked")
    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private void ensureCapacity() {
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2];
            System.arraycopy(elements, 0, newElements, 0, size);
            elements = newElements;
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E element : c) {
            if (add(element)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object element : c) {
            if (remove(element)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        int i = 0;

        while (i < size) {
            if (!c.contains(elements[i])) {
                // Удаляем элемент на позиции i
                System.arraycopy(elements, i + 1, elements, i, size - i - 1);
                elements[size - 1] = null;
                size--;
                modified = true;
                // Не увеличиваем i, так как следующий элемент сдвинулся на позицию i
            } else {
                i++;
            }
        }

        return modified;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(elements[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    // Остальные методы интерфейса Set - заглушки
    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException("Not implemented");
    }
}