package by.it.group510901.kushnerevich.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private E[] elements;
    private int head;
    private int tail;
    private int size;

    @SuppressWarnings("unchecked")
    public MyArrayDeque() {
        elements = (E[]) new Object[DEFAULT_CAPACITY];
        head = 0;
        tail = 0;
        size = 0;
    }

    // обязательные методы

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        int current = head;
        for (int i = 0; i < size; i++) {
            sb.append(elements[current]);
            if (i < size - 1) sb.append(", ");
            current = (current + 1) % elements.length;
        }
        return sb.append("]").toString();
    }

    @Override public int size() { return size; }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean add(E element) { addLast(element); return true; }

    @Override
    public void addFirst(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity();
        head = (head - 1 + elements.length) % elements.length;
        elements[head] = element;
        size++;
    }

    @Override
    public void addLast(E element) {
        if (element == null) throw new NullPointerException();
        ensureCapacity();
        elements[tail] = element;
        tail = (tail + 1) % elements.length;
        size++;
    }

    @Override public E element() { return getFirst(); }

    @Override
    public E getFirst() {
        if (size == 0) throw new NoSuchElementException();
        return elements[head];
    }

    @Override
    public E getLast() {
        if (size == 0) throw new NoSuchElementException();
        return elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override public E poll() { return pollFirst(); }

    @Override
    public E pollFirst() {
        if (size == 0) return null;
        E e = elements[head];
        elements[head] = null;
        head = (head + 1) % elements.length;
        size--;
        return e;
    }

    @Override
    public E pollLast() {
        if (size == 0) return null;
        tail = (tail - 1 + elements.length) % elements.length;
        E e = elements[tail];
        elements[tail] = null;
        size--;
        return e;
    }

    // вспомогательный метод

    @SuppressWarnings("unchecked")
    private void ensureCapacity() {
        if (size < elements.length) return; // место ещё есть — выходим
        E[] newElements = (E[]) new Object[elements.length * 2]; // массив вдвое больше

        // копирую элементы по порядку, начиная с head — так массив "выпрямляется"
        int current = head;
        for (int i = 0; i < size; i++) {
            newElements[i] = elements[current];
            current = (current + 1) % elements.length;
        }
        elements = newElements;
        head = 0;       // теперь всё начинается с нуля
        tail = size;    // и заканчивается на size
    }

    private void removeAt(int index) {
        if (index == 0) { pollFirst(); return; }
        if (index == size - 1) { pollLast(); return; }
        int current = (head + index) % elements.length;
        int next = (current + 1) % elements.length;
        while (next != tail) {
            elements[current] = elements[next];
            current = next;
            next = (next + 1) % elements.length;
        }
        tail = (tail - 1 + elements.length) % elements.length;
        elements[tail] = null;
        size--;
    }

    // остальные методы Deque

    @Override public boolean offer(E e)          { return offerLast(e); }        // offer = в конец
    @Override public boolean offerFirst(E e)     { addFirst(e); return true; }   // в начало
    @Override public boolean offerLast(E e)      { addLast(e);  return true; }   // в конец

    @Override public E remove()                  { return removeFirst(); }       // remove = removeFirst

    @Override public E removeFirst() {
        E e = pollFirst();                                       // пробуем взять
        if (e == null) throw new NoSuchElementException();       // пусто — исключение
        return e;
    }
    @Override public E removeLast() {
        E e = pollLast();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override public E peek()        { return peekFirst(); }                     // peek = peekFirst
    @Override public E peekFirst()   { return size == 0 ? null : elements[head]; } // первый или null
    @Override public E peekLast()    {
        // последний или null
        return size == 0 ? null : elements[(tail - 1 + elements.length) % elements.length];
    }

    @Override public void push(E e)  { addFirst(e); }        // push кладёт в начало
    @Override public E pop()         { return removeFirst(); } // pop берёт из начала

    @Override
    public void clear() { while (size > 0) pollFirst(); } // удаляю пока не пусто

    @Override
    public boolean remove(Object o) {
        if (size == 0) return false;                 // пусто — нечего удалять
        int current = head;                          // идём с первого
        for (int i = 0; i < size; i++) {
            // безопасное сравнение (если o == null — сравниваю по null)
            if (o == null ? elements[current] == null : o.equals(elements[current])) {
                removeAt(i);                         // удаляю по индексу
                return true;
            }
            current = (current + 1) % elements.length; // шаг вперёд по кольцу
        }
        return false;                                // не нашли
    }

    @Override
    public boolean contains(Object o) {
        if (size == 0) return false;
        int current = head;
        for (int i = 0; i < size; i++) {
            if (o == null ? elements[current] == null : o.equals(elements[current])) return true;
            current = (current + 1) % elements.length;
        }
        return false;
    }

    @Override public boolean removeFirstOccurrence(Object o) { return remove(o); } // удаляю первое вхождение
    @Override public boolean removeLastOccurrence(Object o)  { return remove(o); } // упрощённо тоже первое

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) if (!contains(e)) return false; // все ли элементы есть
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { add(e); changed = true; } // добавляю все по очереди
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        // иду с конца, чтобы после removeAt не сбиться с индексов
        for (int i = size - 1; i >= 0; i--) {
            int current = (head + i) % elements.length;
            if (c.contains(elements[current])) { removeAt(i); changed = true; }
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        // иду с конца — оставляю только то, что есть в c
        for (int i = size - 1; i >= 0; i--) {
            int current = (head + i) % elements.length;
            if (!c.contains(elements[current])) { removeAt(i); changed = true; }
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int current = head;
        for (int i = 0; i < size; i++) {
            result[i] = elements[current]; // кладу в массив по порядку
            current = (current + 1) % elements.length;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        // если массив слишком маленький — создаю новый нужного размера
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int current = head;
        for (int i = 0; i < size; i++) {
            a[i] = (T) elements[current];
            current = (current + 1) % elements.length;
        }
        if (a.length > size) a[size] = null; // по контракту оставшийся слот = null
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int current = head; // начинаем с первого
            private int count = 0;      // сколько уже прошли

            @Override public boolean hasNext() { return count < size; }

            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E e = elements[current]; // беру текущий
                current = (current + 1) % elements.length; // шаг вперёд
                count++;
                return e;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private int current = (tail - 1 + elements.length) % elements.length; // начинаем с последнего
            private int count = 0;

            @Override public boolean hasNext() { return count < size; }

            @Override public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E e = elements[current];
                current = (current - 1 + elements.length) % elements.length; // шаг назад
                count++;
                return e;
            }
        };
    }
}