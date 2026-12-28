package by.it.group551001.kondratiev.lesson09;

import java.util.*;

public class ListB<E> implements List<E> {

    //Создайте аналог списка БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private Object[] elements = new Object[10];
    private int size = 0;

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    @Override
    public String toString() {
        if (size == 0){
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i=0; i<size; i++){
            sb.append(elements[i]);

            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");

        return sb.toString();
    }

    @Override
    public boolean add(E e) {
        if (size >= elements.length){
            Object[] elements_new = new Object [size * 2];

            for (int i=0; i < size; i++){
                elements_new[i] = elements[i];
            }
            elements = elements_new;
        }


        elements[size] = e;
        size++;

        return true;
    }

    @Override
    public E remove(int index) {
        if (index < 0 || index >= size){
            return null;
        }

        Object[] new_elements = new Object[size];

        E res = (E) elements[index];
        for (int i = index; i < size - 1; i++){
            elements[i] = elements[i+1];
        }

        elements[size] = null;
        size--;

        return res;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void add(int index, E element) {
        if (index < 0 || index >= size){
            throw new IndexOutOfBoundsException();
        }

        if (size >= elements.length){
            Object[] elements_new = new Object [size * 2];

            for (int i=0; i < size; i++){
                elements_new[i] = elements[i];
            }
            elements = elements_new;
        }

        for (int i = size; i > index; i--){
            elements[i] = elements[i-1];
        }

        elements[index] = element;
        size++;
    }

    @Override
    public boolean remove(Object o) {
        int i =0, index = -1;
        while (i < size && index == -1){
            if (Objects.equals(o, get(i))){
                index = i;
            }

            i++;
        }

        if (index == -1){
            return false;
        }

        Object[] new_elements = new Object[size];

        E res = (E) elements[index];
        for (i = index; i < size - 1; i++){
            elements[i] = elements[i+1];
        }

        elements[size] = null;
        size--;

        return true;
    }

    @Override
    public E set(int index, E element) {
        if (index < 0 || index >= size){
            return null;
        }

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
        for (int i=0; i < size; i++){
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public int indexOf(Object o) {
        if (o == null){
            for (int i=0; i < size; i++){
                if (elements == null){
                    return i;
                }
            }
        }
        else {
            for (int i=0; i < size; i++){
                if (o.equals(elements[i])){
                    return i;
                }
            }
        }

        return -1;
    }

    @Override
    public E get(int index) {
        if (index < 0 || index >= size){
            return null;
        }

        return (E) elements[index];
    }

    @Override
    public boolean contains(Object o) {
        if (o == null){
            for (int i=0; i < size; i++){
                if (elements == null){
                    return true;
                }
            }
        }
        else {
            for (int i=0; i < size; i++){
                if (o.equals(elements[i])){
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public int lastIndexOf(Object o) {
        if (o == null){
            for (int i= size - 1; i >= 0; i--){
                if (elements == null){
                    return i;
                }
            }
        }
        else {
            for (int i=size - 1; i >= 0; i--){
                if (o.equals(elements[i])){
                    return i;
                }
            }
        }

        return -1;
    }



    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object item : c){
            if (indexOf(item) == -1){
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c == null || c.isEmpty()) {
            return false;
        }

        for (E item: c){
            add(item);
        }
        return true;
    }

    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (c == null || c.isEmpty()) {
            return false;
        }
        if (index < 0 || index >= size){
            return false;
        }

        int temp_index = index;
        for (E item: c){
            add(temp_index, item);
            temp_index++;
        }
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;

        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) {
                remove(i);
                modified = true;
                i--;

            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        for (int i=0; i<size; i++){
            if (!c.contains(elements[i])){
                remove(i);
                modified = true;
                i--;
            }
        }
        return modified;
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
