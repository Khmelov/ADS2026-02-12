package by.it.group551001.gaiduk.lesson10;

import java.util.Queue;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyPriorityQueue<E> implements Queue<E> {

    private static final int DEFAULT_CAPACITY = 11;
    private Object[] heap;
    private int size;
    private final ComparatorHelper<E> comparatorHelper;

    /////////////////////////////////////////////////////////////////////////
    //////       Вспомогательный класс для сравнения элементов        ///////
    /////////////////////////////////////////////////////////////////////////

    /**
     * Поскольку мы не можем использовать Comparator из стандартной библиотеки,
     * создаём свой интерфейс для сравнения.
     */
    public interface MyComparator<E> {
        int compare(E o1, E o2);
    }

    private static class ComparatorHelper<E> {
        private final MyComparator<E> comparator;

        @SuppressWarnings("unchecked")
        ComparatorHelper(MyComparator<E> comparator) {
            this.comparator = comparator;
        }

        @SuppressWarnings("unchecked")
        int compare(E o1, E o2) {
            if (comparator != null) {
                return comparator.compare(o1, o2);
            }
            // Естественный порядок — приводим к Comparable
            return ((Comparable<? super E>) o1).compareTo(o2);
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////                     Конструкторы                            ///////
    /////////////////////////////////////////////////////////////////////////

    public MyPriorityQueue() {
        this(DEFAULT_CAPACITY, null);
    }

    public MyPriorityQueue(int initialCapacity) {
        this(initialCapacity, null);
    }

    public MyPriorityQueue(MyComparator<E> comparator) {
        this(DEFAULT_CAPACITY, comparator);
    }

    public MyPriorityQueue(int initialCapacity, MyComparator<E> comparator) {
        if (initialCapacity < 1) {
            initialCapacity = 1;
        }
        this.heap = new Object[initialCapacity];
        this.size = 0;
        this.comparatorHelper = new ComparatorHelper<>(comparator);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < size; i++) {
            sb.append(heap[i]);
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
    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
    }

    @Override
    public boolean remove(Object o) {
        return false;
    }

    @Override
    public E remove() {
        E element = poll();
        if (element == null) {
            throw new NoSuchElementException("Queue is empty");
        }
        return element;
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException("Element cannot be null");
        }

        ensureCapacity();
        heap[size] = element;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (size == 0) {
            return null;
        }

        E result = (E) heap[0];
        size--;

        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            siftDown(0);
        } else {
            heap[0] = null;
        }

        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        return size == 0 ? null : (E) heap[0];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E element() {
        if (size == 0) {
            throw new NoSuchElementException("Queue is empty");
        }
        return (E) heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////          Методы работы с коллекциями                        ///////
    /////////////////////////////////////////////////////////////////////////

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
        if (c == null) {
            throw new NullPointerException("Collection cannot be null");
        }

        boolean modified = false;
        for (E element : c) {
            if (offer(element)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException("Collection cannot be null");
        }

        boolean modified = false;
        // Пересобираем кучу из элементов, которых нет в c
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            @SuppressWarnings("unchecked")
            E element = (E) heap[i];
            if (!c.contains(element)) {
                heap[newSize++] = element;
            } else {
                modified = true;
            }
        }

        // Обнуляем "хвост"
        for (int i = newSize; i < size; i++) {
            heap[i] = null;
        }
        size = newSize;

        // Восстанавливаем свойства кучи
        if (modified) {
            heapify();
        }

        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) {
            throw new NullPointerException("Collection cannot be null");
        }

        boolean modified = false;
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            @SuppressWarnings("unchecked")
            E element = (E) heap[i];
            if (c.contains(element)) {
                heap[newSize++] = element;
            } else {
                modified = true;
            }
        }

        for (int i = newSize; i < size; i++) {
            heap[i] = null;
        }
        size = newSize;

        if (modified) {
            heapify();
        }

        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    //////          Вспомогательные методы кучи                        ///////
    /////////////////////////////////////////////////////////////////////////

    /**
     * Просеивание вверх: элемент поднимается, пока меньше родителя.
     * Используется при добавлении.
     */
    @SuppressWarnings("unchecked")
    private void siftUp(int index) {
        E element = (E) heap[index];

        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            E parent = (E) heap[parentIndex];

            // Если родитель <= элемент, останавливаемся (min-heap)
            if (comparatorHelper.compare(parent, element) <= 0) {
                break;
            }

            heap[index] = parent;
            index = parentIndex;
        }

        heap[index] = element;
    }

    /**
     * Просеивание вниз: элемент опускается, пока больше наименьшего из детей.
     * Используется при извлечении минимума.
     */
    @SuppressWarnings("unchecked")
    private void siftDown(int index) {
        E element = (E) heap[index];
        int half = size / 2;

        while (index < half) {
            int leftChildIndex = 2 * index + 1;
            int rightChildIndex = leftChildIndex + 1;

            // Выбираем наименьшего из детей
            int smallestChildIndex = leftChildIndex;
            E smallestChild = (E) heap[leftChildIndex];

            if (rightChildIndex < size) {
                E rightChild = (E) heap[rightChildIndex];
                if (comparatorHelper.compare(rightChild, smallestChild) < 0) {
                    smallestChildIndex = rightChildIndex;
                    smallestChild = rightChild;
                }
            }

            // Если элемент <= наименьшего ребёнка, останавливаемся
            if (comparatorHelper.compare(element, smallestChild) <= 0) {
                break;
            }

            heap[index] = smallestChild;
            index = smallestChildIndex;
        }

        heap[index] = element;
    }

    /**
     * Построение кучи из неупорядоченного массива за O(n).
     * Используется после removeAll / retainAll.
     */
    private void heapify() {
        for (int i = (size / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    /**
     * Расширение массива при заполнении.
     */
    private void ensureCapacity() {
        if (size == heap.length) {
            int newCapacity = heap.length * 2 + 1;
            Object[] newHeap = new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newHeap[i] = heap[i];
            }
            heap = newHeap;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////          Методы интерфейса Collection (заглушки)            ///////
    //////          т.к. Queue наследует Collection                     ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return (E) heap[currentIndex++];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException("Iterator remove not supported");
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = heap[i];
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
        }

        for (int i = 0; i < size; i++) {
            a[i] = (T) heap[i];
        }

        if (a.length > size) {
            a[size] = null;
        }

        return a;
    }
}