package by.it.group510902.vinnichuk.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;
//очередь с приоритетами, внутри устроена как бинарная куча
//верхний меньше(приоритетнее)
public class MyPriorityQueue<E> implements Queue<E> {

    private E[] elements; //массив-пирамида
    private int size;
    private static final int DEFAULT_CAPACITY = 16;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue() {
        this.elements = (E[]) new Object[DEFAULT_CAPACITY]; //память под 16 ячеек
        this.size = 0;
    }

    @SuppressWarnings("unchecked")
    private void grow() {
        int newCapacity = elements.length * 2;
        E[] newElements = (E[]) new Object[newCapacity]; //новый массив
        System.arraycopy(elements, 0, newElements, 0, size); //копируем в новый старый
        this.elements = newElements; //старый на новый
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        this.size = 0;
    }

    @Override
    public boolean add(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        if (size == elements.length) {
            grow();
        }
        elements[size] = element; //новый на самое последнее место в самом низу
        siftUp(size); //метод "всплытия", чтобы новый занял правильное место
        size++;
        return true;
    }

    @Override
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return poll();
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return false;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[i])) return true;
        }
        return false;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        E result = elements[0]; //запоминаем самого первого
        int lastIndex = size - 1; //берем индекс самого нижнего
        E lastElement = elements[lastIndex]; //достаем его
        elements[lastIndex] = null; //стираем его место
        size--;

        if (size > 0) {
            elements[0] = lastElement; //сажаем на место самого первого
            siftDown(0); //просеиваем его, пока не попадет на правильное место
        }
        return result; //удаленный
    }

    @Override
    //вывод самого первого
    public E peek() {
        return (size == 0) ? null : elements[0];
    }

    @Override
    //вывод самого первого с исключением
    public E element() {
        if (size == 0) throw new NoSuchElementException();
        return elements[0];
    }

    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    @SuppressWarnings("unchecked")
    //всплытие, продвижение вверх
    private void siftUp(int index) {
        Comparable<? super E> key = (Comparable<? super E>) elements[index];
        while (index > 0) {
            int parentIndex = (index - 1) >>> 1; //формула поиска индекса начальника(деление на 2)
            E parent = elements[parentIndex]; //достаем начальника
            if (key.compareTo(parent) >= 0) {
                break; //если элемент больше или равен начальнику, то все ок
            }
            elements[index] = parent; //иначе меняем их местами
            index = parentIndex; //на месте начальника делаем проверку выше
        }
        elements[index] = (E) key;
    }

    @SuppressWarnings("unchecked")
    //пока высокий не встанет на свое место
    private void siftDown(int index) {
        //запоминаем самого высокого
        Comparable<? super E> key = (Comparable<? super E>) elements[index];
        //находим середину
        int half = size >>> 1;
        //пока не дошел до середины
        while (index < half) {
            //считаем индекс левого подопечного
            int childIndex = (index << 1) + 1;
            E child = elements[childIndex]; //достаем его
            int rightIndex = childIndex + 1; //считаем индекс правого

            //проверяем если правый и он меньше левого
            if (rightIndex < size && ((Comparable<? super E>) child).compareTo(elements[rightIndex]) > 0) {
                childIndex = rightIndex;
                child = elements[childIndex]; //тогда для обмена выбираем его
            }
            //сравниваем высокого с выбранным маленьким
            //если он меньше или равен, то все ок
            if (key.compareTo(child) <= 0) {
                break;
            }
            //если подопечный меньше, то меняем местами
            elements[index] = child;
            index = childIndex;
        }
        //его место
        elements[index] = (E) key;
    }

    //алгоритм построения кучи для всего массива
    private void heapify()
    {
        //начинаем с самого последнего ребенка, у которого есть хоть один подопечный
        //двигаемся к началу
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            //каждый проверяет своих подопечных, и если надо спускается вниз
            siftDown(i);
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c) {
            if (!contains(item)) return false;
            //если нет хотя юы одного элемента из коллекции, то false
        }
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) return false; //нечего добавлять
        for (Object item : c) {
            add((E) item);
        }
        return true;
    }



    @Override
    @SuppressWarnings("unchecked")
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        boolean modified = false;
        int writeIndex = 0;


        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (!c.contains(elements[readIndex])) {
                //если нет в коллекции, то оставляем
                //пересаживаем на свободное место в начале, и идем вправо
                elements[writeIndex++] = elements[readIndex];
            } else {
                modified = true; //если есть, то меняем флаг изменений
            }
        }

        if (modified) {
            //зануляем до конца
            for (int i = writeIndex; i < size; i++) {
                elements[i] = null;
            }
            size = writeIndex; //новый, уменьшенный размер шеренги
            heapify(); //заново перестраиваем
        }
        return modified; //true, если кого-то удалили
    }


    @Override
    @SuppressWarnings("unchecked")
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        //выгнали ли кого-то
        boolean modified = false;
        //куда пересадить
        int writeIndex = 0;

        //readIndex бежит по всей шеренги от 0 до конца
        for (int readIndex = 0; readIndex < size; readIndex++) {
            if (c.contains(elements[readIndex])) {
                //если есть в коллекции, то оставляем и двигаемся
                elements[writeIndex++] = elements[readIndex];
            } else {
                modified = true; //если нет в списке, то удаляем
            }
        }

        //если были изменения
        if (modified) {
            //зануляем хвост
            for (int i = writeIndex; i < size; i++) {
                elements[i] = null;
            }
            size = writeIndex; //обновляем размер
            heapify(); //правильно выстраиваем
        }
        return modified;
    }

    @Override
    public String toString() {
        if (size == 0) return "[]";
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }


    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
}
