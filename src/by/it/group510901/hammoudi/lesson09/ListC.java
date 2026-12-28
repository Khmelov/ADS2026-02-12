package by.it.group510901.hammoudi.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    // Внутренний массив для хранения элементов
    private Object[] elements;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;
    // Конструктор создает пустой список с массивом на 10 ячеек
    public ListC() {
        this.elements = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }

    // Конструктор с заданной начальной емкостью
    public ListC(int initialCapacity) {
        if (initialCapacity < 0) {
            throw new IllegalArgumentException("Начальная емкость не может быть отрицательной: " + initialCapacity);
        }
        this.elements = new Object[initialCapacity];
        this.size = 0;
    }

    // Увеличивает вместимость внутреннего массива, если текущей длины недостаточно
    private void ensureCapacity(int minCapacity) {
        if (minCapacity > elements.length) {
            int newCapacity = elements.length + (elements.length >> 1) + 1;
            if (newCapacity < minCapacity) {
                newCapacity = minCapacity;
            }
            // Создаем новый массив большего размера
            Object[] newElements = new Object[newCapacity];
            // копируем все элементы
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }
            // Заменяем старый массив новым
            elements = newElements;
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", Размер: " + size);
        }
    }

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// ///               Обязательные к реализации методы             ///////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    // Возвращает строковое представление списка
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        //Создаётся объект StringBuilder для эффективного построения строки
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
        // Кладем элемент в первую свободную ячейку и увеличиваем счетчик size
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
            // Сдвигаем все элементы справа от удаленного на одну позицию влево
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

    // Вставляет элемент в указанную позицию, сдвигая последующие элементы вправо
    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", Размер: " + size);
        }
        ensureCapacity(size + 1);
        // Сдвигаем элементы вправо, чтобы освободить место под новый элемент
        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }
        elements[index] = element;
        size++;
    }

    // Удаляет первое вхождение указанного объекта, если он есть в списке
    @Override
    public boolean remove(Object o) {
        // Находим индекс элемента, если он есть - удаляем по индексу
        int index = indexOf(o);
        if (index >= 0) {
            remove(index);
            return true;
        }
        return false;
    }

    // Заменяет элемент по указанному индексу и возвращает старое значение
    @Override
    public E set(int index, E element) {
        checkIndex(index);
        E oldValue = (E) elements[index];
        // Заменяем на новое
        elements[index] = element;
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
        // Зануляем все ячейки
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    // Возвращает индекс первого вхождения указанного объекта
    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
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
        return (E) elements[index]; // Приводим тип Object к E
    }

    // Проверяет, содержится ли указанный объект в списке
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    // Возвращает индекс последнего вхождения указанного объекта или -1, если не найден
    @Override
    public int lastIndexOf(Object o) {
        // Ищем с конца массива
        for (int i = size - 1; i >= 0; i--) {
            if (o == null ? elements[i] == null : o.equals(elements[i])) {
                return i;
            }
        }
        return -1;
    }

    // Проверяет, что каждый элемент коллекции c есть в нашем списке
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    // Добавляет все элементы коллекции c в конец списка
    @Override
    public boolean addAll(Collection<? extends E> c) {
        // Делаем «снимок» коллекции c в отдельный массив
        Object[] a = c.toArray();
        int numNew = a.length;
        ensureCapacity(size + numNew);
        // добавляем все элементы в конец
        for (Object o : a) {
            elements[size++] = o;
        }
        // Возвращаем true, если коллекция не пуста
        return numNew != 0;
    }

    // Вставляет все элементы коллекции c в указанную позицию
    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Индекс: " + index + ", Размер: " + size);
        }
        Object[] a = c.toArray();
        int numNew = a.length;
        ensureCapacity(size + numNew);
        int numMoved = size - index;
        if (numMoved > 0) {
            // Сдвигаем существующие элементы вправо, чтобы освободить место для целой коллекции
            for (int i = size - 1; i >= index; i--) {
                elements[i + numNew] = elements[i];
            }
        }
        // Вставляем элементы новой коллекции
        for (int i = 0; i < numNew; i++) {
            elements[index + i] = a[i];
        }
        size += numNew;
        // Возвращаем true, если коллекция не пуста
        return numNew != 0;
    }

    // Удаляет из списка все элементы, которые содержатся в коллекции c
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) {
                remove(i);
                //уменьшаем i, чтобы не пропустить следующий
                i--;
                modified = true;
            }
        }
        return modified;
    }

    // Оставляет в списке только те элементы, которые содержатся в коллекции c
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        for (int i = 0; i < size; i++) {
            if (!c.contains(elements[i])) { // Если элемента нет в коллекции - удаляем его.
                remove(i);
                i--;
                modified = true;
            }
        }
        return modified;
    }

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// ///               Опциональные к реализации методы             ///////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////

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

    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    /// /////        Эти методы имплементировать необязательно    ////////////
    /// /////        но они будут нужны для корректной отладки    ////////////
    /// //////////////////////////////////////////////////////////////////////
    /// //////////////////////////////////////////////////////////////////////
    @Override
    public Iterator<E> iterator() {
        return null;
    }
}
