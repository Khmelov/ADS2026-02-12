package by.it.group551002.pukalo.lesson10;

import java.util.Collection;
import java.util.Queue;
import java.util.Iterator;
import java.util.NoSuchElementException;

@SuppressWarnings({"unchecked", "rawtypes"})
public class MyPriorityQueue<E extends Comparable<E>> implements Queue<E> {
    private E[] heap;
    private int size;

    public MyPriorityQueue() {
        heap = (E[]) new Comparable[8];
    }

    private void ensureCapacity(int needed) {
        if (needed <= heap.length) return;
        int newCap = heap.length * 2;
        while (newCap < needed) newCap *= 2;
        E[] nh = (E[]) new Comparable[newCap];
        System.arraycopy(heap, 0, nh, 0, size);
        heap = nh;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) >>> 1;
            if (heap[p].compareTo(heap[i]) <= 0) break;
            E t = heap[p]; heap[p] = heap[i]; heap[i] = t;
            i = p;
        }
    }

    private void siftDown(int i) {
        int half = size >>> 1;
        while (i < half) {
            int l = 2 * i + 1;
            int r = l + 1;
            int smallest = l;
            if (r < size && heap[r].compareTo(heap[l]) < 0) smallest = r;
            if (heap[i].compareTo(heap[smallest]) <= 0) break;
            E t = heap[i]; heap[i] = heap[smallest]; heap[smallest] = t;
            i = smallest;
        }
    }

    @Override
    public boolean add(E e) {
        if (e == null) throw new NullPointerException();
        ensureCapacity(size + 1);
        heap[size] = e;
        siftUp(size);
        size++;
        return true;
    }

    @Override
    public boolean offer(E e) { return add(e); }

    @Override
    public E peek() { return size == 0 ? null : heap[0]; }

    @Override
    public E element() {
        E e = peek();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        E top = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            siftDown(0);
        } else {
            heap[0] = null;
        }
        return top;
    }

    @Override
    public E remove() {
        E e = poll();
        if (e == null) throw new NoSuchElementException();
        return e;
    }

    /** Удаляет произвольный элемент (первый найденный по equals). */
    @Override
    public boolean remove(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) {
                size--;
                heap[i] = heap[size];
                heap[size] = null;
                if (i < size) {
                    siftDown(i);
                    siftUp(i);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean contains(Object o) {
        for (int i = 0; i < size; i++) {
            if (o == null ? heap[i] == null : o.equals(heap[i])) return true;
        }
        return false;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) heap[i] = null;
        size = 0;
    }

    // ---------------- Коллекционные методы (O(n)) ----------------

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) { add(e); changed = true; }
        return changed;
    }

    /**
     * Быстрое O(n): помечаем в массиве-флаге удаляемые элементы, затем
     * фильтруем кучу и восстанавливаем её за O(n) (heapify снизу вверх).
     * Это даёт тот же порядок в toString(), что и у PriorityQueue.
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean[] toRemove = markRemoved(c);
        return applyFilter(toRemove, true);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean[] toRemove = markRemoved(c);
        // тут удаляем всё, что НЕ помечено как "в c" — инвертируем логику
        return applyFilter(toRemove, false);
    }

    /** Возвращает boolean[size]: true — элемент есть в c (для removeAll значит "удалить"). */
    private boolean[] markRemoved(Collection<?> c) {
        boolean[] flag = new boolean[size];
        for (int i = 0; i < size; i++) {
            flag[i] = c.contains(heap[i]);
        }
        return flag;
    }

    /**
     * @param removeFlaged true  → оставить элементы с flag=false (removeAll)
     *                     false → оставить элементы с flag=true  (retainAll)
     */
    private boolean applyFilter(boolean[] flag, boolean removeFlagged) {
        int newSize = 0;
        for (int i = 0; i < size; i++) {
            boolean remove = removeFlagged ? flag[i] : !flag[i];
            if (!remove) {
                heap[newSize++] = heap[i];
            }
        }
        boolean changed = newSize != size;
        for (int i = newSize; i < size; i++) heap[i] = null;
        size = newSize;
        if (changed) {
            // heapify O(n)
            for (int i = (size >>> 1) - 1; i >= 0; i--) siftDown(i);
        }
        return changed;
    }

    // ---------------- Заглушки ----------------

    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) sb.append(", ");
            sb.append(heap[i]);
        }
        return sb.append("]").toString();
    }
}