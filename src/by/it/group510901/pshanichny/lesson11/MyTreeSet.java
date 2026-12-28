package by.it.group510901.pshanichny.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyTreeSet<E> implements Set<E> {

    private Object[] array;
    private int count;

    public MyTreeSet() {
        this.array = new Object[16];
        this.count = 0;
    }

    // Бинарный поиск
    // Если найден: возвращает индекс >= 0
    // Если не найден: возвращает -(low + 1), откуда позиция вставки = -res - 1
    private int binarySearch(Object o) {
        if (o == null) {
            return -1;
        }

        int low = 0;
        int high = count - 1;
        Comparable key = (Comparable) o;

        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = key.compareTo((E) array[mid]);

            if (cmp < 0) {
                high = mid - 1;
            } else if (cmp > 0) {
                low = mid + 1;
            } else {
                return mid; // Элемент найден
            }
        }

        return -(low + 1); // Элемент отсутствует, место для вставки — low
    }

    // Динамическое расширение массива в 2 раза
    private void grow() {
        Object[] newArray = new Object[array.length * 2];
        for (int i = 0; i < count; i++) {
            newArray[i] = array[i];
        }
        this.array = newArray;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean contains(Object o) {
        return binarySearch(o) >= 0;
    }

    @Override
    public boolean add(E element) {
        int index = binarySearch(element);
        if (index >= 0) {
            return false; // Дубликаты не сохраняем
        }

        // Извлекаем позицию вставки low
        int insertPos = -(index + 1);

        if (count == array.length) {
            grow();
        }

        // Сдвигаем элементы вправо, начиная с конца
        for (int i = count - 1; i >= insertPos; i--) {
            array[i + 1] = array[i];
        }

        array[insertPos] = element;
        count++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = binarySearch(o);
        if (index < 0) {
            return false; // Элемент не найден
        }

        // Сдвигаем элементы влево
        for (int i = index; i < count - 1; i++) {
            array[i] = array[i + 1];
        }

        // Зануляем освободившийся элемент в хвосте для сборщика мусора
        array[count - 1] = null;
        count--;
        return true;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            array[i] = null;
        }
        this.count = 0;
    }

    @Override
    public String toString() {
        if (count == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < count; i++) {
            sb.append(array[i]);
            if (i < count - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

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
        // Обходим строго справа налево, чтобы удаление со сдвигом не ломало индекс
        for (int i = count - 1; i >= 0; i--) {
            if (!c.contains(array[i])) {
                remove(array[i]);
                modified = true;
            }
        }
        return modified;
    }

    // Заглушки
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}