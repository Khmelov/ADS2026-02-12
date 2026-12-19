package by.it.group551001.biarezina.lesson11;

//    Задание на уровень C
//
//    Создайте class MyTreeSet<E>, который реализует интерфейс Set<E>
//    и работает на основе отсортированного массива (любым способом)
//    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ
//
//    Метод toString() должен выводить элементы в порядке их возрастания
//    Формат вывода: скобки (квадратные) и разделитель (запятая с пробелом) должны
//    быть такими же как в методе toString() обычной коллекции
//
//    /////////////////////////////////////////////////////////////////////////
//    //////               Обязательные к реализации методы             ///////
//    /////////////////////////////////////////////////////////////////////////
//
//                toString()
//                size()
//                clear()
//                isEmpty()
//                add(Object)
//                remove(Object)
//                contains(Object)
//
//                containsAll(Collection)
//                addAll(Collection)
//                removeAll(Collection)
//                retainAll(Collection)

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@SuppressWarnings("all")
public class MyTreeSet<E> implements Set<E> {

    private E[] elements;
    private int size = 0;
    private static final int DEFAULT_CAPACITY = 10;

    @SuppressWarnings("unchecked")
    public MyTreeSet() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        int oldCapacity = elements.length;
        int newCapacity = oldCapacity + (oldCapacity / 2) + 1;
        E[] newElements = (E[]) new Object[newCapacity];
        System.arraycopy(elements, 0, newElements, 0, size);
        elements = newElements;
    }

    // возвращает индекс элемента или -(pos + 1)
    @SuppressWarnings("unchecked")
    private int binarySearch(Object o) {
        int low = 0;
        int high = size - 1;
        Comparable<Object> key = (Comparable<Object>) o;

        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = key.compareTo(elements[mid]);

            if (cmp > 0) {
                low = mid + 1;
            } else if (cmp < 0) {
                high = mid - 1;
            } else {
                return mid; // Элемент найден
            }
        }
        return -(low + 1); // Элемент не найден; low — позиция для вставки
    }

    // =========================================================================
    //               Обязательные к реализации методы (Задание C)
    // =========================================================================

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
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        return binarySearch(o) >= 0;
    }

    @Override
    public boolean add(E e) {
        if (e == null) {
            throw new NullPointerException();
        }
        int index = binarySearch(e);

        // Если элемент уже присутствует в множестве
        if (index >= 0) {
            return false;
        }

        // Вычисляем индекс вставки
        int insertionIndex = -(index + 1);

        if (size >= elements.length) {
            grow();
        }

        // Сдвигаем элементы вправо для освобождения ячейки
        System.arraycopy(elements, insertionIndex, elements, insertionIndex + 1, size - insertionIndex);
        elements[insertionIndex] = e;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            return false;
        }
        int index = binarySearch(o);

        if (index < 0) {
            return false; // Элемент не найден
        }

        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null;
        return true;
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

    // =========================================================================
    //   Методы работы с коллекциями (Collection methods)
    // =========================================================================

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
            if (remove(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        for (int i = size - 1; i >= 0; i--) {
            if (!c.contains(elements[i])) {
                remove(elements[i]);
                modified = true;
            }
        }
        return modified;
    }

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}