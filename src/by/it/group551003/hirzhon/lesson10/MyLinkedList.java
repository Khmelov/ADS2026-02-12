package by.it.group551003.hirzhon.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class MyLinkedList<E> implements Deque<E> {

    private static final class Entry<E> {
        E payload;
        Entry<E> prev;
        Entry<E> next;

        Entry(E payload, Entry<E> prev, Entry<E> next) {
            this.payload = payload;
            this.prev = prev;
            this.next = next;
        }
    }

    private Entry<E> front;
    private Entry<E> back;
    private int count;

    private E detach(Entry<E> target) {
        E saved = target.payload;
        Entry<E> before = target.prev;
        Entry<E> after = target.next;

        if (before == null) {
            front = after;
        } else {
            before.next = after;
            target.prev = null;
        }

        if (after == null) {
            back = before;
        } else {
            after.prev = before;
            target.next = null;
        }

        target.payload = null;
        count--;
        return saved;
    }

    private Entry<E> locate(int index) {
        if (index < (count >> 1)) {
            Entry<E> cur = front;
            for (int i = 0; i < index; i++) {
                cur = cur.next;
            }
            return cur;
        } else {
            Entry<E> cur = back;
            for (int i = count - 1; i > index; i--) {
                cur = cur.prev;
            }
            return cur;
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Entry<E> cur = front;
        while (cur != null) {
            sb.append(cur.payload);
            cur = cur.next;
            if (cur != null) sb.append(", ");
        }
        return sb.append(']').toString();
    }

    @Override
    public boolean add(E element) {
        addLast(element);
        return true;
    }

    public E remove(int index) {
        if (index < 0 || index >= count) throw new IndexOutOfBoundsException("Index " + index + ", size " + count);
        return detach(locate(index));
    }

    @Override
    public boolean remove(Object element) {
        Entry<E> cur = front;
        while (cur != null) {
            if (Objects.equals(element, cur.payload)) {
                detach(cur);
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void addFirst(E element) {
        Entry<E> oldFront = front;
        Entry<E> fresh = new Entry<>(element, null, oldFront);
        front = fresh;
        if (oldFront == null) {
            back = fresh;
        } else {
            oldFront.prev = fresh;
        }
        count++;
    }

    @Override
    public void addLast(E element) {
        Entry<E> oldBack = back;
        Entry<E> fresh = new Entry<>(element, oldBack, null);
        back = fresh;
        if (oldBack == null) {
            front = fresh;
        } else {
            oldBack.next = fresh;
        }
        count++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        if (front == null) throw new NoSuchElementException();
        return front.payload;
    }

    @Override
    public E getLast() {
        if (back == null) throw new NoSuchElementException();
        return back.payload;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        return front == null ? null : detach(front);
    }

    @Override
    public E pollLast() {
        return back == null ? null : detach(back);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public boolean offerFirst(E e) {
        addFirst(e);
        return true;
    }

    @Override
    public boolean offerLast(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E removeFirst() {
        if (front == null) throw new NoSuchElementException();
        return detach(front);
    }

    @Override
    public E removeLast() {
        if (back == null) throw new NoSuchElementException();
        return detach(back);
    }

    @Override
    public E peekFirst() {
        return front == null ? null : front.payload;
    }

    @Override
    public E peekLast() {
        return back == null ? null : back.payload;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        return remove(o);
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        Entry<E> cur = back;
        while (cur != null) {
            if (Objects.equals(o, cur.payload)) {
                detach(cur);
                return true;
            }
            cur = cur.prev;
        }
        return false;
    }

    @Override
    public boolean offer(E e) {
        return add(e);
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E item : c) {
            addLast(item);
            modified = true;
        }
        return modified;
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public boolean contains(Object o) {
        for (Entry<E> cur = front; cur != null; cur = cur.next) {
            if (Objects.equals(o, cur.payload)) return true;
        }
        return false;
    }

    @Override
    public void clear() {
        Entry<E> cur = front;
        while (cur != null) {
            Entry<E> nxt = cur.next;
            cur.payload = null;
            cur.prev = null;
            cur.next = null;
            cur = nxt;
        }
        front = null;
        back = null;
        count = 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<E> descendingIterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
