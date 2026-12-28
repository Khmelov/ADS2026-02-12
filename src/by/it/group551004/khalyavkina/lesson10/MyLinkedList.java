package by.it.group551004.khalyavkina.lesson10;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class MyLinkedList<E> implements Deque<E> {
    private static class Node<E> {
        E value;
        Node<E> previous;
        Node<E> next;

        Node(E value) {
            this.value = value;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;
    private int modCount;

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void addFirst(E element) {
        Node<E> node = new Node<>(element);
        node.next = first;
        if (first == null) last = node;
        else first.previous = node;
        first = node;
        size++;
        modCount++;
    }

    @Override
    public void addLast(E element) {
        Node<E> node = new Node<>(element);
        node.previous = last;
        if (last == null) first = node;
        else last.next = node;
        last = node;
        size++;
        modCount++;
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public boolean offerFirst(E element) {
        addFirst(element);
        return true;
    }

    @Override
    public boolean offerLast(E element) {
        addLast(element);
        return true;
    }

    private E unlink(Node<E> node) {
        if (node.previous == null) first = node.next;
        else node.previous.next = node.next;
        if (node.next == null) last = node.previous;
        else node.next.previous = node.previous;
        size--;
        modCount++;
        E value = node.value;
        node.previous = null;
        node.next = null;
        node.value = null;
        return value;
    }

    // Возвращает узел по индексу, начиная с ближайшего конца списка.
    private Node<E> nodeAt(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        if (index < size / 2) {
            Node<E> node = first;
            for (int i = 0; i < index; i++) node = node.next;
            return node;
        }
        Node<E> node = last;
        for (int i = size - 1; i > index; i--) node = node.previous;
        return node;
    }

    public E remove(int index) {
        return unlink(nodeAt(index));
    }

    private boolean equal(Object a, Object b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public boolean remove(Object element) {
        return removeFirstOccurrence(element);
    }

    @Override
    public boolean removeFirstOccurrence(Object element) {
        for (Node<E> node = first; node != null; node = node.next) {
            if (equal(element, node.value)) {
                unlink(node);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object element) {
        for (Node<E> node = last; node != null; node = node.previous) {
            if (equal(element, node.value)) {
                unlink(node);
                return true;
            }
        }
        return false;
    }

    @Override
    public E getFirst() {
        if (first == null) throw new NoSuchElementException();
        return first.value;
    }

    @Override
    public E getLast() {
        if (last == null) throw new NoSuchElementException();
        return last.value;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E peekFirst() {
        return first == null ? null : first.value;
    }

    @Override
    public E peekLast() {
        return last == null ? null : last.value;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E pollFirst() {
        return first == null ? null : unlink(first);
    }

    @Override
    public E pollLast() {
        return last == null ? null : unlink(last);
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E removeFirst() {
        if (first == null) throw new NoSuchElementException();
        return unlink(first);
    }

    @Override
    public E removeLast() {
        if (last == null) throw new NoSuchElementException();
        return unlink(last);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public void push(E element) {
        addFirst(element);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean contains(Object value) {
        for (Node<E> node = first; node != null; node = node.next) {
            if (equal(value, node.value)) return true;
        }
        return false;
    }

    @Override
    public void clear() {
        while (first != null) unlink(first);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        for (Object value : c) if (!contains(value)) return false;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean addAll(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        // Снимок нужен в том числе для addAll(this).
        Object[] values = c.toArray();
        for (Object value : values) addLast((E) value);
        return values.length != 0;
    }

    private boolean filter(Collection<?> c, boolean retain) {
        if (c == null) throw new NullPointerException();
        boolean changed = false;
        Node<E> node = first;
        while (node != null) {
            Node<E> next = node.next;
            if (c.contains(node.value) != retain) {
                unlink(node);
                changed = true;
            }
            node = next;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> node = first; node != null; node = node.next) {
            result[i++] = node.value;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
        }
        Object[] result = a;
        int i = 0;
        for (Node<E> node = first; node != null; node = node.next) {
            result[i++] = node.value;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    private Iterator<E> makeIterator(boolean forward) {
        return new Iterator<E>() {
            private Node<E> next = forward ? first : last;
            private Node<E> returned;
            private int expected = modCount;

            private void check() {
                if (expected != modCount) throw new ConcurrentModificationException();
            }

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                check();
                if (next == null) throw new NoSuchElementException();
                returned = next;
                E value = next.value;
                next = forward ? next.next : next.previous;
                return value;
            }

            @Override
            public void remove() {
                check();
                if (returned == null) throw new IllegalStateException();
                unlink(returned);
                returned = null;
                expected = modCount;
            }
        };
    }

    @Override
    public Iterator<E> iterator() {
        return makeIterator(true);
    }

    @Override
    public Iterator<E> descendingIterator() {
        return makeIterator(false);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (Node<E> node = first; node != null; node = node.next) {
            if (node != first) result.append(", ");
            if (node.value == this) result.append("(this Collection)");
            else result.append(node.value);
        }
        return result.append(']').toString();
    }
}
