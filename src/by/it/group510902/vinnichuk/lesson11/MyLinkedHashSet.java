package by.it.group510902.vinnichuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
public class MyLinkedHashSet<E> implements Set<E> {
    private static class Node<E>{
        E value;
        Node<E> next;
        Node<E> before;
        Node<E> after;

        Node(E value, Node<E> next){
            this.value=value;
            this.next=next;
        }
    }

    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;

    private Node<E>[] table;
    private int size;
    private final float loadFactor;

    private Node<E> head;
    private Node<E> tail;

    @SuppressWarnings("unchecked")
    public MyLinkedHashSet(){
        this.table=(Node<E>[]) new Node[DEFAULT_INITIAL_CAPACITY];
        this.loadFactor=DEFAULT_LOAD_FACTOR;
        this.size=0;
        this.head=null;
        this.tail=null;
    }

    private int hash(Object key){
        if(key==null){
            return 0;
        }
        return (key.hashCode() & Integer.MAX_VALUE) %table.length;
    }

    @SuppressWarnings("unchecked")
    private void resize(){
        Node<E>[] oldTable=table;
        table=(Node<E>[]) new Node[oldTable.length*2];

        for (int i=0; i<table.length; i++){
            table[i]=null;
        }

        Node<E> current=head;
        while(current != null){
            int index=hash(current.value);
            current.next=table[index];
            table[index]=current;
            current=current.after;
        }
    }

    private void linkAtEnd( Node<E> node){
        Node<E> last=tail;
        tail=node;
        if(last==null){
            head=node;
        } else{
            node.before=last;
            last.after=node;
        }
    }

    private void unlink( Node<E> node){
        Node<E> prev=node.before;
        Node<E> next= node.after;

        if(prev==null){
            head=next;
        } else{
            prev.after=next;
            node.before=null;
        }

        if(next==null){
            tail=prev;
        } else{
            next.before=prev;
            node.after=null;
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
    @SuppressWarnings("unchecked")
    public void clear(){
        table=(Node<E>[]) new Node[DEFAULT_INITIAL_CAPACITY];
        size=0;
        head=null;
        tail=null;
    }

    @Override
    public boolean add(E e){
        if (contains(e)){
            return false;
        }

        if(size >= table.length*loadFactor){
            resize();
        }

        int index=hash(e);
        Node<E> newNode=new Node<>(e, table[index]);
        table[index]=newNode;

        linkAtEnd(newNode);
        size++;
        return true;
    }

    @Override
    public boolean contains(Object o){
        int index=hash(o);
        Node<E> current=table[index];
        while(current != null){
            if(o==null ? current.value==null : o.equals(current.value)){
                return true;
            }
            current=current.next;
        }
        return false;
    }

    @Override
    public boolean remove(Object o){
        int index=hash(o);
        Node<E> current=table[index];
        Node<E> prev=null;

        while(current != null){
            boolean matches=(o==null ? current.value==null :o.equals(current.value));
            if(matches){
                if (prev==null){
                    table[index]=current.next;
                } else{
                    prev.next=current.next;
                }
                unlink(current);
                size--;
                return true;
            }
            prev=current;
            current=current.next;
        }
        return false;
    }

    @Override
    public String toString(){
        if (size==0){
            return ("[]");
        }
        StringBuilder sb=new StringBuilder();
        sb.append('[');

        Node<E> current=head;
        while(current!=null){
            sb.append(current.value);
            current=current.after;
            if(current!=null){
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
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object e : c) {
            if (remove(e)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c){
        boolean modified=false;
        Node<E> current=head;
        while(current != null){
            Node<E> next=current.after;
            if(!c.contains(current.value)){
                remove(current.value);
                modified=true;
            }
            current=next;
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

