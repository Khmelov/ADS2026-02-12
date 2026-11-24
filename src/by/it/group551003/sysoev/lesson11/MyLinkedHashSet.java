package by.it.group551003.sysoev.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private Node<E>[] table;
    private int size;

    private Node<E> first;
    private Node<E> last;

    private static class Node<E> {
        E value;

        Node<E> bucketNext;
        Node<E> orderPrev;
        Node<E> orderNext;

        Node(E value) {
            this.value = value;
        }
    }

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    private int hash(Object element) {
        return element == null ? 0 : (element.hashCode() & 0x7fffffff) % table.length;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object element) {
        int index = hash(element);
        Node<E> current = table[index];

        while (current != null) {
            if (element == null ? current.value == null : element.equals(current.value)) {
                return true;
            }

            current = current.bucketNext;
        }

        return false;
    }

    @Override
    public boolean add(E element) {
        int index = hash(element);
        Node<E> current = table[index];

        while (current != null) {
            if (element == null ? current.value == null : element.equals(current.value)) {
                return false;
            }

            current = current.bucketNext;
        }

        Node<E> node = new Node<>(element);

        node.bucketNext = table[index];
        table[index] = node;

        if (last == null) {
            first = last = node;
        } else {
            last.orderNext = node;
            node.orderPrev = last;
            last = node;
        }

        size++;
        return true;
    }

    @Override
    public boolean remove(Object element) {
        int index = hash(element);
        Node<E> current = table[index];
        Node<E> previous = null;

        while (current != null) {
            boolean equal = element == null ? current.value == null : element.equals(current.value);

            if (equal) {
                if (previous == null) {
                    table[index] = current.bucketNext;
                } else {
                    previous.bucketNext = current.bucketNext;
                }

                if (current.orderPrev == null) {
                    first = current.orderNext;
                } else {
                    current.orderPrev.orderNext = current.orderNext;
                }

                if (current.orderNext == null) {
                    last = current.orderPrev;
                } else {
                    current.orderNext.orderPrev = current.orderPrev;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.bucketNext;
        }

        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }

        first = null;
        last = null;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        Node<E> current = first;

        while (current != null) {
            result.append(current.value);

            if (current.orderNext != null) {
                result.append(", ");
            }

            current = current.orderNext;
        }

        return result.append("]").toString();
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object element : c) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;

        for (E element : c) {
            if (add(element)) {
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> iterator = iterator();

        while (iterator.hasNext()) {
            if (c.contains(iterator.next())) {
                iterator.remove();
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> iterator = iterator();

        while (iterator.hasNext()) {
            if (!c.contains(iterator.next())) {
                iterator.remove();
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> current = first;
            private Node<E> previous;
            private Node<E> lastReturned;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public E next() {
                if (current == null) {
                    throw new java.util.NoSuchElementException();
                }

                lastReturned = current;
                previous = current;
                current = current.orderNext;

                return lastReturned.value;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }

                MyLinkedHashSet.this.remove(lastReturned.value);
                lastReturned = null;
            }
        };
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return a;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}