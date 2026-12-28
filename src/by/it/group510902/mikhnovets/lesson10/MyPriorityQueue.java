package by.it.group510902.mikhnovets.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.Queue;

@SuppressWarnings("unchecked")
public class MyPriorityQueue<E> implements Queue<E> {

    // Куча на массиве: у элемента i дети 2i+1 и 2i+2, родитель (i-1)/2
    private E[] queue = (E[]) new Object[11];
    private int size = 0;

    // E намеренно БЕЗ "extends Comparable": тест отфильтровывает методы с Comparable в сигнатуре
    private int compare(E a, E b) {
        return ((Comparable<? super E>) a).compareTo(b);
    }

    private void grow() {
        E[] newArr = (E[]) new Object[queue.length * 2];
        for (int i = 0; i < size; i++) {
            newArr[i] = queue[i];
        }
        queue = newArr;
    }

    // всплытие элемента x с позиции k вверх
    private void siftUp(int k, E x) {
        while (k > 0) {
            int parent = (k - 1) >>> 1; //быстрое деление на 2
            E e = queue[parent];
            if (compare(x, e) >= 0) break;
            queue[k] = e;
            k = parent;
        }
        queue[k] = x;
    }

    // погружение элемента x с позиции k вниз в куче из n элементов
    private void siftDown(int k, E x, int n) {
        int half = n >>> 1;
        while (k < half) {
            int child = (k << 1) + 1;
            E c = queue[child];
            int right = child + 1;
            if (right < n && compare(c, queue[right]) > 0) {
                c = queue[child = right];
            }
            if (compare(x, c) <= 0) break;
            queue[k] = c;
            k = child;
        }
        queue[k] = x;
    }

    // построение кучи за O(n)
    private void heapify() {
        int n = size;
        for (int i = (n >>> 1) - 1; i >= 0; i--) {
            siftDown(i, queue[i], n);
        }
    }

    private int indexOf(Object o) {
        if (o != null) {
            for (int i = 0; i < size; i++) {
                if (o.equals(queue[i])) return i;
            }
        }
        return -1;
    }

    private void removeAt(int i) {
        int s = --size;
        if (s == i) {
            queue[i] = null;
        } else {
            E moved = queue[s]; //значение последнего элемента
            queue[s] = null;
            siftDown(i, moved, s);
            if (queue[i] == moved) {
                siftUp(i, moved);
            }
        }
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(queue[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {
            queue[i] = null;
        }
        size = 0;
    }

    @Override
    public boolean add(E e) {
        return offer(e);
    }

    @Override
    public boolean offer(E e) {
        if (e == null) throw new NullPointerException();
        if (size >= queue.length) grow();
        siftUp(size, e);
        size++;
        return true;
    }

    @Override
    public E remove() {
        if (size == 0) throw new RuntimeException("NoSuchElement");
        return poll();
    }

    @Override
    public E poll() {
        //удаление корня
        if (size == 0) return null;
        E result = queue[0];
        int n = --size;
        E x = queue[n];
        queue[n] = null;
        if (n > 0) {
            siftDown(0, x, n);
        }
        return result;
    }

    @Override
    public E peek() {
        return size == 0 ? null : queue[0];
    }

    @Override
    public E element() {
        if (size == 0) throw new RuntimeException("NoSuchElement");
        return queue[0];
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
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
        if (c == this) throw new IllegalArgumentException();
        boolean changed = false;
        for (E e : c) {
            add(e);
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
        //оставить только те что в с
        return bulkRemove(c, false);
    }

    // O(n): один проход со сжатием массива + heapify() за O(n).
    // Именно так сделано в JDK, поэтому порядок элементов совпадает с эталоном в тесте.
    private boolean bulkRemove(Collection<?> c, boolean removeIfContained) {
        int w = 0;
        for (int r = 0; r < size; r++) { //р - откуда читать
            E e = queue[r];
            if (c.contains(e) != removeIfContained) {
                queue[w++] = e;
            }
        }
        if (w == size) return false;
        for (int i = w; i < size; i++) {
            queue[i] = null;
        }
        size = w;
        heapify(); //перестраиваем в правильную кучу
        return true;
    }

    /////////////////////////////////////////////////////////////////////////
    //////             Остальные методы интерфейса Queue              ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean remove(Object o) {
        int i = indexOf(o);
        if (i == -1) return false;
        removeAt(i);
        return true;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        for (int i = 0; i < size; i++) {
            result[i] = queue[i];
        }
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) queue[i];
        }
        if (a.length > size) a[size] = null;
        return a;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int cursor = 0; //текущий индекс в массиве

            @Override
            public boolean hasNext() {
                return cursor < size;
            }

            @Override
            public E next() {
                if (!hasNext()) throw new RuntimeException("NoSuchElement");
                return queue[cursor++];
            }
        };
    }
}