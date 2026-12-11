package by.it.group510902.vinnichuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
//всегда отсортированный массив с бинарным поиском
public class MyTreeSet<E> implements Set<E> {

    private static final int DEFAULT_CAPACITY=10;
    private Object[] elements; //массив значений
    private int size;

    public MyTreeSet(){
        this.elements=new Object[DEFAULT_CAPACITY];
        this.size=0;
    }

    @SuppressWarnings("unchecked")
    private int binarySearch(Object key){
        int low=0;
        int high=size-1;
        Comparable<? super E> k=(Comparable<? super E>) key;

        while (low <= high){
            int mid=(low+high)>>>1;
            E midVal= (E) elements[mid];
            int cmp=k.compareTo(midVal);

            if(cmp<0){
                high=mid-1;
            } else if (cmp>0){
                low=mid+1;
            } else{
                return mid;
            }
        }
        //если не нашли, то это позиция куда вставить элемент
        return -(low+1);
    }

    //увеличение массива
    private void ensureCapacity(){
        if (size==elements.length){
            Object[] newElements=new Object[elements.length*2];
            System.arraycopy(elements, 0, newElements, 0, size);
            elements=newElements;
        }
    }

    @Override
    public int size(){
        return size;
    }

    @Override
    public boolean isEmpty(){
        return size==0;
    }

    @Override
    public void clear(){
        for (int i=0; i<size; i++){
            elements[i]=null;
        }
        size=0;
    }

    @Override
    public boolean add(E e){
        if (e==null){
            throw new NullPointerException("Не поддерживает null элементы");
        }
        //неотрицательный индекс значит, что элемент есть
        int index=binarySearch(e);
        if(index >=0){
            return false;
        }

        int insertIndex= -(index+1);
        ensureCapacity();
        //раскодируем позицию
        //все сдвигаем вправо

        System.arraycopy(elements, insertIndex, elements, insertIndex +1, size-insertIndex);
        elements[insertIndex]=e;
        size++;
        return true;
    }

    @Override
    public boolean contains(Object o){
        if (o==null) return false;
        try{
            //если индекс >=0, то есть
            return binarySearch(o) >= 0;
            //исключение, если добавляют другой тип данных
        } catch (ClassCastException e) {
            return false;
        }
    }

    @Override
    public boolean remove(Object o){
        if (o==null) return false;
        try {
            int index=binarySearch(o);
            //нет элемента
            if (index <0){
                return false;
            }
        //сколько элементов находится справа от удаляемого
            int numMoved=size-index-1;
            //сдвигаем влево и затираем удаляемый
            if (numMoved > 0){
                System.arraycopy(elements, index+1, elements, index, numMoved);
            }
            //-размер и зануляем бывшую последнюю
            elements[--size]=null;
            return true;
        } catch (ClassCastException e){
            return false;
        }
    }

    @Override
    public String toString(){
        if (size==0){
            return ("[]");
        }
        StringBuilder sb= new StringBuilder();
        sb.append('[');
        for (int i=0; i<size; i++){
            sb.append(elements[i]);
            if (i<size-1){
                sb.append(", ");
            }
        }
        sb.append(']');
        return sb.toString();
    }

    @Override
    public boolean containsAll(Collection<?> c){
        for (Object e : c){
            if (!contains(e)){
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c){
        boolean modified=false;
        for(E e : c){
            if (add(e)){
                modified=true;
            }
        }
        return modified;
    }

    @Override
    //удаляет все элементы, которые совпадают с коллекцией
    public boolean removeAll(Collection<?> c){
        boolean modified=false;
        for(Object e : c){
            if (remove(e)){
                modified=true;
            }
        }
        return modified;
    }

    @Override
    //те, которые совпадают оставляем
    @SuppressWarnings("unchecked")
    public boolean retainAll(Collection<?> c){
        boolean modified=false;


        for (int i=size-1; i>=0; i--){
            if (!c.contains(elements[i])){
                remove(elements[i]);
                modified=true;
            }
        }
        return modified;
    }

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException();
    }
}
