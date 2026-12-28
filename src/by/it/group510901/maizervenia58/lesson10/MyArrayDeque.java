package by.it.group510901.maizervenia58.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

public class MyArrayDeque<E> implements Deque<E> {

    private E[] arr = (E[]) new Object[10]; // массив с элементами
    private int head = 0;
    private int size = 0;

    // переводит номер элемента (0, 1, 2...) в индекс массива.
    private int pos(int i) {
        return (head + i) % arr.length;
    }

    // Если массив заполнен 
    private void grow() {
        if (size < arr.length) return;
        E[] newArr = (E[]) new Object[arr.length * 2];
        for (int i = 0; i < size; i++) {
            newArr[i] = arr[pos(i)];
        }
        arr = newArr;
        head = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(arr[pos(i)]);
        }
        sb.append("]");
        return sb.toString();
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
        grow();
        head = (head - 1 + arr.length) % arr.length; // сдвигаем начало на шаг назад
        arr[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        grow();
        arr[pos(size)] = element;
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (size == 0) throw new java.util.NoSuchElementException();
        return arr[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new java.util.NoSuchElementException();
        return arr[pos(size - 1)];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E result = arr[head];
        arr[head] = null;
        head = (head + 1) % arr.length;
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        E result = arr[pos(size - 1)];
        arr[pos(size - 1)] = null;
        size--;
        return result;
    }

    /////////////////////////////////////////////////////////////////////////
    //////      Остальные методы интерфейса                           ///////
    /////////////////////////////////////////////////////////////////////////

    @Override public boolean offerFirst(E e) { return false; }
    @Override public boolean offerLast(E e) { return false; }
    @Override public E removeFirst() { return null; }
    @Override public E removeLast() { return null; }
    @Override public E peekFirst() { return null; }
    @Override public E peekLast() { return null; }
    @Override public boolean removeFirstOccurrence(Object o) { return false; }
    @Override public boolean removeLastOccurrence(Object o) { return false; }
    @Override public boolean offer(E e) { return false; }
    @Override public E remove() { return null; }
    @Override public E peek() { return null; }
    @Override public boolean addAll(Collection<? extends E> c) { return false; }
    @Override public void push(E e) { }
    @Override public E pop() { return null; }
    @Override public boolean remove(Object o) { return false; }
    @Override public boolean containsAll(Collection<?> c) { return false; }
    @Override public boolean removeAll(Collection<?> c) { return false; }
    @Override public boolean retainAll(Collection<?> c) { return false; }
    @Override public void clear() { }
    @Override public boolean contains(Object o) { return false; }
    @Override public boolean isEmpty() { return false; }
    @Override public Iterator<E> iterator() { return null; }
    @Override public Object[] toArray() { return new Object[0]; }
    @Override public <T> T[] toArray(T[] a) { return null; }
    @Override public Iterator<E> descendingIterator() { return null; }
}
