package by.it.group510902.vinnichuk.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Deque;
//двусторонняя очередь на базе массива, кольцевая
//можно добавлять и с начала, и с конца
public class MyArrayDeque<E> implements Deque<E> {
    private E[] elements;
    private int head;
    private int tail;
    private int size;
    private static final int DEFAULT_CAPACITY=16;
    @SuppressWarnings("unchecked")
    public MyArrayDeque(){
        this.elements=(E[]) new Object[DEFAULT_CAPACITY];
        this.head=0;
        this.tail=0;
        this.size=0;
    }

    @Override
    //отдаем текущее количество элементов
    public int size(){
        return this.size;
    }

    @SuppressWarnings("unchecked")
    private void grow(){
        int oldCapacity=elements.length; //текущая длина массива
        int newCapacity=oldCapacity*2; //новая длина
        E[] newElements=(E[]) new Object[newCapacity]; //новый пустой массив

        for(int i=0; i<size; i++){
            newElements[i]=elements[(head+i)% oldCapacity]; //формула кольца
        }

        this.elements=newElements;
        this.head=0;
        this.tail=size;
    }

    @Override
    //в конец очереди
    public boolean add(E element){
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element){
        if(element==null){
            throw new NullPointerException("Элемент не может быть null");
        }
        if(size==elements.length){
            grow();
        }
        //формула нового индекса для головы, слева в самый конец массива
        head=(head - 1 + elements.length) % elements.length;
        elements[head]=element;
        size++;
    }

    @Override
    public void addLast(E element){
        if(element==null){
            throw new NullPointerException("Элемент не может быть null");
        }
        if(size==elements.length){
            grow();
        }
        elements[tail]=element; //кладем элемент в хвост
        tail=(tail +1)% elements.length; //двигаем хвост вправо на одну позицию
        size++;
    }

    @Override
    public E element(){
        return getFirst();
    }

    @Override
    public E getFirst(){
        if (size==0){
            throw new NoSuchElementException("Очередь пуста.");
        }
        return elements[head];
    }

    @Override
    public E getLast(){
        if(size==0){
            throw new NoSuchElementException("Очередь пуста.");
        }
        //предыдущая ячейка от tail
        int lastIndex=(tail-1+elements.length)%elements.length;
        return elements[lastIndex];
    }

    @Override
    public E poll(){
        return pollFirst();
    }

    @Override
    public E pollFirst(){
        if(size==0){
            return null;
        }
        E result=elements[head]; //элемент, который стоит в голове
        elements[head]=null; //запомнили и стерли из массива
        head=(head+1)%elements.length; //двигаем вправо
        size--;
        return result;
    }

    @Override
    public E pollLast(){
        if (size==0){
            return null;
        }
        tail=(tail-1+elements.length)%elements.length; //двигаем назад
        E result = elements[tail]; //запоминаем и стираем
        elements[tail]=null;
        size--;
        return result;
    }

    @Override
    //кладем в начало очереди
    public void push(E e){
        addFirst(e);
    }

    @Override
    public E pop(){
        if(size==0){
            throw new NoSuchElementException("Очередь пуста.");
        }
        return pollFirst(); //забираем и удаляем элемент, который первый в очереди, то есть пришел последний=head
    }

    @Override
    public String toString(){
        if(size==0){
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i=0; i<size; i++){
            sb.append(elements[(head+i)% elements.length]);
            if(i< size-1){
                sb.append(", ");
            }
        }
        sb.append(']');
        return sb.toString();
    }

    @Override public boolean offerFirst(E e) { throw new UnsupportedOperationException(); }
    @Override public boolean offerLast(E e) { throw new UnsupportedOperationException(); }
    @Override public E removeFirst() { throw new UnsupportedOperationException(); }
    @Override public E removeLast() { throw new UnsupportedOperationException(); }
    @Override public E peekFirst() { throw new UnsupportedOperationException(); }
    @Override public E peekLast() { throw new UnsupportedOperationException(); }
    @Override public boolean removeFirstOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean removeLastOccurrence(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean offer(E e) { throw new UnsupportedOperationException(); }
    @Override public E remove() { throw new UnsupportedOperationException(); }
    @Override public E peek() { throw new UnsupportedOperationException(); }
    @Override public boolean addAll(Collection<? extends E> c) { throw new UnsupportedOperationException(); }
    @Override public boolean removeAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean retainAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public void clear() { throw new UnsupportedOperationException(); }
    @Override public boolean remove(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}
