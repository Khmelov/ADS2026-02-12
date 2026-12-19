package by.it.a_khmelev.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Arrays;
import java.util.ConcurrentModificationException;

public class ListB<E> implements List<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size;
    private int modCount;

    public ListB() {
        head = null;
        tail = null;
        size = 0;
        modCount = 0;
    }

    private Node<E> nodeAt(int index) {
        Node<E> cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        boolean first = true;
        while (cur != null) {
            if (!first) sb.append(", ");
            sb.append(cur.item);
            first = false;
            cur = cur.next;
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean add(E e) {
        Node<E> newNode = new Node<>(e, null);
        if (tail == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
        modCount++;
        return true;
    }

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        if (index == size) {
            add(element);
            return;
        }
        if (index == 0) {
            head = new Node<>(element, head);
            if (tail == null) tail = head;
        } else {
            Node<E> prev = nodeAt(index - 1);
            prev.next = new Node<>(element, prev.next);
        }
        size++;
        modCount++;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        Node<E> removed;
        if (index == 0) {
            removed = head;
            head = head.next;
            if (head == null) tail = null;
        } else {
            Node<E> prev = nodeAt(index - 1);
            removed = prev.next;
            prev.next = removed.next;
            if (removed == tail) tail = prev;
        }
        size--;
        modCount++;
        return removed.item;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index < 0) return false;
        remove(index);
        return true;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        Node<E> node = nodeAt(index);
        E old = node.item;
        node.item = element;
        return old;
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
    public void clear() {
        head = null;
        tail = null;
        size = 0;
        modCount++;
    }

    @Override
    public int indexOf(Object o) {
        Node<E> cur = head;
        int i = 0;
        while (cur != null) {
            if (o == null ? cur.item == null : o.equals(cur.item)) return i;
            cur = cur.next;
            i++;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        Node<E> cur = head;
        int i = 0, last = -1;
        while (cur != null) {
            if (o == null ? cur.item == null : o.equals(cur.item)) last = i;
            cur = cur.next;
            i++;
        }
        return last;
    }

    @Override
    public E get(int index) {
        checkIndex(index);
        return nodeAt(index).item;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) {
            add(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        checkIndexForAdd(index);
        boolean changed = false;
        for (E e : c) {
            add(index++, e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head, prev = null;
        while (cur != null) {
            if (c.contains(cur.item)) {
                if (prev == null) head = cur.next;
                else prev.next = cur.next;
                if (cur == tail) tail = prev;
                size--;
                changed = true;
                cur = (prev == null) ? head : prev.next;
            } else {
                prev = cur;
                cur = cur.next;
            }
        }
        if (changed) modCount++;
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head, prev = null;
        while (cur != null) {
            if (!c.contains(cur.item)) {
                if (prev == null) head = cur.next;
                else prev.next = cur.next;
                if (cur == tail) tail = prev;
                size--;
                changed = true;
                cur = (prev == null) ? head : prev.next;
            } else {
                prev = cur;
                cur = cur.next;
            }
        }
        if (changed) modCount++;
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        Node<E> cur = head;
        int i = 0;
        while (cur != null) {
            result[i++] = cur.item;
            cur = cur.next;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) Arrays.copyOf(toArray(), size, a.getClass());
            return a;
        }
        Node<E> cur = head;
        int i = 0;
        while (cur != null) {
            a[i++] = (T) cur.item;
            cur = cur.next;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        throw new UnsupportedOperationException("subList not supported");
    }

    @Override
    public ListIterator<E> listIterator() {
        return listIterator(0);
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        checkIndexForAdd(index);
        return new ListItr(index);
    }

    @Override
    public Iterator<E> iterator() {
        return new Itr();
    }

    private class Itr implements Iterator<E> {
        Node<E> next;
        Node<E> lastReturned;
        int nextIndex;
        int expectedModCount = modCount;

        Itr() {
            next = head;
            lastReturned = null;
            nextIndex = 0;
        }

        @Override
        public boolean hasNext() {
            return nextIndex < size;
        }

        @Override
        public E next() {
            checkForComodification();
            if (nextIndex >= size) throw new NoSuchElementException();
            lastReturned = next;
            next = next.next;
            nextIndex++;
            return lastReturned.item;
        }

        @Override
        public void remove() {
            if (lastReturned == null) throw new IllegalStateException();
            checkForComodification();
            ListB.this.remove(--nextIndex);
            lastReturned = null;
            expectedModCount = modCount;
        }

        final void checkForComodification() {
            if (modCount != expectedModCount) throw new ConcurrentModificationException();
        }
    }

    private class ListItr extends Itr implements ListIterator<E> {
        ListItr(int index) {
            super();
            next = head;
            for (int i = 0; i < index; i++) next = next.next;
            nextIndex = index;
        }

        @Override
        public boolean hasPrevious() {
            return nextIndex > 0;
        }

        @Override
        public E previous() {
            checkForComodification();
            if (nextIndex <= 0) throw new NoSuchElementException();
            next = (nextIndex == size) ? tail : nodeAt(nextIndex - 1);
            lastReturned = next;
            nextIndex--;
            return lastReturned.item;
        }

        @Override
        public int nextIndex() {
            return nextIndex;
        }

        @Override
        public int previousIndex() {
            return nextIndex - 1;
        }

        @Override
        public void set(E e) {
            if (lastReturned == null) throw new IllegalStateException();
            checkForComodification();
            lastReturned.item = e;
        }

        @Override
        public void add(E e) {
            checkForComodification();
            if (nextIndex == size) {
                ListB.this.add(e);
                next = null;
            } else if (nextIndex == 0) {
                ListB.this.add(0, e);
                next = head;
            } else {
                ListB.this.add(nextIndex, e);
                next = nodeAt(nextIndex);
            }
            nextIndex++;
            lastReturned = null;
            expectedModCount = modCount;
        }
    }
}