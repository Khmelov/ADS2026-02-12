package by.it.group551003.sysoev.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.lang.reflect.Array;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E data;
        Node<E> prev;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size;

    public MyLinkedList() {
        first = null;
        last = null;
        size = 0;
    }

    private void linkFirst(E element) {
        Node<E> node = new Node<>(element);
        Node<E> oldFirst = first;
        node.next = oldFirst;
        first = node;

        if (oldFirst == null) {
            last = node;
        } else {
            oldFirst.prev = node;
        }
        size++;
    }

    private void linkLast(E element) {
        Node<E> node = new Node<>(element);
        Node<E> oldLast = last;
        node.prev = oldLast;
        last = node;

        if (oldLast == null) {
            first = node;
        } else {
            oldLast.next = node;
        }
        size++;
    }

    private E unlink(Node<E> node) {
        Node<E> previous = node.prev;
        Node<E> next = node.next;
        E item = node.data;

        if (previous == null) {
            first = next;
        } else {
            previous.next = next;
            node.prev = null;
        }

        if (next == null) {
            last = previous;
        } else {
            next.prev = previous;
            node.next = null;
        }

        node.data = null;
        size--;
        return item;
    }

    private Node<E> nodeAt(int index) {
        checkIndex(index);

        if (index < size / 2) {
            Node<E> current = first;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current;
        }

        Node<E> current = last;
        for (int i = size - 1; i > index; i--) {
            current = current.prev;
        }
        return current;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Индекс: " + index + ", размер: " + size
            );
        }
    }

    @Override
    public void addFirst(E element) {
        linkFirst(element);
    }

    @Override
    public void addLast(E element) {
        linkLast(element);
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    public E remove(int index) {
        return unlink(nodeAt(index));
    }

    @Override
    public boolean remove(Object element) {
        Node<E> current = first;

        while (current != null) {
            if (element == null ? current.data == null : element.equals(current.data)) {
                unlink(current);
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (first == null) {
            throw new NoSuchElementException("Список пуст");
        }
        return first.data;
    }

    @Override
    public E getLast() {
        if (last == null) {
            throw new NoSuchElementException("Список пуст");
        }
        return last.data;
    }

    @Override
    public E poll() {
        return pollFirst();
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
    public boolean offerFirst(E element) {
        addFirst(element);
        return true;
    }

    @Override
    public boolean offerLast(E element) {
        addLast(element);
        return true;
    }

    @Override
    public boolean offer(E element) {
        return offerLast(element);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E removeFirst() {
        if (first == null) {
            throw new NoSuchElementException("Список пуст");
        }
        return unlink(first);
    }

    @Override
    public E removeLast() {
        if (last == null) {
            throw new NoSuchElementException("Список пуст");
        }
        return unlink(last);
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public E peekFirst() {
        return first == null ? null : first.data;
    }

    @Override
    public E peekLast() {
        return last == null ? null : last.data;
    }

    @Override
    public boolean removeFirstOccurrence(Object element) {
        return remove(element);
    }

    @Override
    public boolean removeLastOccurrence(Object element) {
        Node<E> current = last;

        while (current != null) {
            if (element == null  ? current.data == null : element.equals(current.data)) {
                unlink(current);
                return true;
            }
            current = current.prev;
        }
        return false;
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
    public boolean contains(Object element) {
        for (Node<E> current = first; current != null;
             current = current.next) {
            if (element == null ? current.data == null : element.equals(current.data)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        Node<E> current = first;

        while (current != null) {
            Node<E> next = current.next;
            current.data = null;
            current.prev = null;
            current.next = null;
            current = next;
        }

        first = null;
        last = null;
        size = 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = first;
            private Node<E> lastReturned = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null) {
                    throw new NoSuchElementException();
                }

                lastReturned = nextNode;
                nextNode = nextNode.next;
                return lastReturned.data;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }

                unlink(lastReturned);
                lastReturned = null;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        return new Iterator<E>() {
            private Node<E> nextNode = last;
            private Node<E> lastReturned = null;

            @Override
            public boolean hasNext() {
                return nextNode != null;
            }

            @Override
            public E next() {
                if (nextNode == null) {
                    throw new NoSuchElementException();
                }

                lastReturned = nextNode;
                nextNode = nextNode.prev;
                return lastReturned.data;
            }

            @Override
            public void remove() {
                if (lastReturned == null) {
                    throw new IllegalStateException();
                }

                unlink(lastReturned);
                lastReturned = null;
            }
        };
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        if (collection == null) {
            throw new NullPointerException();
        }

        boolean changed = false;
        for (E element : collection) {
            addLast(element);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        if (collection == null) {
            throw new NullPointerException();
        }

        for (Object element : collection) {
            if (!contains(element)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> collection) {
        if (collection == null) {
            throw new NullPointerException();
        }

        boolean changed = false;
        Node<E> current = first;

        while (current != null) {
            Node<E> next = current.next;
            if (collection.contains(current.data)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> collection) {
        if (collection == null) {
            throw new NullPointerException();
        }

        boolean changed = false;
        Node<E> current = first;

        while (current != null) {
            Node<E> next = current.next;
            if (!collection.contains(current.data)) {
                unlink(current);
                changed = true;
            }
            current = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int index = 0;

        for (Node<E> current = first; current != null;
             current = current.next) {
            result[index++] = current.data;
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] array) {
        if (array == null) {
            throw new NullPointerException();
        }

        T[] result = array;

        if (array.length < size) {
            result = (T[]) Array.newInstance(
                    array.getClass().getComponentType(), size
            );
        }

        int index = 0;
        for (Node<E> current = first; current != null;
             current = current.next) {
            result[index++] = (T) current.data;
        }

        if (result.length > size) {
            result[size] = null;
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("[");
        Node<E> current = first;

        while (current != null) {
            result.append(current.data);
            current = current.next;

            if (current != null) {
                result.append(", ");
            }
        }

        result.append("]");
        return result.toString();
    }

    public static void main(String[] args) {
        MyLinkedList<Integer> list = new MyLinkedList<>();

        list.add(10);
        list.addLast(20);
        list.addFirst(5);

        System.out.println("Список: " + list);
        System.out.println("Первый элемент: " + list.getFirst());
        System.out.println("Последний элемент: " + list.getLast());
        System.out.println("Размер: " + list.size());

        System.out.println("Удалён элемент с индексом 1: " + list.remove(1));
        list.remove(Integer.valueOf(5));

        System.out.println("После удаления: " + list);
        System.out.println("poll(): " + list.poll());
        System.out.println("После poll(): " + list);
    }
}