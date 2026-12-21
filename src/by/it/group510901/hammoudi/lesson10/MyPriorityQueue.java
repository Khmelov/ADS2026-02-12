package by.it.group510901.hammoudi.lesson10;

import java.util.*;

//Реализация приоритетной очереди на основе двоичной кучи в массиве.
public class MyPriorityQueue<E extends Comparable<? super E>> implements Queue<E> {

    private E[] elements;
    private int size;
    private static final int DEFAULT_CAPACITY = 10;

    public MyPriorityQueue() {
        //создаем Comparable[] и приводим к E[]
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

    private void swap(int i, int j) {
        E temp = elements[i];
        elements[i] = elements[j];
        elements[j] = temp;
    }

    //Поднимает элемент вверх, пока он меньше своего родителя.
    private void siftUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (elements[index].compareTo(elements[parentIndex]) >= 0) {
                // Свойство кучи восстановлено
                break;
            }
            swap(index, parentIndex);
            index = parentIndex;
        }
    }

    //Опускает элемент вниз, пока он больше своих потомков.
    private void siftDown(int index) {
        while (true) {
            int leftChild = 2 * index + 1;
            int rightChild = 2 * index + 2;
            int smallest = index;

            if (leftChild < size && elements[leftChild].compareTo(elements[smallest]) < 0) {
                smallest = leftChild;
            }
            if (rightChild < size && elements[rightChild].compareTo(elements[smallest]) < 0) {
                smallest = rightChild;
            }
            if (smallest == index) {
                break;
            }
            swap(index, smallest);
            index = smallest;
        }
    }

    //Перестраивает всю кучу
    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    //Возвращает строковое представление очереди в виде массива.
    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }

    //Возвращает текущее количество элементов в очереди.
    @Override
    public int size() {
        return size;
    }

    //Полностью очищает приоритетную очередь.
    @Override
    public void clear() {
        // Затираем ссылки для сборщика мусора
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    //Добавляет элемент в очередь.
    @Override
    public boolean add(E element) {
        if (element == null) throw new NullPointerException("Element cannot be null");
        ensureCapacity();
        elements[size] = element;
        siftUp(size);
        size++;
        return true;
    }

    //Добавляет элемент.
    @Override
    public boolean offer(E element) {
        return add(element);
    }

    //Удаляет и возвращает первый (минимальный) элемент.
    @Override
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException("Queue is empty");
        }
        return poll();
    }

    //Удаляет и возвращает первый (минимальный) элемент.
    @Override
    public E poll() {
        if (size == 0) return null;
        E root = elements[0];

        // Перемещаем последний элемент в корень и восстанавливаем кучу
        elements[0] = elements[size - 1];
        elements[size - 1] = null; // Очищаем память
        size--;

        if (size > 0) {
            siftDown(0);
        }
        return root;
    }

    //Возвращает первый (минимальный) элемент
    @Override
    public E element() {
        if (size == 0) {
            throw new NoSuchElementException("Queue is empty");
        }
        return elements[0];
    }

    //Возвращает первый (минимальный) элемент
    @Override
    public E peek() {
        return size == 0 ? null : elements[0];
    }

    //Проверяет, пуста ли очередь.
    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // Проверяет, содержится ли указанный объект в очереди.
    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (Objects.equals(o, elements[i])) {
                return true;
            }
        }
        return false;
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

    //Проверяет, содержатся ли все элементы из переданной коллекции в нашей очереди.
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

    //Добавляет все элементы из переданной коллекции в нашу очередь.
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        int newSize = 0;
        // Фильтруем элементы, которых нет в коллекции c
        for (int i = 0; i < size; i++) {
            if (!c.contains(elements[i])) {
                elements[newSize++] = elements[i];
            } else {
                modified = true;
            }
        }
        // Обнуляем оставшиеся ячейки
        for (int i = newSize; i < size; i++) {
            elements[i] = null;
        }
        size = newSize;
        if (modified && size > 0) {
            // Перестраиваем кучу, так как структура нарушена
            heapify();
        }
        return modified;
    }

    //Удаляет из очереди все элементы, которые содержатся в переданной коллекции.
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        int newSize = 0;

        // Оставляем только те элементы, которые есть в коллекции c
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) {
                elements[newSize++] = elements[i];
            } else {
                modified = true;
            }
        }

        for (int i = newSize; i < size; i++) {
            elements[i] = null;
        }

        size = newSize;
        if (modified && size > 0) {
            heapify();
        }
        return modified;
    }

    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
}
