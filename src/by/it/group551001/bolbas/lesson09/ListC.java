package by.it.group551001.bolbas.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public class ListC<E> implements List<E> {

    // Узел списка
    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> prev;

        Node(E value) {
            this.value = value;
        }
    }

    // Сторожевой (sentinel) узел. Его value всегда null.
    // head = sentinel.next, tail = sentinel.prev
    private final Node<E> sentinel;
    private int size;

    public ListC() {
        sentinel = new Node<>(null);
        sentinel.next = sentinel;
        sentinel.prev = sentinel;
        size = 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            sb.append(cur.value);
            if (cur.next != sentinel) sb.append(", ");
            cur = cur.next;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean add(E e) {
        // Вставка перед sentinel = в хвост
        addBefore(sentinel, e);
        return true;
    }

    @Override
    public E remove(int index) {
        checkIndex(index);
        Node<E> node = nodeAt(index);
        E old = node.value;
        unlink(node);
        return old;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        // Вставляем перед узлом, стоящим на позиции index
        Node<E> successor = (index == size) ? sentinel : nodeAt(index);
        addBefore(successor, element);
    }

    @Override
    public boolean remove(Object o) {
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            if (o == null ? cur.value == null : o.equals(cur.value)) {
                unlink(cur);
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    @Override
    public E set(int index, E element) {
        checkIndex(index);
        Node<E> node = nodeAt(index);
        E old = node.value;
        node.value = element;
        return old;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            Node<E> next = cur.next;
            cur.value = null;
            cur.next = null;
            cur.prev = null;
            cur = next;
        }
        sentinel.next = sentinel;
        sentinel.prev = sentinel;
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        int index = 0;
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            if (o == null ? cur.value == null : o.equals(cur.value)) {
                return index;
            }
            cur = cur.next;
            index++;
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
        int index = size - 1;
        Node<E> cur = sentinel.prev;
        while (cur != sentinel) {
            if (o == null ? cur.value == null : o.equals(cur.value)) {
                return index;
            }
            cur = cur.prev;
            index--;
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
        if (c.isEmpty()) return false;
        for (E e : c) {
            add(e);
        }
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        if (c.isEmpty()) return false;
        int i = index;
        for (E e : c) {
            add(i++, e);
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            Node<E> next = cur.next;
            if (c.contains(cur.value)) {
                unlink(cur);
                modified = true;
            }
            cur = next;
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> cur = sentinel.next;
        while (cur != sentinel) {
            Node<E> next = cur.next;
            if (!c.contains(cur.value)) {
                unlink(cur);
                modified = true;
            }
            cur = next;
        }
        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex) {
            throw new IndexOutOfBoundsException();
        }
        ListC<E> sub = new ListC<>();
        Node<E> cur = (fromIndex == size) ? sentinel : nodeAt(fromIndex);
        for (int i = fromIndex; i < toIndex; i++) {
            sub.add(cur.value);
            cur = cur.next;
        }
        return sub;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return new ListCIterator(index);
    }

    @Override
    public ListIterator<E> listIterator() {
        return new ListCIterator(0);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            T[] result = (T[]) java.lang.reflect.Array.newInstance(
                    a.getClass().getComponentType(), size);
            fillArray(result);
            return result;
        }
        fillArray(a);
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        fillArray(result);
        return result;
    }

    @Override
    public Iterator<E> iterator() {
        return new ListCIterator(0);
    }

    // ==== Вспомогательные методы ====

    // Вставить новый узел со значением e перед узлом successor
    private void addBefore(Node<E> successor, E e) {
        Node<E> newNode = new Node<>(e);
        Node<E> predecessor = successor.prev;
        newNode.next = successor;
        newNode.prev = predecessor;
        predecessor.next = newNode;
        successor.prev = newNode;
        size++;
    }

    // Отсоединить узел от списка
    private void unlink(Node<E> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.value = null;
        node.next = null;
        node.prev = null;
        size--;
    }

    // Получить узел по индексу; идём с ближнего конца
    private Node<E> nodeAt(int index) {
        if (index < (size >> 1)) {
            Node<E> cur = sentinel.next;
            for (int i = 0; i < index; i++) cur = cur.next;
            return cur;
        } else {
            Node<E> cur = sentinel.prev;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
            return cur;
        }
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void fillArray(Object[] arr) {
        Node<E> cur = sentinel.next;
        int i = 0;
        while (cur != sentinel) {
            arr[i++] = cur.value;
            cur = cur.next;
        }
    }

    // ==== Внутренний класс итератора ====

    private class ListCIterator implements ListIterator<E> {
        private Node<E> nextNode;       // узел, который вернёт next()
        private Node<E> lastReturned;   // последний возвращённый узел
        private int nextIndex;

        ListCIterator(int index) {
            nextNode = (index == size) ? sentinel : nodeAt(index);
            nextIndex = index;
        }

        @Override
        public boolean hasNext() {
            return nextNode != sentinel;
        }

        @Override
        public E next() {
            if (nextNode == sentinel) {
                throw new NoSuchElementException();
            }
            lastReturned = nextNode;
            nextNode = nextNode.next;
            nextIndex++;
            return lastReturned.value;
        }

        @Override
        public boolean hasPrevious() {
            return nextNode.prev != sentinel || nextNode != sentinel.next;
        }

        @Override
        public E previous() {
            if (nextNode.prev == sentinel && nextNode == sentinel.next) {
                // список пуст или курсор в самом начале
                // Проверяем: если nextNode == sentinel, но список не пуст, то
                // предыдущий узел существует.
            }
            // Упрощённая проверка:
            if (!hasPreviousInternal()) {
                throw new NoSuchElementException();
            }
            nextNode = nextNode.prev;
            lastReturned = nextNode;
            nextIndex--;
            return lastReturned.value;
        }

        private boolean hasPreviousInternal() {
            if (size == 0) return false;
            // Есть предыдущий, если nextNode не является первым элементом
            return nextNode != sentinel.next;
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
        public void remove() {
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            if (lastReturned == nextNode) {
                // previous() только что вернул lastReturned
                nextNode = lastReturned.next;
            } else {
                nextIndex--;
            }
            unlink(lastReturned);
            lastReturned = null;
        }

        @Override
        public void set(E e) {
            if (lastReturned == null) {
                throw new IllegalStateException();
            }
            lastReturned.value = e;
        }

        @Override
        public void add(E e) {
            addBefore(nextNode, e);
            nextIndex++;
            lastReturned = null;
        }
    }
}