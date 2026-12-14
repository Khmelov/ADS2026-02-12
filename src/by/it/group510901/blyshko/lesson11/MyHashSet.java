package by.it.group510901.blyshko.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;

public class MyHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;

    private static class Node<E> {
        private final E value;
        private Node<E> next;

        private Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private Node<E>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public MyHashSet() {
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

    private boolean valuesEqual(Object first, Object second) {
        return first == null ? second == null : first.equals(second);
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<E>[] expanded = (Node<E>[]) new Node<?>[buckets.length * 2];
        for (Node<E> bucket : buckets) {
            Node<E> node = bucket;
            while (node != null) {
                Node<E> next = node.next;
                int newIndex = index(node.value, expanded.length);
                node.next = expanded[newIndex];
                expanded[newIndex] = node;
                node = next;
            }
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
        int bucketIndex = index(object, buckets.length);
        for (Node<E> node = buckets[bucketIndex]; node != null; node = node.next) {
            if (valuesEqual(object, node.value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean add(E element) {
        if (contains(element)) {
            return false;
        }
        if ((size + 1) * 4 > buckets.length * 3) {
            resize();
        }
        int bucketIndex = index(element, buckets.length);
        buckets[bucketIndex] = new Node<>(element, buckets[bucketIndex]);
        size++;
        return true;
    }

    @Override
    public boolean remove(Object object) {
        int bucketIndex = index(object, buckets.length);
        Node<E> previous = null;
        Node<E> node = buckets[bucketIndex];
        while (node != null) {
            if (valuesEqual(object, node.value)) {
                if (previous == null) {
                    buckets[bucketIndex] = node.next;
                } else {
                    previous.next = node.next;
                }
                size--;
                return true;
            }
            previous = node;
            node = node.next;
        }
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = (Node<E>[]) new Node<?>[DEFAULT_CAPACITY];
        size = 0;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        boolean first = true;
        for (Node<E> bucket : buckets) {
            for (Node<E> node = bucket; node != null; node = node.next) {
                if (!first) {
                    result.append(", ");
                }
                result.append(node.value);
                first = false;
            }
        }
        return result.append(']').toString();
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int bucketIndex;
            private Node<E> next = findNextBucket();

            private Node<E> findNextBucket() {
                while (bucketIndex < buckets.length && buckets[bucketIndex] == null) {
                    bucketIndex++;
                }
                return bucketIndex < buckets.length ? buckets[bucketIndex] : null;
            }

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
                next = next.next;
                if (next == null) {
                    bucketIndex++;
                    next = findNextBucket();
                }
                return value;
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int index = 0;
        for (E element : this) {
            result[index++] = element;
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
        for (E element : this) {
            array[index++] = (T) element;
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
    public boolean retainAll(Collection<?> collection) {
        boolean changed = false;
        Object[] values = toArray();
        for (Object value : values) {
            if (!collection.contains(value) && remove(value)) {
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        boolean changed = false;
        for (Object value : collection) {
            if (remove(value)) {
                changed = true;
            }
        }
        return changed;
    }
}
