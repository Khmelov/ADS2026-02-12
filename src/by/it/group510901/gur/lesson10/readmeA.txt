package by.it.group510901.gur.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

public class MyArrayDeque<E> implements Deque<E> {

    // Внутренний массив. Java не даёт создать new E[], поэтому храним Object[]
    private Object[] elements = new Object[10];

    // head — индекс первого элемента
    // tail — индекс ячейки ПОСЛЕ последнего элемента
    // size — сколько элементов реально лежит
    private int head = 0;
    private int tail = 0;
    private int size = 0;

    // Расширение массива при переполнении
    private void ensureCapacity() {
        if (size == elements.length) {
            Object[] newElements = new Object[elements.length * 2 + 1];
            // Копируем элементы в правильном порядке, начиная с head
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[(head + i) % elements.length];
            }
            elements = newElements;
            head = 0;
            tail = size;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        String result = "[";
        for (int i = 0; i < size; i++) {
            result += elements[(head + i) % elements.length];
            if (i < size - 1) {
                result += ", ";
            }
        }
        return result + "]";
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element) {
        ensureCapacity();
        // Сдвигаем head на 1 назад по кругу
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        ensureCapacity();
        elements[tail] = element;
        // Сдвигаем tail на 1 вперёд по кругу
        tail = (tail + 1) % elements.length;
        size++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E element() {
        if (size == 0) {
            throw new IndexOutOfBoundsException("Deque is empty");
        }
        return (E) elements[head];
    }

    @Override
    public E getFirst() {
        return element();
    }

    @Override
    @SuppressWarnings("unchecked")
    public E getLast() {
        if (size == 0) {
            throw new IndexOutOfBoundsException("Deque is empty");
        }
        // tail указывает на ячейку ПОСЛЕ последнего — значит последний на (tail-1)
        return (E) elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (size == 0) {
            return null;
        }
        E value = (E) elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return value;
    }

    @Override
    public E pollFirst() {
        return poll();
    }

    @Override
    @SuppressWarnings("unchecked")
    public E pollLast() {
        if (size == 0) {
            return null;
        }
        tail = (tail - 1 + elements.length) % elements.length;
        E value = (E) elements[tail];
        elements[tail] = null;
        size--;
        return value;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы Deque — заглушки (не обязательны)   ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean isEmpty() { throw new UnsupportedOperationException(); }

    @Override
    public boolean contains(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

    @Override
    public Object[] toArray() { throw new UnsupportedOperationException(); }

    @Override
    public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }

    @Override
    public boolean remove(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }

    @Override
    public void clear() { throw new UnsupportedOperationException(); }

    @Override
    public boolean offer(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E remove() { throw new UnsupportedOperationException(); }

    @Override
    public E peek() { throw new UnsupportedOperationException(); }

    @Override
    public boolean offerFirst(E e) { throw new UnsupportedOperationException(); }

    @Override
    public boolean offerLast(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E removeFirst() { throw new UnsupportedOperationException(); }

    @Override
    public E removeLast() { throw new UnsupportedOperationException(); }

    @Override
    public E peekFirst() { throw new UnsupportedOperationException(); }

    @Override
    public E peekLast() { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }

    @Override
    public void push(E e) { throw new UnsupportedOperationException(); }

    @Override
    public E pop() { throw new UnsupportedOperationException(); }

    @Override
    public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}