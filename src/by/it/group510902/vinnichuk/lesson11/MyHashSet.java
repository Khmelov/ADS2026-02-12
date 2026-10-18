package by.it.group510902.vinnichuk.lesson11;

import java.util.Collection;
import java.util.Iterator;
import java.util.Set;

//массив, где элементы определяются по хеш-коду
//а внутри элементы лежат односвязным списком
//реализует интерфейс Set<E>
public class MyHashSet<E> implements Set<E> {
    //класс-узел
    private static class Node<E>{
        E value;
        Node<E> next;

        Node(E value, Node<E> next){
            this.value=value;
            this.next=next;
        }
    }

    private static final int DEFAULT_INITIAL_CAPACITY=16;
    // константа расширения
    private static final float DEFAULT_LOAD_FACTOR=0.75f;
    //массив ячеек
    private Node<E>[] table;
    private int size;
    //коэффициент расширения для конкретного множества
    private final float loadFactor;

    @SuppressWarnings("unchecked")
    public MyHashSet(){
        //создаем массив
        this.table=(Node<E>[]) new Node[DEFAULT_INITIAL_CAPACITY];
        this.loadFactor=DEFAULT_LOAD_FACTOR;
        this.size=0;
    }

    private int hash(Object key){
        //определяем ячейку для элемента через hash
        if (key==null) {
            return 0;
        }
        return (key.hashCode() & Integer.MAX_VALUE) % table.length;
    }

    @SuppressWarnings("unchecked")
    private void resize(){
        //запоминаем старый массив, увеличиваем и переписываем
        Node<E>[] oldTable=table;
        table=(Node<E>[]) new Node[oldTable.length*2];
        size=0;

        for(Node<E> head:oldTable){
            Node<E> current=head;
            while(current != null){
                add(current.value);
                current=current.next;
            }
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
        @SuppressWarnings("unchecked")
        Node<E>[] newTable=(Node<E>[]) new Node[DEFAULT_INITIAL_CAPACITY];
        table=newTable;
        size=0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean add(E e){
        //добавляем элемент, если такого еще нет
        if (size >= table.length*loadFactor){
            resize();
        }

        //хеш-код для нового элемента
        int index=hash(e);
        Node<E> current=table[index];

        //находим его ячейку, доходим до конца и сравниваем элементы

        while(current !=null){
            if (e==null){
                if (current.value==null){
                    return false;
                }
            } else if(e.equals(current.value)){
                return false;
            }
            current=current.next;
        }

        table[index]=new Node<>(e, table[index]);
        size++;
        return true;
    }

    @Override
    //есть ли элемент в множестве
    //определяем ячейку и там сравниваем
    public boolean contains(Object o){
        int index = hash(o);
        Node<E> current=table[index];

        while(current !=null){
            if(o==null){
                if (current.value==null){
                    return true;
                }
            } else if(o.equals(current.value)){
                return true;
            }
            current=current.next;
        }
        return false;
    }

    @Override
    //
    public boolean remove(Object o){
        int index=hash(o);
        //current-голова списка в ячейке
        Node<E> current = table[index];
        //ссылка на предыдущий элемент для head null
        Node<E> prev=null;

        while (current!=null){
            boolean matches=false;
            if(o==null){
                if(current.value==null){
                    matches=true;
                }
            } else if(o.equals(current.value)){
                matches=true;
            }

            if(matches){
                //сдвигаем голову на следующий элемент
                if(prev==null){
                    table[index]=current.next;
                } else {
                    //ссылку next для prev меняем на узел после текущего
                    prev.next=current.next;
                }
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
        if(size==0){
            return "[]";
        }

        StringBuilder sb=new StringBuilder();
        sb.append('[');

        boolean first=true;
        for (Node<E> head:table){
            Node<E> current=head;
            while(current != null){
                if (!first){
                    sb.append(", ");
                }
                sb.append(current.value);
                first=false;
                current=current.next;
            }
        }

        sb.append(']');
        return sb.toString();
    }

    @Override
    public Iterator<E> iterator() {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public Object[] toArray() {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public <T> T[] toArray(T[] a) {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException("Метод не обязателен по ТЗ");
    }
}
