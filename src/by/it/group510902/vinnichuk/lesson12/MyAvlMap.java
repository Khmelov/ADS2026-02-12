package by.it.group510902.vinnichuk.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
public class MyAvlMap implements Map<Integer, String>{
    private static class Node{
        int key;
        String value;
        int height;
        Node left;
        Node right;

        Node(int key, String value){
            this.key=key;
            this.value=value;
            this.height=1;
        }
    }

    private Node root;
    private int size;

    private int height(Node node){
        return node==null ? 0 : node.height;
    }

    private int getBalance(Node node){
        return node==null ? 0 : height(node.left)- height(node.right);
    }

    private void updateHeight(Node node){
        if (node != null){
            node.height=1+Math.max(height(node.left), height(node.right));
        }
    }

    private Node rotateRight(Node y){
        Node x=y.left;
        Node T2=x.right;

        x.right=y;
        y.left=T2;

        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x){
        Node y=x.right;
        Node T2=y.left;

        y.left=x;
        x.right=T2;
        return y;
    }

    private Node balance(Node node){
        if(node==null) return null;
        updateHeight(node);
        int balance =getBalance(node);

        if (balance>1 && getBalance(node.left)>=0){
            return rotateRight(node);
        }

        if(balance>1&&getBalance(node.left)<0){
            node.left=rotateLeft(node.left);
            return rotateRight(node);
        }

        if(balance<-1&& getBalance(node.right)<=0){
            return rotateLeft(node);
        }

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

    @Override
    public String get(Object key){
        if (!(key instanceof Integer)) return null;
        Node node=getNotNode((Integer) key);
        return node==null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key){
        if (!(key instanceof Integer)) return false;
        return getNotNode((Integer) key) != null;
    }

    private Node getNotNode(int key){
        Node current=root;
        while(current != null){
            if (key==current.key){
                return current;
            } else if (key<current.key){
                current=current.left;
            } else {
                current=current.right;
            }
        }
        return null;
    }

    @Override
    public String put(Integer key, String value){
        if (key==null) throw new NullPointerException("Ключ не может быть null");

        String[] oldvalue=new String[1];
        int prevSize=size;
        root=put(root,key,value,oldvalue);

        if(size>prevSize){
            return null;
        }
        return oldvalue[0];
    }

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
            oldValue[0]=node.value;
            node.value=value;
            return node;
        }

        return balance(node);
    }

    @Override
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
        if (node==null) return null;

        if(key<node.key){
            node.left=remove(node.left, key, oldValue);
            } else if (key>node.key){
            node.right=remove(node.right, key, oldValue);
        } else {
            //узел не найден
            oldValue[0]=node.value;
            size--;

            if(node.left==null || node.right==null){
                node=(node.left !=null)? node.left : node.right;
            } else {
                Node temp=minValueNode(node.right);
                node.key=temp.key;
                node.value=temp.value;
                size++;
                node.right=remove(node.right, temp.key, new String[1]);
            }
        }
        return balance(node);
    }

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
