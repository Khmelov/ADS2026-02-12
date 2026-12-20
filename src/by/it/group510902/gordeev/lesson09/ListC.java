package by.it.group510902.gordeev.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    // Doubly linked node
    private static class Node<E> {
        E value;
        Node<E> prev;
        Node<E> next;
        Node(E value, Node<E> prev, Node<E> next) {
            this.value = value;
            this.prev = prev;
            this.next = next;
        }
    }

    private Node<E> head = null;
    private Node<E> tail = null;
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = head;
        while (cur != null) {
            sb.append(cur.value);
            if (cur.next != null) sb.append(", ");
            cur = cur.next;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean add(E e) {
        Node<E> n = new Node<>(e, tail, null);
        if (tail == null) {
            head = tail = n;
        } else {
            tail.next = n;
            tail = n;
        }
        size++;
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        Node<E> n = nodeAt(index);
        unlink(n);
        size--;
        return n.value;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        checkIndexForAdd(index);
        if (index == size) {
            add(element);
            return;
        }
        Node<E> next = nodeAt(index);
        Node<E> prev = next.prev;
        Node<E> n = new Node<>(element, prev, next);
        next.prev = n;
        if (prev == null) head = n;
        else prev.next = n;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        Node<E> cur = head;
        while (cur != null) {
            if (o == null ? cur.value == null : o.equals(cur.value)) {
                unlink(cur);
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        Node<E> n = nodeAt(index);
        E old = n.value;
        n.value = element;
        return old;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        head = tail = null;
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        Node<E> cur = head;
        while (cur != null) {
            if (o == null ? cur.value == null : o.equals(cur.value)) return i;
            cur = cur.next;
            i++;
        }
        return -1;
    }

    @Override
    public E get(int index) {
        checkIndex(index);
        return nodeAt(index).value;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }

    @Override
    public int lastIndexOf(Object o) {
        int i = size - 1;
        Node<E> cur = tail;
        while (cur != null) {
            if (o == null ? cur.value == null : o.equals(cur.value)) return i;
            cur = cur.prev;
            i--;
        }
        return -1;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) return false;
        }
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
        if (c.isEmpty()) return false;
        int i = index;
        for (E e : c) {
            add(i++, e);
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.next;
            if (c.contains(cur.value)) {
                unlink(cur);
                size--;
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Node<E> cur = head;
        while (cur != null) {
            Node<E> next = cur.next;
            if (!c.contains(cur.value)) {
                unlink(cur);
                size--;
                changed = true;
            }
            cur = next;
        }
        return changed;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex)
            throw new IndexOutOfBoundsException();
        ListC<E> sub = new ListC<>();
        Node<E> cur = nodeAt(fromIndex);
        for (int i = fromIndex; i < toIndex; i++) {
            sub.add(cur.value);
            cur = cur.next;
        }
        return sub;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        if (index < 0 || index > size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        return new ListIteratorImpl(index);
    }

    @Override
    public ListIterator<E> listIterator() {
        return listIterator(0);
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            @SuppressWarnings("unchecked")
            T[] result = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
            fillArray(result);
            return result;
        }
        fillArray(a);
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        fillArray(result);
        return result;
    }

    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private Node<E> cur = head;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new java.util.NoSuchElementException();
                E v = cur.value;
                cur = cur.next;
                return v;
            }
        };
    }

    // ---- Helpers ----

    private Node<E> nodeAt(int index) {
        // O(min(index, size-index))
        if (index < size / 2) {
            Node<E> cur = head;
            for (int i = 0; i < index; i++) cur = cur.next;
            return cur;
        } else {
            Node<E> cur = tail;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
            return cur;
        }
    }

    private void unlink(Node<E> n) {
        if (n.prev == null) head = n.next; else n.prev.next = n.next;
        if (n.next == null) tail = n.prev; else n.next.prev = n.prev;
        n.prev = n.next = null; // help GC
    }

    private void fillArray(Object[] target) {
        Node<E> cur = head;
        int i = 0;
        while (cur != null) {
            target[i++] = cur.value;
            cur = cur.next;
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    }

    private void checkIndexForAdd(int index) {
        if (index < 0 || index > size)
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
    }

    // ---- ListIterator ----

    private class ListIteratorImpl implements ListIterator<E> {
        private Node<E> next;
        private Node<E> last;
        private int cursor;

        ListIteratorImpl(int index) {
            this.cursor = index;
            this.next = (index == size) ? null : nodeAt(index);
        }

        @Override public boolean hasNext() { return next != null; }

        @Override public E next() {
            if (next == null) throw new java.util.NoSuchElementException();
            last = next;
            next = next.next;
            cursor++;
            return last.value;
        }

        @Override public boolean hasPrevious() { return cursor > 0; }

        @Override public E previous() {
            if (!hasPrevious()) throw new java.util.NoSuchElementException();
            next = (next == null) ? tail : next.prev;
            last = next;
            cursor--;
            return next.value;
        }

        @Override public int nextIndex() { return cursor; }
        @Override public int previousIndex() { return cursor - 1; }

        @Override public void remove() {
            if (last == null) throw new IllegalStateException();
            unlink(last);
            size--;
            if (last == next) {
                next = last.next;
            } else {
                cursor--;
            }
            last = null;
        }

        @Override public void set(E e) {
            if (last == null) throw new IllegalStateException();
            last.value = e;
        }

        @Override public void add(E e) {
            if (next == null) {
                Node<E> n = new Node<>(e, tail, null);
                if (tail == null) head = tail = n; else { tail.next = n; tail = n; }
            } else {
                Node<E> prev = next.prev;
                Node<E> n = new Node<>(e, prev, next);
                next.prev = n;
                if (prev == null) head = n; else prev.next = n;
            }
            size++;
            last = null;
            cursor++;
        }
    }
}