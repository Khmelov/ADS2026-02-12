package by.it.group510901.hammoudi.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListB<E> implements List<E> {

    // Внутренний массив для хранения элементов
    private Object[] elements;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;
    // Конструктор создаёт пустой список с массивом на 10 ячеек
    public ListB() {
        this.elements = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    // Конструктор с заданной начальной ёмкостью
    public ListB(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная емкость не может быть отрицательной: " + initialCapacity);
        }
        this.elements = new Object[initialCapacity];
        this.size = 0;
    }

     //Вспомогательный метод для увеличения ёмкости массива
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            // Вычисляем новую вместимость
            int newCapacity = elements.length + (elements.length >> 1) + 1;
            if (newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }
            Object[] newElements = new Object[newCapacity];
            // Копируем все реально существующие элементы из старого массива в новый
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            // Заменяем старый массив новым
            elements = newElements;
        }
    }

     //Проверяет, что индекс находится в допустимых границах списка
    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", Размер: " + size);
        }
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    // Возвращает строковое представление списка
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        // Проходим по всем реально существующим элементам
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(elements[i] == this ? "(this Collection)" : elements[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    // Добавляет элемент в конец списка
    @Override
    public boolean add(E e) {
        ensureCapacity(size + 1);
        // Записываем элемент в первую свободную ячейку и увеличиваем счётчик size
        elements[size++] = e;
        return true;
    }

    // Удаляет элемент по указанному индексу и возвращает удалённое значение
    @Override
    public E remove(int index) {
        checkIndex(index);
        E oldValue = (E) elements[index];
        // Вычисляем количество элементов, которые находятся справа от удаляемого
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            // Сдвигаем все элементы справа на одну позицию влево
            for (int i = index; i < size - 1; i++) {
                elements[i] = elements[i + 1];
            }
        }
        elements[--size] = null;
        return oldValue;
    }

    // Возвращает текущее количество элементов в списке
    @Override
    public int size() {
        return size;
    }

    // Вставляет элемент в указанную позицию, сдвигая существующие элементы вправо
    @Override
    public void add(int index, E element) {
        // Проверяем, что индекс допустим для вставки
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", Размер: " + size);
        }
        ensureCapacity(size + 1);
        // Сдвигаем элементы вправо, начиная с конца, чтобы освободить позицию index
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }
        // Записываем новый элемент в освободившуюся позицию
        elements[index] = element;
        size++;
    }

    // Удаляет первое вхождение указанного объекта, если он присутствует в списке
    @Override
    public boolean remove(Object o) {
        // Находим индекс первого вхождения элемента
        int index = indexOf(o);
        if (index >= 0) {
            remove(index);
            return true;
        }
        return false;
    }

    // Заменяет элемент по указанному индексу и возвращает предыдущее значение
    @Override
    public E set(int index, E element) {
        checkIndex(index);
        E oldValue = (E) elements[index];
        // Заменяем элемент на новый
        elements[index] = element;
        // Возвращаем старое значение
        return oldValue;
    }

    // Проверяет, пуст ли список
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Удаляет все элементы из списка
    @Override
    public void clear() {
        // Зануляем все ячейки, которые содержали элементы
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    // Возвращает индекс первого вхождения указанного объекта
    @Override
    public int indexOf(Object o) {
        // Проходим по всем элементам списка
        for (int i = 0; i < size; i++) {
            // Сравниваем элементы с учётом возможного null
            if (o == null ? elements[i] == null : o.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    // Возвращает элемент по указанному индексу
    @Override
    public E get(int index) {
        checkIndex(index);
        // Приводим тип Object к E и возвращаем
        return (E) elements[index];
    }

    // Проверяет, содержится ли указанный объект в списке
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    // Возвращает индекс последнего вхождения указанного объекта
    @Override
    public int lastIndexOf(Object o) {
        // Ищем с конца массива к началу
        for (int i = size - 1; i >= 0; i--) {
            if (o == null ? elements[i] == null : o.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return false;
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ///
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}


