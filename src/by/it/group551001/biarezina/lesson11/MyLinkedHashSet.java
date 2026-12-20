package by.it.group551001.biarezina.lesson11;

//    Задание на уровень B
//
//    Создайте class MyLinkedHashSet<E>, который реализует интерфейс Set<E>
//    и работает на основе массива с адресацией по хеш-коду
//    и односвязным списком для элементов с коллизиями
//    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ
//
//    Метод toString() должен выводить элементы в порядке их добавления в коллекцию
//    Формат вывода: скобки (квадратные) и разделитель (запятая с пробелом) должны
//    быть такими же как в методе toString() обычной коллекции
//
//    /////////////////////////////////////////////////////////////////////////
//    //////               Обязательные к реализации методы             ///////
//    /////////////////////////////////////////////////////////////////////////
//
//                toString()
//                size()
//                clear()
//                isEmpty()
//                add(Object)
//                remove(Object)
//                contains(Object)
//
//                containsAll(Collection)
//                addAll(Collection)
//                removeAll(Collection)
//                retainAll(Collection)

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

@SuppressWarnings("all")
public class MyLinkedHashSet<E> implements Set<E> {

    // Внутренний класс узла с двойной адресацией
    private static class Node<E> {
        E data;
        Node<E> next;   // следующий в цепочке коллизий корзины

        Node<E> before; // предыдущий в порядке добавления
        Node<E> after;  // следующий в порядке добавления

        Node(E data, Node<E> next) {
            this.data = data;
            this.next = next;
        }
    }

    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private Node<E>[] table;
    private int size = 0;

    // Указатели на начало и конец порядка добавления
    private Node<E> head;
    private Node<E> tail;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet() {
        table = (Node<E>[]) new Node[DEFAULT_INITIAL_CAPACITY];
    }

    private int getIndex(Object o) {
        if (o == null) {
            return 0;
        }
        return Math.abs(o.hashCode()) % table.length;
    }

    // Добавление узла в конец общего глобального списка хронологии
    private void linkNodeLast(Node<E> node) {
        Node<E> t = tail;
        tail = node;
        if (t == null) {
            head = node;
        } else {
            t.after = node;
            node.before = t;
        }
    }

    // Исключение узла из общего глобального списка хронологии
    private void unlinkNode(Node<E> node) {
        Node<E> b = node.before;
        Node<E> a = node.after;

        if (b == null) {
            head = a;
        } else {
            b.after = a;
            node.before = null;
        }

        if (a == null) {
            tail = b;
        } else {
            a.before = b;
            node.after = null;
        }
    }

    // =========================================================================
    //               Обязательные к реализации методы (Задание B)
    // =========================================================================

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
        for (int i = 0; i < table.length; i++) {
            table[i] = null;
        }
        head = null;
        tail = null;
        size = 0;
    }

    @Override
    public boolean contains(Object o) {
        int index = getIndex(o);
        Node<E> current = table[index];

        while (current != null) {
            if (o == null ? current.data == null : o.equals(current.data)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public boolean add(E e) {
        int index = getIndex(e);
        Node<E> current = table[index];

        while (current != null) {
            if (e == null ? current.data == null : e.equals(current.data)) {
                return false;
            }
            current = current.next;
        }

        // Создаем узел и вставляем в корзину хеш-таблицы
        Node<E> newNode = new Node<>(e, table[index]);
        table[index] = newNode;

        // Связываем узел в глобальный двусвязный список порядка добавления
        linkNodeLast(newNode);

        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = getIndex(o);
        Node<E> current = table[index];
        Node<E> prev = null;

        while (current != null) {
            if (o == null ? current.data == null : o.equals(current.data)) {
                // из цепочки корзины
                if (prev == null) {
                    table[index] = current.next;
                } else {
                    prev.next = current.next;
                }

                // из глобального списка хронологии
                unlinkNode(current);

                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    // Вывод элементов строго в порядке их добавления
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        Node<E> current = head;

        while (current != null) {
            sb.append(current.data);
            if (current.after != null) {
                sb.append(", ");
            }
            current = current.after;
        }

        sb.append("]");
        return sb.toString();
    }

    // =========================================================================
    //   Методы работы с коллекциями (Collection methods)
    // =========================================================================

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object e : c) {
            if (remove(e)) {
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
            Node<E> nextNode = current.after;
            if (!c.contains(current.data)) {
                remove(current.data);
                modified = true;
            }
            current = nextNode;
        }
        return modified;
    }

    // =========================================================================
    //   Заглушки для оставшихся методов интерфейса Set
    // =========================================================================

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
}
