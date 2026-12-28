package by.it.group510901.blyshko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private static class Node<E> {
        private final E value;
        private Node<E> bucketNext;
        private Node<E> orderPrevious;
        private Node<E> orderNext;

        private Node(E value) {
            this.value = value;
        }
    }

    private Node<E>[] buckets;
    private Node<E> first;
    private Node<E> last;
    private int size;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        buckets = (Node<E>[]) new Node<?>[DEFAULT_CAPACITY];
    }

    private int index(Object value, int length) {
        if (value == null) {
            return 0;
        }
        int hash = value.hashCode();
        hash ^= hash >>> 16;
        return (hash & 0x7fffffff) % length;
    }

    private boolean valuesEqual(Object firstValue, Object secondValue) {
        return firstValue == null ? secondValue == null : firstValue.equals(secondValue);
    }

    private Node<E> findNode(Object object) {
        int bucketIndex = index(object, buckets.length);
        for (Node<E> node = buckets[bucketIndex]; node != null; node = node.bucketNext) {
            if (valuesEqual(object, node.value)) {
                return node;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] expanded = (Node<E>[]) new Node<?>[buckets.length * 2];
        for (Node<E> node = first; node != null; node = node.orderNext) {
            int bucketIndex = index(node.value, expanded.length);
            node.bucketNext = expanded[bucketIndex];
            expanded[bucketIndex] = node;
        }
        buckets = expanded;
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
    public boolean contains(Object object) {
        return findNode(object) != null;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) {
            return false;
        }
        if ((size + 1) * 4 > buckets.length * 3) {
            resize();
        }

        Node<E> node = new Node<>(element);
        int bucketIndex = index(element, buckets.length);
        node.bucketNext = buckets[bucketIndex];
        buckets[bucketIndex] = node;

        node.orderPrevious = last;
        if (last == null) {
            first = node;
        } else {
            last.orderNext = node;
        }
        last = node;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object object) {
        int bucketIndex = index(object, buckets.length);
        Node<E> previousInBucket = null;
        Node<E> node = buckets[bucketIndex];
        while (node != null && !valuesEqual(object, node.value)) {
            previousInBucket = node;
            node = node.bucketNext;
        }
        if (node == null) {
            return false;
        }

        if (previousInBucket == null) {
            buckets[bucketIndex] = node.bucketNext;
        } else {
            previousInBucket.bucketNext = node.bucketNext;
        }

        if (node.orderPrevious == null) {
            first = node.orderNext;
        } else {
            node.orderPrevious.orderNext = node.orderNext;
        }
        if (node.orderNext == null) {
            last = node.orderPrevious;
        } else {
            node.orderNext.orderPrevious = node.orderPrevious;
        }

        size--;
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = (Node<E>[]) new Node<?>[DEFAULT_CAPACITY];
        first = null;
        last = null;
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        for (Node<E> node = first; node != null; node = node.orderNext) {
            if (node != first) {
                result.append(", ");
            }
            result.append(node.value);
        }
        return result.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> next = first;

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public E next() {
                if (next == null) {
                    throw new NoSuchElementException();
                }
                E value = next.value;
                next = next.orderNext;
                return value;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int index = 0;
        for (Node<E> node = first; node != null; node = node.orderNext) {
            result[index++] = node.value;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] array) {
        if (array.length < size) {
            array = (T[]) java.lang.reflect.Array.newInstance(
                    array.getClass().getComponentType(), size);
        }
        int index = 0;
        for (Node<E> node = first; node != null; node = node.orderNext) {
            array[index++] = (T) node.value;
        }
        if (array.length > size) {
            array[size] = null;
        }
        return array;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        for (Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        boolean changed = false;
        for (E element : collection) {
            if (add(element)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        Node<E> node = first;
        while (node != null) {
            Node<E> next = node.orderNext;
            if (collection.contains(node.value)) {
                remove(node.value);
                changed = true;
            }
            node = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        boolean changed = false;
        Node<E> node = first;
        while (node != null) {
            Node<E> next = node.orderNext;
            if (!collection.contains(node.value)) {
                remove(node.value);
                changed = true;
            }
            node = next;
        }
        return changed;
    }
}
