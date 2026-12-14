package by.it.group510902.vinnichuk.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
//бинарное дерево поиска, слева меньше корня, справа больше
//высоты левого и правого поддерева у любого узла отличаются не более чем на 1
public class MyAvlMap implements Map<Integer, String>{
    private static class Node{
        //новый узел - это лист
        int key;
        String value;
        int height; //высота поддерева с корнем в этом узле
        Node left;
        Node right;

        Node(int key, String value){
            //все изначально листья
            this.key=key;
            this.value=value;
            this.height=1;
        }
    }

    private Node root;
    private int size; //число пар
    //высота у пустого места 0, иначе берем сохраненную высоту
    private int height(Node node){
        return node==null ? 0 : node.height;
    }
    //баланс=высота левого-правого
    //если положительный, то перекос влево, отрицательный-вправо (можно -1,0,1)
    private int getBalance(Node node){
        return node==null ? 0 : height(node.left)- height(node.right);
    }

    private void updateHeight(Node node){
        if (node != null){
            //высота узла=1+высота более высокого ребенка
            node.height=1+Math.max(height(node.left), height(node.right));
        }
    }
    //правый поворот
    //левый ребенок(x) становится узлом, а узел становится правым ребенком
    //слева у него бывшее правое поддерево
    private Node rotateRight(Node y){
        Node x=y.left;
        Node T2=x.right;

        x.right=y;
        y.left=T2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }
    //левый поворот
    //правый ребенок наверх, узел-левый ребенок
    //левое поддерево становится правым
    private Node rotateLeft(Node x){
        Node y=x.right;
        Node T2=y.left;

        y.left=x;
        x.right=T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node node){
        //пустое чинить не надо
        if(node==null) return null;
        //обновляем высоту
        updateHeight(node);
        int balance =getBalance(node);
        //слева слишком высоко, и перекос продолжается влево
        //только правый поворот
        if (balance>1 && getBalance(node.left)>=0){
            return rotateRight(node);
        }
        //внутри левого ребенка перекос вправо
        //сначала левый, потом правый
        if(balance>1&&getBalance(node.left)<0){
            node.left=rotateLeft(node.left);
            return rotateRight(node);
        }
        //право высоко, перекос вправо
        //только левый
        if(balance<-1&& getBalance(node.right)<=0){
            return rotateLeft(node);
        }
        //внутри правого ребенка перекос влево
        //право, потом лево
        if (balance<-1&&getBalance(node.right)>0){
            node.right=rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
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
        root=null;
        size=0;
    }

    //переданный ключ integer, ищем узел(выводим либо его значение)
    @Override
    public String get(Object key){
        //только integer
        if (!(key instanceof Integer)) return null;
        Node node=getNotNode((Integer) key);
        return node==null ? null : node.value;
    }

    //либо да/нет для узла
    @Override
    public boolean containsKey(Object key){
        if (!(key instanceof Integer)) return false;
        return getNotNode((Integer) key) != null;
    }

    //поиск узла
    private Node getNotNode(int key){
        //идем с корня
        Node current=root;
        while(current != null){
            //равно: нашли
            if (key==current.key){
                return current;
                //меньше-идем влево
            } else if (key<current.key){
                current=current.left;
                //больше-идем вправо
            } else {
                current=current.right;
            }
        }
        return null;
    }

    @Override
    //если ключ новый, то null, если был, то перезаписываем и возвращаем старое значение
    public String put(Integer key, String value){
        if (key==null) throw new NullPointerException("Ключ не может быть null");

        String[] oldValue=new String[1];
        int prevSize=size;
        root=put(root,key,value,oldValue);

        if(size>prevSize){
            return null;
        }
        return oldValue[0];
    }

    //мы дошли до null, значит нет ключа-новый лист, size ++, возвращаем наверх
    private Node put(Node node, int key, String value, String[] oldValue){
        if(node==null){
            size++;
            return new Node(key, value);
        }

        if(key<node.key){
            node.left=put(node.left, key, value, oldValue);
        } else if(key>node.key){
            node.right=put(node.right, key, value, oldValue);
        } else {
            //совпало-старое записываем в массив, записываем новое, без балансировки
            oldValue[0]=node.value;
            node.value=value;
            return node;
        }

        return balance(node);
    }

    @Override
    //удаление элемента
    //если размер дерева уменьшился, то возвращает удаленное значение
    public String remove(Object key){
        if (!(key instanceof Integer)) return null;

        String[] oldValue=new String[1];
        int prevSize=size;

        root=remove(root, (Integer) key, oldValue);
        if(size<prevSize){
            return oldValue[0];
        }
        return null;
    }

    private Node remove(Node node, int key, String[] oldValue){
        //ищем узел для удаления
        if (node==null) return null;

        if(key<node.key){
            node.left=remove(node.left, key, oldValue);
            } else if (key>node.key){
            node.right=remove(node.right, key, oldValue);
        } else {
            //узел найден-совпало
            oldValue[0]=node.value;
            size--;

            //если ребенка нет, то просто null
            //если есть, то он становится на его место
            if(node.left==null || node.right==null){
                node=(node.left !=null)? node.left : node.right;
            }
            //два ребенка: находим самый маленький узел(один раз направо и до упора налево)
            //ставим на место старого, увеличиваем размер(тк потом уменьшится), удаляем его из правого поддерева
            else {
                Node temp=minValueNode(node.right);
                node.key=temp.key;
                node.value=temp.value;
                size++;
                node.right=remove(node.right, temp.key, new String[1]);
            }
        }
        //балансировка
        return balance(node);
    }
    //идем влево до упора, самый левый-минимум
    private Node minValueNode(Node node){
        Node current=node;
        while(current.left != null){
            current=current.left;
        }
        return current;
    }

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderTraversal(root, sb);
        // удаляем последнюю лишнюю запятую и пробел ", "
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    //сначала левое поддерево, потом узел, потом правое
    private void inOrderTraversal(Node node, StringBuilder sb){
        if (node != null){
            inOrderTraversal(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrderTraversal(node.right, sb);
        }
    }
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
