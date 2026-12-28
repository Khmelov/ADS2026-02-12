package by.it.group510901.kirilenko.lesson10;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyArrayDeque<E> implements Deque<E> {

        private E[] elements;
        private int head;
        private int tail;
        private int size;
        private int capacity;

        @SuppressWarnings("unchecked")
        public MyArrayDeque() {
            this.capacity = 10;
            this.elements = (E[]) new Object[capacity];
            this.head = 0;
            this.tail = 0;
            this.size = 0;
        }


        @Override
        public int size() {
            return size;
        }

        @Override
        public void addFirst(E element) {
            if (element == null) throw new NullPointerException();
            if (size == capacity) resize();
            head = (head - 1 + capacity) % capacity;
            elements[head] = element;
            size++;
        }

        @Override
        public void addLast(E element) {
            if (element == null) throw new NullPointerException();
            if (size == capacity) resize();
            elements[tail] = element;
            tail = (tail + 1) % capacity;
            size++;
        }

        @Override
        public boolean add(E element) {
            addLast(element);
            return true;
        }

        @Override
        public E getFirst() {
            if (isEmpty()) throw new NoSuchElementException();
            return elements[head];
        }

        @Override
        public E getLast() {
            if (isEmpty()) throw new NoSuchElementException();
            return elements[(tail - 1 + capacity) % capacity];
        }

        @Override
        public E element() {
            return getFirst();
        }

        @Override
        public E poll() {
            return pollFirst();
        }

        @Override
        public E pollFirst() {
            if (isEmpty()) return null;
            E element = elements[head];
            elements[head] = null;
            head = (head + 1) % capacity;
            size--;
            return element;
        }

        @Override
        public E pollLast() {
            if (isEmpty()) return null;
            tail = (tail - 1 + capacity) % capacity;
            E element = elements[tail];
            elements[tail] = null;
            size--;
            return element;
        }

        @Override
        public boolean isEmpty() {
            return size == 0;
        }

        @SuppressWarnings("unchecked")
        private void resize() {
            int newCapacity = capacity * 2;
            E[] newElements = (E[]) new Object[newCapacity];
            for (int i = 0; i < size; i++) {
                newElements[i] = elements[(head + i) % capacity];
            }
            elements = newElements;
            head = 0;
            tail = size;
            capacity = newCapacity;
        }

        @Override
        public String toString() {
            if (isEmpty()) return "[]";
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < size; i++) {
                sb.append(elements[(head + i) % capacity]);
                if (i < size - 1) sb.append(", ");
            }
            sb.append("]");
            return sb.toString();
        }


        @Override
        public void push(E e) { addFirst(e); }

        @Override
        public E pop() { return pollFirst(); }

        @Override
        public boolean offer(E e) { return add(e); }

        @Override
        public boolean offerFirst(E e) { addFirst(e); return true; }

        @Override
        public boolean offerLast(E e) { addLast(e); return true; }

        @Override
        public E peek() { return isEmpty() ? null : elements[head]; }

        @Override
        public E peekFirst() { return peek(); }

        @Override
        public E peekLast() { return isEmpty() ? null : elements[(tail - 1 + capacity) % capacity]; }

        @Override
        public E remove() { return pollFirst(); }

        @Override
        public E removeFirst() {
            if (isEmpty()) throw new NoSuchElementException();
            E element = elements[head];
            elements[head] = null;
            head = (head + 1) % capacity;
            size--;
            return element;
        }

        @Override
        public E removeLast() {
            if (isEmpty()) throw new NoSuchElementException();
            tail = (tail - 1 + capacity) % capacity;
            E element = elements[tail];
            elements[tail] = null;
            size--;
            return element;
        }

        @Override
        public boolean remove(Object o) { throw new UnsupportedOperationException(); }

        @Override
        public boolean contains(Object o) { throw new UnsupportedOperationException(); }

        @Override
        public Iterator<E> iterator() { throw new UnsupportedOperationException(); }

        @Override
        public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }

        @Override
        public Object[] toArray() { throw new UnsupportedOperationException(); }

        @Override
        public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }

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
        public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }

        @Override
        public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    }