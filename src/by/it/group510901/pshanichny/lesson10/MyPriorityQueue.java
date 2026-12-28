package by.it.group510901.pshanichny.lesson10;

import java.util.Queue;
import java.util.NoSuchElementException;
import java.util.Collection;
import java.util.Iterator;

public class MyPriorityQueue<E extends Comparable<E>> implements Queue<E> {
    private E[] array;
    private int count;

    public MyPriorityQueue() { array = (E[]) new Comparable[10]; }

    private int parent(int i) {
        return (i-1)/2;
    }

    private int leftChild(int i) {
        return 2*i+1;
    }

    private int rightChild(int i) {
        return 2*i+2;
    }

    @Override
    public String toString() {
        String result = "[";
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                result += ", " + array[i];
            } else {
                result += array[i];
            }
        }
        return result + "]";
    }

    private void resize() {
        E[] bigger = (E[]) new Comparable[array.length * 2];
        for (int i = 0; i < count; i++) {
            bigger[i] = array[i];
        }
        array = bigger;
    }

    @Override
    public boolean add(E element) {
        if (count == array.length) {
            resize();
        }
        int i = count;
        count++;
        while(i != 0 && array[parent(i)].compareTo(element) > 0) {
            array[i] = array[parent(i)];
            i = parent(i);
        }
        array[i] = element;
        return true;
    }

    @Override
    public boolean offer(E element) {
        return add(element);
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < count; i++) {
            array[i] = null;
        }
        count = 0;
    }

    @Override
    public E peek() {
        return count == 0 ? null : array[0];
    }

    @Override
    public E element() {
        if (count == 0) {
            throw new NoSuchElementException();
        }
        return array[0];
    }

    @Override
    public E poll() {
        if (count == 0) {
            return null;
        }
        E result = array[0];
        count--;
        array[0] = array[count];
        array[count] = null;
        int i = 0;
        while (true) {
            int left = leftChild(i);
            int right = rightChild(i);
            int smallest = i;
            if (left < count && array[left].compareTo(array[smallest]) < 0) {
                smallest = left;
            }
            if (right < count && array[right].compareTo(array[smallest]) < 0) {
                smallest = right;
            }
            if (smallest == i) {
                break;
            }
            E temp = array[i];
            array[i] = array[smallest];
            array[smallest] = temp;
            i = smallest;
        }
        return result;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            if (array[i].equals(o)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public E remove() {
        if (count == 0) {
            throw new NoSuchElementException();
        }
        return poll();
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
        if (c.isEmpty()) {
            return false;
        }
        for (E e : c) {
            add(e);
        }
        return true;
    }

    private void siftDown(int k) {
        E x = array[k];
        int half = count / 2;
        while (k < half) {
            int child = leftChild(k);
            int right = rightChild(k);
            if (right < count && array[right].compareTo(array[child]) < 0) {
                child = right;
            }
            if (x.compareTo(array[child]) <= 0) {
                break;
            }
            array[k] = array[child];
            k = child;
        }
        array[k] = x;
    }

    private void heapify() {
        for (int i = count / 2 - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    private boolean filter(Collection<?> c, boolean keepIfContained) {
        int j = 0;
        for (int i = 0; i < count; i++) {
            if (c.contains(array[i]) == keepIfContained) {
                array[j++] = array[i];
            }
        }
        boolean changed = j != count;
        for (int i = j; i < count; i++) {
            array[i] = null;
        }
        count = j;
        if (changed) {
            heapify();
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return filter(c, false);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return filter(c, true);
    }

    @Override
    public Iterator<E> iterator() {
        return null;
    }

    @Override
    public Object[] toArray() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public boolean remove(Object o) {
        return false;
    }
}
