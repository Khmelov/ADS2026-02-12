package by.it.group551002.zolotenkov.lesson10;

import java.util.*;
import java.util.NoSuchElementException;

public class MyPriorityQueue<E extends Comparable<E>> implements Queue<E> {
    private E[] heap;
    private int size = 0;

    public MyPriorityQueue() {
        heap = (E[]) new Comparable[10000];
        int size = 0;
    }

    // =========================================================
    // ОБЯЗАТЕЛЬНЫЕ МЕТОДЫ ПО ТЗ
    // =========================================================

    @Override
    public String toString() {
        String result;

        int i = 0;

        if (size > 0) {
            result = "[";

            for (; i < size - 1; i++) {
                result += heap[i] + ", ";
            }

            result += heap[i] + "]";
        } else {
            result = "[]";
        }

        return result;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = 0; i < size; i++) {heap[i] = null;}
        size = 0;
    }

    @Override
    public boolean add(E element) {
        int ind;

        heap[size] = element;
        ind = size;
        size++;

        SiftUp(ind);

        return true;
    }

    boolean SiftUp(int ind) {

        int parent = (ind - 1) / 2;
        int flag = ind;

        while (heap[ind].compareTo(heap[parent]) < 0) {
            Swap(parent, ind);

            ind = parent;
            parent = (ind - 1) / 2;

            if (ind == 0) return flag != ind;
        }

        return flag != ind;
    }

    boolean SiftDown(int ind) {
        int parent = ind;
        int temp;
        int left;
        int right;

        while (true) {
            left = parent * 2 + 1;
            right = parent * 2 + 2;

            if (left >= size) {
                return parent != ind;
            }

            if (right >= size) {
                if (heap[left].compareTo(heap[parent]) < 0) {
                    Swap(parent, left);
                    parent = left;
                }
                return parent != ind;
            }

            if (heap[right].compareTo(heap[left]) < 0) {
                temp = right;
            } else {
                temp = left;
            }

            if (heap[temp].compareTo(heap[parent]) < 0) {
                Swap(parent, temp);
                parent = temp;
            } else {
                return parent != ind;
            }

        }
    }

    void Swap(int parent, int child) {
        E temp;

        temp = heap[parent];
        heap[parent] = heap[child];
        heap[child] = temp;
    }

    @Override
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException();
        }

        E res = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;

        SiftDown(0);

        return res;
    }

    @Override
    public boolean contains(Object o) {
        int i = 0;

        while ((i < size) && !(heap[i].equals(o))) {
            i++;
        }
        return i < size;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public E poll() {
        if (size == 0) return null;
        return remove();
    }

    @Override
    public E peek() {
        return heap[0];
    }

    @Override
    public E element() {
        if (heap[0] == null) {
            throw new NoSuchElementException();
        }
        return heap[0];
    }

    @Override
    public boolean isEmpty() {
        return size <= 0;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c)
            if (!contains(e)) {
                return false;
            }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) return false;
        for (E e : c) add(e);
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return All(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return All(c, true);
    }

    // =========================================================
    // ОСТАЛЬНЫЕ МЕТОДЫ Collection — ЗАГЛУШКИ
    // =========================================================

    boolean All(Collection<?> c, boolean flag_retain) {
        int k = 0;

        for(int i = 0; i < size; i++)
            if (c.contains(heap[i]) == flag_retain)
                heap[k++] = heap[i];

        boolean flag_change = (size != k);

        for(int i = k; i < size; i++)
            heap[i] = null;

        size = k;

        for(int i = size/2 - 1; i >= 0; i--)
            SiftDown(i);

        return flag_change;
    }

    public E remove(int i) {
        if (size == 0 || i >= size || i < 0) {
            throw new NoSuchElementException();
        }
        E res = heap[i];
        heap[i] = heap[--size];
        heap[size] = null;

        if (i < size) if (!SiftUp(i)) SiftDown(i);

        return res;
    }

    @Override
    public boolean remove(Object o) {
        if (size == 0) return false;
        Object e = heap[0];
        int i = 0;

        while ((i < size) && !(e.equals(o))) {
            e = heap[++i];
        }

        boolean flag = i < size;

        if (flag) {
            remove(i);
        }

        return flag;
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }
}