package by.it.group510902.vinnichuk.lesson10;

import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Deque;

public class MyLinkedList<E> implements Deque<E> {

    private static class Node<E>{
        E data;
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
        Node<E> f=first;
        Node<E> newNode= new Node<>(null, element, f);
        first=newNode;
        if (f==null){
            last=newNode;
        }
        else{
            f.prev=newNode;
        }
        size++;
    }

    @Override
    public void addLast(E element){
        Node<E> l=last;
        Node<E> newNode= new Node<>(l, element, null);
        last=newNode;
        if(l==null){
            first=newNode;
        } else{
            l.next=newNode;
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
        E data=first.data;
        Node<E> next=first.next;
        first.data=null;
        first.next=null;
        first=next;

        if(next==null){
            last=null;
        } else{
            next.prev=null;
        }
        size--;
        return data;
    }

    @Override
    public E pollLast(){
        if(last==null){
            return null;
        }
        E data=last.data;
        Node<E> prev=last.prev;
        last.data=null;
        last.prev=null;
        last=prev;

        if(prev==null){
            first=null;
        } else{
            prev.next=null;
        }
        size--;
        return data;
    }

    public E remove(int index){
        if(index<0 || index>=size){
            throw new IndexOutOfBoundsException("Индекс вне диапазона");
        }
        Node<E> current=first;
        for (int i=0; i<index; i++){
            current=current.next;
        }

        E savedData=current.data;
        unlink(current);
        return savedData;
    }

    @Override
    public boolean remove(Object o){
        if(o==null){
            for (Node<E> current=first; current !=null; current= current.next){
                if(current.data==null){
                    unlink(current);
                    return true;
                }
            }
        } else {
            for(Node<E> current=first; current != null; current=current.next){
                if(o.equals(current.data)){
                    unlink(current);
                    return true;
                }
            }
        }
        return false;
    }

    private void unlink(Node<E> current){
        Node<E> next=current.next;
        Node<E> prev=current.prev;

        if(prev==null){
            first=next;
        } else{
            prev.next=next;
            current.prev=null;
        }

        if(next==null){
            last=prev;
        } else {
            next.prev=prev;
            current.next=null;
        }
        current.data=null;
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
