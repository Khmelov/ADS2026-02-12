package by.it.group551002.mazin.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

public class MyLinkedHashSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;

    private Node<E>[] table;
    private int size;

    // Указатели на первый и последний добавленные элементы (порядок вставки)
    private Node<E> head;
    private Node<E> tail;

    private static class Node<E> {
        final E item;
        Node<E> next;   // Следующий узел в корзине (при коллизии)
        Node<E> before; // Предыдущий узел в порядке добавления
        Node<E> after;  // Следующий узел в порядке добавления

        Node(E item, Node<E> next) {
            this.item = item;
            this.next = next;
        }
    }

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_CAPACITY];
        size = 0;
    }

    private int getIndex(Object o, int length) {
        if (o == null) {
            return 0;
        }
        return (o.hashCode() & 0x7FFFFFFF) % length;
    }

    // Привязка нового узла в конец списка порядка вставки
    private void linkNodeLast(Node<E> node) {
        Node<E> last = tail;
        tail = node;
        if (last == null) {
            head = node;
        } else {
            node.before = last;
            last.after = node;
        }
    }

    // Удаление узла из списка порядка вставки
    private void unlinkNode(Node<E> node) {
        Node<E> prev = node.before;
        Node<E> next = node.after;

        if (prev == null) {
            head = next;
        } else {
            prev.after = next;
            node.before = null;
        }

        if (next == null) {
            tail = prev;
        } else {
            next.before = prev;
            node.after = null;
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
    public boolean contains(Object o) {
        int index = getIndex(o, table.length);
        Node<E> current = table[index];

        while (current != null) {
            if (Objects.equals(current.item, o)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        if (contains(e)) {
            return false;
        }

        if (size + 1 > table.length * LOAD_FACTOR) {
            resize();
        }

        int index = getIndex(e, table.length);
        Node<E> newNode = new Node<>(e, table[index]);
        table[index] = newNode;

        // Сохраняем порядок добавления
        linkNodeLast(newNode);
        size++;
        return true;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        int newCapacity = table.length * 2;
        Node<E>[] newTable = (Node<E>[]) new Node[newCapacity];

        // Идем по списку в порядке вставки — ссылки before/after остаются нетронутыми
        Node<E> current = head;
        while (current != null) {
            int newIndex = getIndex(current.item, newCapacity);
            current.next = newTable[newIndex];
            newTable[newIndex] = current;
            current = current.after;
        }
        table = newTable;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o, table.length);
        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (Objects.equals(current.item, o)) {
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }
                // Удаляем узел также из цепочки порядка вставки
                unlinkNode(current);
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    @Override
    public void clear() {
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        Node<E> current = head;
        while (current != null) {
            sb.append(current.item);
            if (current.after != null) {
                sb.append(", ");
            }
            current = current.after;
        }
        sb.append("]");
        return sb.toString();
    }

    // =========================================================================
    // Массовые операции уровня B
    // =========================================================================

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E item : c) {
            if (add(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object item : c) {
            if (remove(item)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Node<E> current = head;

        while (current != null) {
            // Заранее сохраняем ссылку на следующий узел перед возможным удалением
            Node<E> nextNode = current.after;
            if (!c.contains(current.item)) {
                remove(current.item);
                modified = true;
            }
            current = nextNode;
        }
        return modified;
    }

    // =========================================================================

    @Override
    public Iterator<E> iterator() {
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
