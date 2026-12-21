package by.it.group510902.kozak.lesson10;


import java.util.Collection;
import java.util.Iterator;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    private E[] elements;
    private int size;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        elements = (E[]) new Object[10];
        size = 0;
    }

    // Размер очереди
    @Override
    public int size() {
        return size;
    }

    // Проверка на пустоту
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Преобразование очереди в строку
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

    // Сравнение элементов
    @SuppressWarnings("unchecked")
    private int compare(E first, E second) {
        return ((Comparable<? super E>) first).compareTo(second);
    }

    // Увеличение массива
    @SuppressWarnings("unchecked")
    private void grow() {
        E[] newElements = (E[]) new Object[elements.length * 2];

        for (int i = 0; i < size; i++) {
            newElements[i] = elements[i];
        }

        elements = newElements;
    }

    // Добавление элемента
    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException();
        }

        if (size == elements.length) {
            grow();
        }

        elements[size] = element;
        siftUp(size);
        size++;

        return true;
    }

    // Восстановление кучи вверх
    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (compare(elements[index], elements[parent]) >= 0) {
                break;
            }

            swap(index, parent);
            index = parent;
        }
    }

    // Восстановление кучи вниз
    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size
                    && compare(elements[left], elements[smallest]) < 0) {
                smallest = left;
            }

            if (right < size
                    && compare(elements[right], elements[smallest]) < 0) {
                smallest = right;
            }

            if (smallest == index) {
                break;
            }

            swap(index, smallest);
            index = smallest;
        }
    }

    // Обмен элементов массива
    private void swap(int first, int second) {
        E temp = elements[first];
        elements[first] = elements[second];
        elements[second] = temp;
    }

    // Добавление с результатом true/false
    @Override
    public boolean offer(E element) {
        return add(element);
    }

    // Получение минимального элемента без удаления
    @Override
    public E peek() {
        if (size == 0) {
            return null;
        }

        return elements[0];
    }

    // Получение минимального элемента с удалением
    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }

        E result = elements[0];

        elements[0] = elements[size - 1];
        elements[size - 1] = null;
        size--;

        if (size > 0) {
            siftDown(0);
        }

        return result;
    }

    // Удаление с исключением, если очередь пуста
    @Override
    public E remove() {
        if (size == 0) {
            throw new java.util.NoSuchElementException();
        }

        return poll();
    }

    // Получение первого элемента с исключением
    @Override
    public E element() {
        if (size == 0) {
            throw new java.util.NoSuchElementException();
        }

        return elements[0];
    }

    // Проверка наличия элемента
    @Override
    public boolean contains(Object element) {
        for (int i = 0; i < size; i++) {
            if (element == null
                    ? elements[i] == null
                    : element.equals(elements[i])) {
                return true;
            }
        }

        return false;
    }

    // Очистка очереди
    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }

        size = 0;
    }

    // Удаление элемента по значению
    @Override
    public boolean remove(Object element) {
        for (int i = 0; i < size; i++) {
            if (element == null
                    ? elements[i] == null
                    : element.equals(elements[i])) {
                removeAt(i);
                return true;
            }
        }

        return false;
    }

    // Удаление элемента по индексу массива
    private void removeAt(int index) {
        elements[index] = elements[size - 1];
        elements[size - 1] = null;
        size--;

        if (index < size) {
            if (index > 0
                    && compare(elements[index],
                    elements[(index - 1) / 2]) < 0) {
                siftUp(index);
            } else {
                siftDown(index);
            }
        }
    }

    // Проверка наличия всех элементов коллекции
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }

        return true;
    }

    // Добавление всех элементов коллекции
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;

        for (E element : c) {
            add(element);
            changed = true;
        }

        return changed;
    }

    // Удаление всех элементов, присутствующих в коллекции
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;

        for (int read = 0; read < size; read++) {
            if (!c.contains(elements[read])) {
                elements[write++] = elements[read];
            } else {
                changed = true;
            }
        }

        for (int i = write; i < size; i++) {
            elements[i] = null;
        }

        size = write;
        heapify();

        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        int write = 0;

        for (int read = 0; read < size; read++) {
            if (c.contains(elements[read])) {
                elements[write++] = elements[read];
            } else {
                changed = true;
            }
        }

        for (int i = write; i < size; i++) {
            elements[i] = null;
        }

        size = write;
        heapify();

        return changed;
    }

    // Восстановление кучи за O(n)
    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    // Заглушки остальных методов интерфейса Collection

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
