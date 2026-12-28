package by.it.group510901.dremluk.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    private Object[] elements = new Object[10];

    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) {                // ничего нет
            return "[]";
        }

        String result = "[";
        for (int i = 0; i < size; i++) {
            result += elements[i];
            if (i < size - 1) {
                result += ", ";
            }
        }
        return result + "]";
    }

    // Положить вещь в конец
    @Override
    public boolean add(E e) {
        if (size == elements.length) {
            int newCapacity = elements.length == 0 ? 10 : elements.length * 2;
            Object[] newElements = new Object[newCapacity];

            for (int i = 0; i < size; i++) {
                newElements[i] = elements[i];
            }

            elements = newElements;     // дальше работаем с новым рядом
        }

        elements[size] = e;             // кладём в первую свободную коробку
        size++;

        return true;
    }

    // Удалить вещь по номеру коробки, вернуть её
    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        E oldValue = (E) elements[index];       // запомнили вещь
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];      // сдвигаем всех правее на шаг влево
        }
        size--;                                 // вещей на 1 меньше
        elements[size] = null;                  // последнюю коробку чистим (там дубль)
        return oldValue;                        // отдаём удалённую вещь
    }

    // Сколько вещей в списке
    @Override
    public int size() {
        return this.size;
    }

    // Вставить вещь в середину, на место index (остальные сдвинутся впр)
    @Override
    public void add(int index, E element) {
        Object[] newElements = new Object[elements.length + 1]; // новый ряд на 1 длиннее

        int ptr1 = 0; //  в новом ряду
        int ptr2 = 0; //  в старом ряду

        while (ptr1 < newElements.length || ptr2 < elements.length) {
            if (ptr1 == index) {
                newElements[ptr1] = element;       // дошли до места — кладём новую вещь
                ptr1++;                            // двигаем только палец в новом ряду
            } else {
                newElements[ptr1] = elements[ptr2]; // переносим старую вещь
                ptr1++;                             // двигаем оба
                ptr2++;
            }
        }
        elements = newElements;         // работаем с новым рядом
        size++;                         // вещей на 1 больше
    }

    // Найти вещь o и удалить (только первую такую)
    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++) {
            // "это та вещь?"
            if ((o == null && elements[i] == null) || (o != null && o.equals(elements[i]))) {

                for (int j = i; j < size - 1; j++) {
                    elements[j] = elements[j + 1]; // сдвигаем хвост влево
                }

                size--;
                elements[size] = null;  // чистим последнюю коробку
                return true;            // нашли и удалили
            }
        }

        return false;                   // такой вещи нет
    }

    // Заменить вещь в коробке index, вернуть старую
    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        E oldValue = (E) elements[index]; // запомнили старую
        elements[index] = element;        // положили новую
        return oldValue;
    }

    // Пустой ли список?
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    // Выкинуть всё
    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;         // чистим каждую занятую коробку
        }
        size = 0;                       // счётчик на ноль
    }

    // В какой коробке лежит o? Ищем с начала. Нет — вернём -1
    @Override
    public int indexOf(Object o) {
        for (int i = 0; i < size; i++) {
            if ((o == null && elements[i] == null) || (o != null && o.equals(elements[i]))) {
                return i;               // нашли — отдаём номер
            }
        }
        return -1;                      // -1 значит "нету"
    }

    // Посмотреть, что лежит в коробке index
    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        return (E) elements[index];
    }

    // Есть ли o в списке? (если indexOf нашёл номер — значит есть)
    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    // То же, что indexOf, но ищем с конца
    @Override
    public int lastIndexOf(Object o) {
        for (int i = size - 1; i >= 0; i--) {   // идём задом наперёд
            if ((o == null && elements[i] == null) || (o != null && o.equals(elements[i]))) {
                return i;
            }
        }
        return -1;
    }

    // ============ НОВОЕ в ListC: работа сразу с кучей вещей (коллекцией c) ============

    // Есть ли у нас ВСЕ вещи из c?
    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) {            // берём каждую вещь из c
            if (!contains(e)) {         // хоть одной нет у нас —
                return false;           // сразу "нет"
            }
        }
        return true;                    // все нашлись
    }

    // Положить в конец все вещи из c
    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;       // "список поменялся?" пока нет
        for (E e : c) {                 // каждую вещь из c
            if (add(e)) {               // кладём в конец
                modified = true;        // да, поменялся
            }
        }
        return modified;
    }

    // Вставить все вещи из c, начиная с места index
    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (c.isEmpty()) {              // нечего вставлять
            return false;
        }

        for (E element : c) {
            add(index, element);        // вставляем вещь
            index++;                    // следующую — правее, чтобы порядок не перевернулся
        }

        return true;
    }

    // Удалить у нас ВСЕ вещи, которые есть в c (все копии!)
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;

        for (Object element : c) {          // каждую вещь из c
            while (this.remove(element)) {  // удаляем, пока она у нас ещё находится
                modified = true;
            }
        }

        return modified;
    }

    // Оставить у нас ТОЛЬКО те вещи, что есть в c, остальное выкинуть
    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;

        // идём С КОНЦА: при удалении вещи сдвигаются влево,
        // и с начала мы бы пропускали соседа
        for (int i = this.size() - 1; i >= 0; i--) {
            Object element = this.get(i);   // смотрим вещь

            if (!c.contains(element)) {     // в c её нет —
                this.remove(i);             // выкидываем
                modified = true;
            }
        }

        return modified;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    // Ниже — пустышки. Ничего не делают, нужны только чтобы Java скомпилировала класс

    @Override
    public List<E> subList(int fromIndex, int toIndex) {   // кусок списка — не сделано
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {       // не сделано
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {                // не сделано
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {                        // не сделано
        return null;
    }

    @Override
    public Object[] toArray() {                            // не сделано
        return new Object[0];
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    // Нужен для цикла for (x : list) — не сделано, поэтому list.addAll(list) упадёт
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}