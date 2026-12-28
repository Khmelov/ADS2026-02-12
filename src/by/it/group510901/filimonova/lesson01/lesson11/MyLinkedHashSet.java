package by.it.group510901.filimonova.lesson01.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> { //в порядке добавления
    private static class Node<E> {
        E value;
        Node<E> next;
        Node<E> previous; //предыдущий в порядке добавления (влево)
        Node<E> after; //след в порядке добавления (вправо)

        Node(E value) {
            this.value = value;
        }
    }

    // next связывает элементы одной корзины, previous и after хранят порядок добавления.
    @SuppressWarnings("unchecked")
    private Node<E>[] table = (Node<E>[]) new Node<?>[16];
    private Node<E> first;
    private Node<E> last;
    private int size;

    private int index(Object value) {
        int hash = value == null ? 0 : value.hashCode();
        int result = hash % table.length;
        if (result < 0) {
            result += table.length;
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        table = (Node<E>[]) new Node<?>[table.length * 2];
        Node<E> node = first; //перестроение цепочки корзины
        while (node != null) {
            int index = index(node.value);
            node.next = table[index];
            table[index] = node;
            node = node.after;
        }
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
    public boolean contains(Object value) { //ищет значение в цепочке нузжной корзины (если есть)
        Node<E> node = table[index(value)];
        while (node != null) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                return true;
            }
            node = node.next;
        }
        return false;
    }

    @Override
    public boolean add(E value) { //в началоцкпочки корзины и в конец общего списка
        if (contains(value)) {
            return false;
        }
        if (size == table.length) {
            resize();
        }
        int index = index(value);
        Node<E> node = new Node<>(value);
        node.next = table[index];
        table[index] = node;
        node.previous = last;
        if (last == null) {
            first = node;
        } else {
            last.after = node;
        }
        last = node;
        size++;
        return true;
    }

    @Override
    public boolean remove(Object value) {
        int index = index(value);
        Node<E> node = table[index];
        Node<E> previous = null;
        while (node != null) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                if (previous == null) {
                    table[index] = node.next;
                } else {
                    previous.next = node.next;
                }
                if (node.previous == null) {
                    first = node.after;
                } else {
                    node.previous.after = node.after;
                }
                if (node.after == null) {
                    last = node.previous;
                } else {
                    node.after.previous = node.previous;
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
        String result = "[";
        Node<E> node = first;
        while (node != null) {
            if (node != first) {
                result += ", ";
            }
            result += node.value;
            node = node.after;
        }
        return result + "]";
    }

    @Override
    public boolean containsAll(Collection<?> collection) {
        if (collection == this) {
            return true;
        }
        for (Object value : collection) {
            if (!contains(value)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> collection) {
        if (collection == this) {
            return false;
        }
        boolean changed = false;
        for (E value : collection) {
            if (add(value)) {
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
            Node<E> next = node.after;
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
            Node<E> next = node.after;
            if (!collection.contains(node.value)) {
                remove(node.value);
                changed = true;
            }
            node = next;
        }
        return changed;
    }

    // Эти методы интерфейса Set не входят в задание.
    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] array) {
        throw new UnsupportedOperationException();
    }
}
