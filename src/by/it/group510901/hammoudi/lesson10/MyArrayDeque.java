package by.it.group510901.hammoudi.lesson10;

import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

//Реализация интерфейса Deque на основе кольцевого (циклического) массива.
public class MyArrayDeque<E> implements Deque<E> {

    private E[] elements;
    // Индекс первого элемента
    private int head;
    // Индекс, куда будет добавлен следующий элемент в конец
    private int tail;
    // Текущее количество элементов
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        this.elements = (E[]) new Object[DEFAULT_CAPACITY];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    public MyArrayDeque(int capacity) {
        if (capacity <= 0) {
            capacity = DEFAULT_CAPACITY;
        }
        this.elements = (E[]) new Object[capacity];
        this.head = 0;
        this.tail = 0;
        this.size = 0;
    }

    //Вспомогательный метод для увеличения емкости массива.
    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size == elements.length) {
            int newCapacity = elements.length * 2;
            E[] newElements = (E[]) new Object[newCapacity];
            // Перекладываем элементы в правильном порядке, начиная с head
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[(head + i) % elements.length];
            }
            elements = newElements;
            head = 0;
            tail = size;
        }
    }

    //Возвращает строковое представление очереди.
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        // Используем StringBuilder для эффективности (он не является коллекцией)
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            E element = elements[(head + i) % elements.length];
            result.append(element);
            if (i < size - 1) {
                result.append(", ");
            }
        }
        result.append("]");
        return result.toString();
    }

    //Возвращает текущее количество элементов в очереди.
    @Override
    public int size() {
        return size;
    }

    //Добавляет элемент в конец очереди.
    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    //Добавляет элемент в конец очереди (стандартный метод интерфейса).
    @Override
    public void addFirst(E element) {
        ensureCapacity();
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }

    //Добавляет элемент в конец очереди.
    @Override
    public void addLast(E element) {
        ensureCapacity();
        elements[tail] = element;
        tail = (tail + 1) % elements.length;
        size++;
    }

    //Возвращает первый элемент (без удаления).
    @Override
    public E element() {
        return getFirst();
    }

    //Возвращает первый элемент очереди (без удаления).
    @Override
    public E getFirst() {
        if (size == 0) {
            // ВАЖНО: Стандартный ArrayDeque выбрасывает именно это исключение
            throw new NoSuchElementException("Deque is empty");
        }
        return elements[head];
    }

    //Возвращает последний элемент очереди (без удаления).
    @Override
    public E getLast() {
        if (size == 0) {
            // ВАЖНО: Стандартный ArrayDeque выбрасывает именно это исключение
            throw new NoSuchElementException("Deque is empty");
        }
        int lastIndex = (tail - 1 + elements.length) % elements.length;
        return elements[lastIndex];
    }

    //Извлекает и удаляет первый элемент.
    @Override
    public E poll() {
        return pollFirst();
    }

    //Извлекает и удаляет первый элемент очереди.
    @Override
    public E pollFirst() {
        if (size == 0) {
            return null;
        }
        E element = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return element;
    }

    //Извлекает и удаляет последний элемент очереди.
    @Override
    public E pollLast() {
        if (size == 0) {
            return null;
        }
        tail = (tail - 1 + elements.length) % elements.length;
        E element = elements[tail];
        elements[tail] = null;
        size--;
        return element;
    }

    @Override public boolean isEmpty() { return size == 0; }
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(java.util.Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(java.util.Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
    @Override public boolean offer(E e) { throw new UnsupportedOperationException(); }
    @Override public boolean offerFirst(E e) { throw new UnsupportedOperationException(); }
    @Override public boolean offerLast(E e) { throw new UnsupportedOperationException(); }
    @Override public E remove() { throw new UnsupportedOperationException(); }
    @Override public E removeFirst() { throw new UnsupportedOperationException(); }
    @Override public E removeLast() { throw new UnsupportedOperationException(); }
    @Override public E peek() { throw new UnsupportedOperationException(); }
    @Override public E peekFirst() { throw new UnsupportedOperationException(); }
    @Override public E peekLast() { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public void push(E e) { throw new UnsupportedOperationException(); }
    @Override public E pop() { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}