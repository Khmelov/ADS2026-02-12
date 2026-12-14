package by.it.group551002.zolotenkov.lesson09;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class ListC<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    private Object[] elements;
    private int size = 0;

    public ListC(){
        elements = new Object[10000];
    }

    @Override
    public String toString() {
        String result;

        int i = 0;

        if (size > 0) {
            result = "[";

            for (; i < size - 1; i++) {
                result += elements[i] + ", ";
            }

            result += elements[i] + "]";
        } else {
            result = "[]";
        }
        return result;
    }

    @Override
    public boolean add(E e) {
        elements[size] = e;
        size++;
        return true;
    }

    @Override
    public E remove(int index) {
        E result = (E) elements[index] ;
        if (index >= 0 && index < size) {
            System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        }
        size--;
        return result;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        size++;
        System.arraycopy(elements, index, elements, index + 1, size - index - 1);
        elements[index] = element;
    }

    @Override
    public boolean remove(Object o) {
        int i = 0;

        while (i < size - 1 && !o.equals(elements[i]) ) { i++; }

        if (o.equals(elements[i])) { remove(i); return true; }
        else {return false;}
    }

    @Override
    public E set(int index, E element) {
        E res = (E) elements[index];
        elements[index] = element;

        return res;
    }


    @Override
    public boolean isEmpty() {
        return size == 0;
    }


    @Override
    public void clear() {
        for(int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size =  0;
    }

    @Override
    public int indexOf(Object o) {
        int i = 0;
        while ( i < size - 1 && !o.equals(elements[i])) { i++; }
        if (elements[i].equals(o) ) {return i;}
        else {return -1 ;}
    }

    @Override
    public E get(int index) {
        return (E) elements[index];
    }

    @Override
    public boolean contains(Object o) {
        int i = 0;
        while ( i < size - 1 && !elements[i].equals(o) ) { i++; }
        if (elements[i].equals(o)) {return true;}
        else {return false;}
    }

    @Override
    public int lastIndexOf(Object o) {
        int i = size - 1;
        while ( i > 0 && i <= size - 1 && !elements[i].equals(o) ) { i--; }
        if (elements[i].equals(o)) {return i;}
        else {return -1 ;}
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object elements : c) { if (!this.contains(elements)) {return false;} }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        int size_2 = c.size();
        int start = size;
        size += size_2;

        if (size_2 == 0 || start == 0 ) { return false; }

        Object[] a = c.toArray();

        System.arraycopy(a, 0, elements, start, size_2);

        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        int size_2 = c.size();
        int start = size;
        size += size_2;
        Object[] a = c.toArray();

        if (size_2 == 0 || start == 0 ) { return false; }

        System.arraycopy(elements, index, elements, size + index - start, start - index);
        System.arraycopy(a, 0, elements, index, size_2);

        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean flag = false;
        for (int i = size - 1; i >= 0; i--) {
            if (elements[i] == null) {if(c.contains(null)){remove(i); flag = true;}}
            else {if(c.contains(elements[i])){remove(i); flag = true;}}
        }
        return flag;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean flag = false;
        for (int i = size - 1; i >= 0; i--) {
            if (elements[i] == null) {if(!c.contains(null)){remove(i); flag = true;}}
            else {if(!c.contains(elements[i])){remove(i); flag = true;}}
        }
        return flag;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator(int index) {
        return null;
    }

    @Override
    public ListIterator<E> listIterator() {
        return null;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return null;
    }

    @Override
    public Object[] toArray() {
        return new Object[0];
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    ////////        Эти методы имплементировать необязательно    ////////////
    ////////        но они будут нужны для корректной отладки    ////////////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public Iterator<E> iterator() {
        return null;
    }

}
