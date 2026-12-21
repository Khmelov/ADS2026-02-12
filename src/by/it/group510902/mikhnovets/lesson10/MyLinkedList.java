package by.it.group510902.mikhnovets.lesson10;

import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;

@SuppressWarnings("unchecked")
public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E> {
        E item;
        Node<E> prev;
        Node<E> next;

        Node(E item) {
            this.item = item;
        }
    }

    private Node<E> head;
    private Node<E> tail;
    private int size = 0;

    private void checkNotEmpty() {
        if (size == 0) throw new RuntimeException("NoSuchElement");
    }

    private E unlink(Node<E> n) {
        //удалить узел списка
        Node<E> p = n.prev;
        Node<E> nx = n.next;
        if (p == null) head = nx; else p.next = nx;
        if (nx == null) tail = p; else nx.prev = p;
        E item = n.item;
        n.item = null;
        n.prev = null;
        n.next = null;
        size--;
        return item;
        //переменная н исчезает из области видимости
    }

    private Node<E> node(int index) {
        //поиск узла по индексу
        if (index < size / 2) {
            Node<E> n = head;
            for (int i = 0; i < index; i++) n = n.next;
            return n;
        } else {
            Node<E> n = tail;
            for (int i = size - 1; i > index; i--) n = n.prev;
            return n;
        }
    }

    private static boolean eq(Object o, Object item) {
        //сравнение
        return o == null ? item == null : o.equals(item);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<E> n = head; n != null; n = n.next) {
            sb.append(n.item);
            if (n.next != null) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public boolean add(E e) {
        addLast(e);
        return true;
    }

    // remove(int) нет в Deque, но он нужен тесту (как в LinkedList)
    public E remove(int index) {
        if (index < 0 || index >= size) throw new RuntimeException("IndexOutOfBounds");
        return unlink(node(index));
    }

    @Override
    public boolean remove(Object o) {
        return removeFirstOccurrence(o);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void addFirst(E e) {
        Node<E> n = new Node<>(e);
        n.next = head;
        if (head != null) head.prev = n; else tail = n;
        head = n;
        size++;
    }

    @Override
    public void addLast(E e) {
        Node<E> n = new Node<>(e);
        n.prev = tail;
        if (tail != null) tail.next = n; else head = n;
        tail = n;
        size++;
    }

    @Override
    public E element() {
        return getFirst();
    }

    @Override
    public E getFirst() {
        checkNotEmpty();
        return head.item;
    }

    @Override
    public E getLast() {
        checkNotEmpty();
        return tail.item;
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        //удалить
        return size == 0 ? null : unlink(head);
    }

    @Override
    public E pollLast() {
        return size == 0 ? null : unlink(tail);
    }

    /////////////////////////////////////////////////////////////////////////
    //////        Остальные методы интерфейса Deque / Collection      ///////
    /////////////////////////////////////////////////////////////////////////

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
        checkNotEmpty();
        return unlink(head);
    }

    @Override
    public E removeLast() {
        checkNotEmpty();
        return unlink(tail);
    }

    @Override
    public E peekFirst() {
        return size == 0 ? null : head.item;
    }

    @Override
    public E peekLast() {
        return size == 0 ? null : tail.item;
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        for (Node<E> n = head; n != null; n = n.next) {
            if (eq(o, n.item)) {
                unlink(n);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        for (Node<E> n = tail; n != null; n = n.prev) {
            if (eq(o, n.item)) {
                unlink(n);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean offer(E e) {
        addLast(e);
        return true;
    }

    @Override
    public E remove() {
        return removeFirst();
    }

    @Override
    public E peek() {
        //см первый
        return peekFirst();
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
        for (Node<E> n = head; n != null; n = n.next) {
            if (eq(o, n.item)) return true;
        }
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        while (size > 0) {
            unlink(head);
        }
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
            addLast(e);
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return bulkRemove(c, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        //оставить что есть в с
        return bulkRemove(c, false);
    }

    private boolean bulkRemove(Collection<?> c, boolean removeIfContained) {
        boolean changed = false;
        Node<E> n = head;
        while (n != null) {
            Node<E> next = n.next;
            if (c.contains(n.item) == removeIfContained) {
                unlink(n);
                changed = true;
            }
            n = next;
        }
        return changed;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Node<E> n = head; n != null; n = n.next) {
            result[i++] = n.item;
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        //типизированный массив
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        int i = 0;
        for (Node<E> n = head; n != null; n = n.next) {
            a[i++] = (T) n.item;
        }
        if (a.length > size) a[size] = null;
        return a;
    }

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
                if (cur == null) throw new RuntimeException("NoSuchElement");
                E item = cur.item;
                cur = cur.next;
                return item;
            }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        //просто с хвоста
        return new Iterator<E>() {
            private Node<E> cur = tail;

            @Override
            public boolean hasNext() {
                return cur != null;
            }

            @Override
            public E next() {
                if (cur == null) throw new RuntimeException("NoSuchElement");
                E item = cur.item;
                cur = cur.prev;
                return item;
            }
        };
    }
}