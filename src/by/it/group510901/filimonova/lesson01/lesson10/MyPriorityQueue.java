package by.it.group510901.filimonova.lesson01.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

public class MyPriorityQueue<E> implements Queue<E> {

    //Создайте аналог очереди с приоритетом на основе кучи (двоичной пирамиды),
    //построенной на массиве, БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    // Куча хранится в массиве: для элемента с индексом i
    // его дети лежат в ячейках 2*i+1 и 2*i+2, а родитель - в (i-1)/2.
    // В корне (ячейка 0) всегда минимальный элемент.
    private E[] heap = (E[]) new Object[11];
    private int size = 0;

    // Сравниваем элементы через их естественный порядок (compareTo)
    private int compare(E a, E b) {
        return ((Comparable<E>) a).compareTo(b);
    }

    // Если место в массиве закончилось - создаем новый в два раза больше
    private void growIfNeeded() {
        if (size == heap.length) {
            E[] newHeap = (E[]) new Object[heap.length * 2];
            for (int i = 0; i < size; i++) {
                newHeap[i] = heap[i];
            }
            heap = newHeap;
        }
    }

    // "Всплытие": ставим элемент x в ячейку k и поднимаем его вверх,
    // пока он меньше своего родителя
    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) / 2;
            E p = heap[parent];
            if (compare(x, p) >= 0) {
                break;
            }
            heap[k] = p;
            k = parent;
        }
        heap[k] = x;
    }

    // "Погружение": ставим элемент x в ячейку k и опускаем его вниз,
    // пока он больше хотя бы одного из детей (меняем с меньшим ребенком)
    private void siftDown(int k, E x) {
        int half = size / 2;
        while (k < half) {
            int child = 2 * k + 1;
            E c = heap[child];
            int right = child + 1;
            if (right < size && compare(c, heap[right]) > 0) {
                child = right;
                c = heap[child];
            }
            if (compare(x, c) <= 0) {
                break;
            }
            heap[k] = c;
            k = child;
        }
        heap[k] = x;
    }

    // Превращаем произвольный массив в кучу за O(n):
    // погружаем все элементы, у которых есть дети, начиная с последнего
    private void heapify() {
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        // Выводим массив кучи как есть, формат такой же, как у PriorityQueue: [1, 2, 3]
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(heap[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E element) {
        return offer(element);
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
        return indexOf(o) != -1;
    }

    // Ищем индекс элемента простым перебором массива
    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++) {
                if (o.equals(heap[i])) {
                    return i;
                }
            }
        }
        return -1;
    }

    @Override
    public boolean offer(E element) {
        if (element == null) {
            throw new NullPointerException();
        }
        growIfNeeded();
        // новый элемент ставим в конец и поднимаем его на свое место
        siftUp(size, element);
        size++;
        return true;
    }

    @Override
    public E poll() {
        if (size == 0) {
            return null;
        }
        E result = heap[0];
        size--;
        E lastElement = heap[size];
        heap[size] = null;
        if (size > 0) {
            // последний элемент ставим в корень и опускаем его на свое место
            siftDown(0, lastElement);
        }
        return result;
    }

    @Override
    public E peek() {
        if (size == 0) {
            return null;
        }
        return heap[0];
    }

    @Override
    public E element() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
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
    public boolean removeAll(Collection<?> c) {
        // удаляем все элементы, которые есть в c
        return removeByCondition(c, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        // удаляем все элементы, которых нет в c
        return removeByCondition(c, false);
    }

    // Общий метод для removeAll и retainAll.
    // За один проход сдвигаем в начало массива элементы, которые нужно оставить
    // (их взаимный порядок сохраняется), а затем заново строим кучу.
    // Так же делает стандартная PriorityQueue, поэтому порядок элементов совпадает.
    private boolean removeByCondition(Collection<?> c, boolean removeIfContains) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            boolean inCollection = c.contains(heap[i]);
            boolean needRemove = (inCollection == removeIfContains);
            if (!needRemove) {
                heap[newSize] = heap[i];
                newSize++;
            }
        }
        if (newSize == size) {
            return false;
        }
        for (int i = newSize; i < size; i++) {
            heap[i] = null;
        }
        size = newSize;
        heapify();
        return true;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i == -1) {
            return false;
        }
        size--;
        if (i == size) {
            // удаляем самый последний элемент - просто обнуляем ячейку
            heap[i] = null;
        } else {
            // на место удаленного ставим последний элемент
            // и двигаем его вниз или вверх, чтобы куча осталась правильной
            E moved = heap[size];
            heap[size] = null;
            siftDown(i, moved);
            if (heap[i] == moved) {
                siftUp(i, moved);
            }
        }
        return true;
    }

    @Override
    public Iterator<E> iterator() {
        // Простой итератор: идем по массиву кучи от 0 до size
        return new Iterator<E>() {
            private int current = 0;

            @Override
            public boolean hasNext() {
                return current < size;
            }

            @Override
            public E next() {
                return heap[current++];
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = heap[i];
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

}