package by.it.group510901.dremluk.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListA<E> implements List<E> {

    private Object[] elements = new Object[10];

    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (size == 0) {                 // ничего нет
            return "[]";
        }

        String result = "[";
        for (int i = 0; i < size; i++) {
            result += elements[i];
            if (i < size - 1) {
                result += ", ";
            }
        }
        return result + "]";             // закрываем скобку
    }

    // Положить вещь в конец
    @Override
    public boolean add(E e) {
        if (size == elements.length) {   // все коробки заняты?
            Object[] newElements = new Object[elements.length * 2]; // ряд в 2 раза больше
            System.arraycopy(elements, 0, newElements, 0, size);    // перекладываем всё в новый ряд
            elements = newElements;      // дальше работаем с новым рядом
        }
        elements[size] = e;              // кладём в первую свободную коробку
        size++;                          // занятых стало на 1 больше
        return true;                     // добавлено
    }

    // Удалить вещь по номеру коробки, вернуть её
    @Override
    @SuppressWarnings("unchecked")       // "не ругайся на (E)"
    public E remove(int index) {
        E oldValue = (E) elements[index];        // запомнили вещь
        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];       // сдвигаем всех правее на шаг влево
        }
        size--;                                  // вещей на 1 меньше
        elements[size] = null;                   // последнюю коробку чистим (там дубль)
        return oldValue;                         // отдаём удалённую вещь
        // номер не проверяется: remove(50) при 3 вещах сломает список
    }

    // Сколько вещей в списке
    @Override
    public int size() {
        return this.size;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    // Ниже — пустышки. Ничего не делают, нужны только чтобы Java скомпилировала класс

    @Override
    public void add(int index, E element) {      // вставить в середину — не сделано
    }

    @Override
    public boolean remove(Object o) {            // удалить вещь o — не сделано
        return false;
    }

    @Override
    public E set(int index, E element) {         // заменить вещь — не сделано
        return null;
    }

    @Override
    public boolean isEmpty() {                   // пусто? — не сделано (всегда "нет")
        return false;
    }

    @Override
    public void clear() {                        // выкинуть всё — не сделано
    }

    @Override
    public int indexOf(Object o) {               // где лежит o — не сделано
        return 0;
    }

    @Override
    public E get(int index) {                    // посмотреть вещь — не сделано
        return null;
    }

    @Override
    public boolean contains(Object o) {          // есть ли o — не сделано
        return false;
    }

    @Override
    public int lastIndexOf(Object o) {           // где лежит o (с конца) — не сделано
        return 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {               // не сделано
        return false;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {          // не сделано
        return false;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) { // не сделано
        return false;
    }

    @Override
    public boolean removeAll(Collection<?> c) {                 // не сделано
        return false;
    }

    @Override
    public boolean retainAll(Collection<?> c) {                 // не сделано
        return false;
    }

    @Override
    public List<E> subList(int fromIndex, int toIndex) {        // кусок списка — не сделано
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {            // не сделано
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {                     // не сделано
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {                             // не сделано
        return null;
    }

    @Override
    public Object[] toArray() {                                 // не сделано
        return new Object[0];
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    // Нужен для цикла for (x : list) — не сделано
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}