package by.it.group510901.hammoudi.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;


 //Реализация множества (Set) на основе отсортированного массива.
 //Для поиска используется бинарный поиск
public class MyTreeSet<E extends Comparable<? super E>> implements Set<E> {

    private E[] elements;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        // Создаем массив Comparable, так как E должно быть Comparable для сортировки
        this.elements = (E[]) new Comparable[DEFAULT_CAPACITY];
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            E[] newElements = (E[]) new Comparable[elements.length * 2];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            elements = newElements;
        }
    }

    //Бинарный поиск элемента в отсортированном массиве.
    private int binarySearch(E key) {
        int low = 0;
        int high = size - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = elements[mid].compareTo(key);

            if (cmp < 0) {
                low = mid + 1;
            } else if (cmp > 0) {
                high = mid - 1;
            } else {
                return mid;
            }
        }
        // Элемент не найден. (закодированная позиция вставки)
        return -(low + 1);
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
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
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException("Null elements are not allowed");
        }
        ensureCapacity();
        int index = binarySearch(element);
        // Если индекс >= 0, значит элемент уже есть в множестве
        if (index >= 0) {
            return false;
        }
        // Вычисляем, куда нужно вставить элемент
        int insertPos = -(index + 1);
        // Сдвигаем все элементы вправо, начиная с позиции вставки
        for (int i = size; i > insertPos; i--) {
            elements[i] = elements[i - 1];
        }
        // Вставляем элемент
        elements[insertPos] = element;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) return false;
        try {
            @SuppressWarnings("unchecked")
            E casted = (E) o;
            int index = binarySearch(casted);
            // Если элемент найден
            if (index >= 0) {
                // Сдвигаем элементы влево, чтобы заполнить пустоту
                for (int i = index; i < size - 1; i++) {
                    elements[i] = elements[i + 1];
                }
                elements[size - 1] = null; // Убираем ссылку для сборщика мусора
                size--;
                return true;
            }
        } catch (ClassCastException e) {
            // Если тип объекта несовместим
            return false;
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;

        try {
            @SuppressWarnings("unchecked")
            E casted = (E) o;
            return binarySearch(casted) >= 0;
        } catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object e : c) {
            // Используем while на случай, если в переданной коллекции есть дубликаты
            while (remove(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        // Оставляем только те элементы, которые есть в коллекции c
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) {
                elements[newSize++] = elements[i];
            }
        }
        boolean modified = (size != newSize);
        // Зачищаем "хвост" массива
        for (int i = newSize; i < size; i++) {
            elements[i] = null;
        }
        size = newSize;

        return modified;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
}
