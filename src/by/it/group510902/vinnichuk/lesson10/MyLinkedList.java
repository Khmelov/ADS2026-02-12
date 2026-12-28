package by.it.group510902.vinnichuk.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Deque;
//двусвязный список
public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E>{
        E data; //данные узла
        Node<E> next;
        Node<E> prev;

        Node(Node<E> prev, E data, Node<E> next){
            this.prev=prev;
            this.data=data;
            this.next=next;
        }
    }

    private Node<E> first;
    private Node<E> last;
    private int size=0;

    @Override
    public int size(){
        return this.size;
    }

    @Override
    public boolean add(E element){
        addLast(element);
        return true;
    }

    @Override
    public void addFirst(E element){
        Node<E> f=first; //запоминаем текущего первого
        //новый узел(слева null, внутри данные, справа f(бывший первый)
        Node<E> newNode= new Node<>(null, element, f);
        first=newNode; //новый узел самый первый
        if (f==null){
            last=newNode; //новый становится еще и последним
        }
        else{
            f.prev=newNode; //prev у f хватается за новый
        }
        size++;
    }

    @Override
    public void addLast(E element){
        Node<E> l=last;
        //слева l, справа ничего
        Node<E> newNode= new Node<>(l, element, null);
        last=newNode; //новый последний
        if(l==null){
            first=newNode; //и самый первый
        } else{
            l.next=newNode; //после старого новый
        }
        size++;
    }

    @Override
    public E element(){
        return getFirst();
    }

    @Override
    public E getFirst(){
        if(first==null){
            throw new NoSuchElementException("Список пуст");
        }
        return first.data;
    }

    @Override
    public E getLast(){
        if(last==null){
            throw new NoSuchElementException("Список пуст");
        }
        return last.data;
    }

    @Override
    public E poll(){
        return pollFirst();
    }

    @Override
    public E pollFirst(){
        if (first==null){
            return null;
        }
        E data=first.data; //данные первого узла
        Node<E> next=first.next; //второй в очереди
        first.data=null;
        first.next=null; //удаляем все у первого
        first=next; //первым становится второй

        if(next==null){
            last=null; //если только 1 элемент, то все пусто
        } else{
            next.prev=null; //у нового первого убираем лево
        }
        size--;
        return data;
    }

    @Override
    public E pollLast(){
        if(last==null){
            return null;
        }
        E data=last.data; //данные последнего узла
        Node<E> prev=last.prev; //предпоследний
        last.data=null;
        last.prev=null;
        last=prev;

        if(prev==null){
            first=null; //зануляем указатель на первый
        } else{
            prev.next=null; //у нового последнего убираем право
        }
        size--;
        return data;
    }

    //удаление по индексу
    public E remove(int index){
        if(index<0 || index>=size){
            throw new IndexOutOfBoundsException("Индекс вне диапазона");
        }
        Node<E> current=first; //поиск с первого узла
        for (int i=0; i<index; i++){
            current=current.next; //переходим на следующий
        }

        E savedData=current.data; //нашли -> сохраняем данные
        unlink(current); //вырезаем узел из цепочки
        return savedData;
    }

    @Override
    //удаление по значению
    public boolean remove(Object o){
        if(o==null){
            //ищем null с первого пока не найдем null-соседа
            for (Node<E> current=first; current !=null; current= current.next){
                if(current.data==null){
                    unlink(current); //нашли ->вырезаем
                    return true;
                }
            }
        } else {
            for(Node<E> current=first; current != null; current=current.next){
                if(o.equals(current.data)){
                    unlink(current); //вырезаем, если нашли
                    return true;
                }
            }
        }
        return false;
    }

    //удаление среднего и соединение соседей
    private void unlink(Node<E> current){
        Node<E> next=current.next; //справа от
        Node<E> prev=current.prev; //слева от

        if(prev==null){
            first=next; //слева ничего, то сосед справа первый
        } else{
            prev.next=next; //левый соединяется с правым
            current.prev=null; //левая ссылка у удаляемого null
        }

        if(next==null){
            last=prev; //справа ничего, значит левый становится последним
        } else {
            next.prev=prev; //правый соединяется с левым
            current.next=null; //правая ссылка у удаляемого null
        }
        current.data=null; //удаляем данные вырезанного
        size--;
    }

    @Override
    public String toString(){
        if(size==0){
            return "[]";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        Node<E> current = first;
        while (current != null){
            sb.append(current.data);
            current=current.next;
            if (current != null){
                sb.append(", ");
            }
        }
        sb.append(']');
        return sb.toString();
    }

    //обязательные методы для компилирования интерфейса Deque
    @Override public void push(E e) { addFirst(e); }
    @Override public E pop() { if (size == 0) throw new NoSuchElementException(); return pollFirst(); }
    @Override public boolean isEmpty() { return size == 0; }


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
    @Override public boolean containsAll(Collection<?> c) { throw new UnsupportedOperationException(); }
    @Override public boolean contains(Object o) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> iterator() { throw new UnsupportedOperationException(); }
    @Override public Object[] toArray() { throw new UnsupportedOperationException(); }
    @Override public <T> T[] toArray(T[] a) { throw new UnsupportedOperationException(); }
    @Override public Iterator<E> descendingIterator() { throw new UnsupportedOperationException(); }
}
