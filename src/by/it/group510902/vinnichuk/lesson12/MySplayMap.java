package by.it.group510902.vinnichuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
//расширяющееся дерево поиска
//ни высоты, ни цвета, но слева меньше, справа больше
//при любом обращении к элементу он идет вверх в корень
public class MySplayMap implements NavigableMap<Integer, String>{

    private static class Node{
        int key;
        String value;
        Node left, right, parent; //добавляется родитель

        Node (int key, String value, Node parent){
            this.key=key;
            this.value=value;
            this.parent=parent;
        }
    }

    private Node root;
    private int size;

    public MySplayMap(){
    }

    //узел x-влево вниз, а на его место правый сосед
    private void rotateLeft(Node x){
        Node y= x.right;
        if (y!=null){
            x.right=y.left;
            if (y.left != null) y.left.parent=x;
            y.parent=x.parent;
            if (x.parent==null) root=y;
            else if (x==x.parent.left) x.parent.left=y;
            else x.parent.right=y;
            y.left=x;
            x.parent=y;
        }
    }

    //узел x-вправо вниз, а на его место левый сосед
    private void rotateRight(Node x){
        Node y=x.left;
        if (y !=null){
            x.left=y.right;
            if (y.right!=null) y.right.parent=x;
            y.parent=x.parent;
            if (x.parent==null) root=y;
            else if (x==x.parent.left) x.parent.left=y;
            else x.parent.right=y;
            y.right=x;
            x.parent=y;
        }
    }

    private void splay(Node x){
        while (x.parent !=null){
            Node p=x.parent; //родитель x
            Node g=p.parent; //родитель родителя(дедушка)
            //дед нет, родитель-корень
            //поворот вокруг родителя-x корень
            if (g==null){
                if (x==p.left) rotateRight(p);
                else rotateLeft(p);
                //оба левые или оба правые
                //сначала поворачиваем дед, потом родитель в ту же сторону
            } else if (x==p.left && p==g.left){
                rotateRight(g);
                rotateRight(p);
            } else if (x==p.right && p==g.right){
                rotateLeft(g);
                rotateLeft(p);
                //сначала родителя, потом деда в противоположную
            } else if (x==p.right && p==g.left){
                rotateLeft(p);
                rotateRight(g);
            } else {
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }

    //ищем узел обычным спуском, если нашли - тянем вверх
    //если не нашли, то тянем в корень последний посещенный и null
    private Node findNode(int key){
        Node p=root;
        Node last=null;
        while (p != null){
            last=p;
            if (key==p.key){
                splay(p);
                return p;
            } else if (key<p.key){
                p=p.left;
            } else {
                p=p.right;
            }
        }
        if (last != null) splay(last);
        return null;
    }

    //поиск следующего по возрастанию элемента
    //либо в упор влево у правого поддерева
    //либо поднимаемся наверх пока не будет шага "вправо-влево"
    private Node successor(Node t){
        if (t==null) return null;
        else if (t.right != null){
            Node p=t.right;
            while (p.left != null) p=p.left;
            return p;
        } else {
            Node p=t.parent;
            Node ch=t;
            while (p != null && ch==p.right){
                ch=p;
                p=p.parent;
            }
            return p;
        }
    }

    //поиск предыдущего (меньшего) элемента
    private Node predecessor(Node t){
        if (t==null) return null;
        else if (t.left !=null){
            Node p=t.left;
            while (p.right != null) p=p.right;
            return p;
        } else {
            Node p=t.parent;
            Node ch=t;
            while (p != null && ch==p.left){
                ch=p;
                p=p.parent;
            }
            return p;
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
        root=null;
        size=0;
    }

    @Override
    public boolean containsKey(Object key){
        if (!(key instanceof Integer )) return false;
        return findNode((Integer) key) !=null;
    }

    @Override
    public boolean containsValue(Object value){
        Node p=root;
        if (p==null) return false;
        while (p.left != null) p=p.left;
        while (p != null){
            if (value ==null && p.value==null) return true;
            if (value != null && value.equals(p.value)) return true;
            p=successor(p);
        }
        return false;
    }

    @Override
    public String get(Object key){
        if (!(key instanceof Integer)) return null;
        Node p=findNode((Integer) key);
        return p==null ? null : p.value;
    }

    @Override
    //вставка через findNode, если есть, то он сам становится в корень
    //если нет, то добавляем и прогоняем через splay
    public String put(Integer key, String value){
        if (key==null) throw new NullPointerException();
        Node p=findNode(key);
        if (p!=null){
            String old=p.value;
            p.value=value;
            return old;
        }
        Node t=root;
        if (t==null){
            root=new Node(key, value, null);
            size=1;
            return null;
        }
        Node parent=null;
        Node curr=root;
        int cmp=0;
        while (curr !=null){
            parent=curr;
            cmp=key.compareTo(curr.key);
            if (cmp<0) curr=curr.left;
            else curr=curr.right;
        }
        Node e=new Node(key, value, parent);
        if (cmp<0) parent.left=e;
        else parent.right=e;
        splay(e);
        size++;
        return null;
    }

    @Override
    public String remove(Object key){
        if (!(key instanceof Integer)) return null;
        Node p=findNode((Integer) key);
        if (p==null) return null;
        String old=p.value;
        deleteNode(p);
        return old;
    }

    //удаление узла, если нет 1 поддерева-оставшееся становится корнем
    //идем в левом поддереве до упора вправо, он становится корнем
    //приклеиваем обратно правое поддерево
    private void deleteNode(Node p){
        splay(p);
        size--;
        if (p.left==null){
            root=p.right;
            if (root!=null) root.parent=null;
        } else if (p.right==null){
            root=p.left;
            if (root!=null) root.parent=null;
        } else {
            Node leftSubtree=p.left;
            leftSubtree.parent=null;
            Node maxLeft=leftSubtree;
            while (maxLeft.right !=null) maxLeft=maxLeft.right;
            root=leftSubtree;
            splay(maxLeft);
            root.right=p.right;
            if (p.right !=null) p.right.parent=root;
        }
    }

    //спускаются до упора к макс или мин, подтягивают корень и возвращают ключ
    @Override
    public Integer firstKey(){
        if (root==null) throw new NoSuchElementException();
        Node p=root;
        while (p.left != null) p=p.left;
        splay(p);
        return p.key;
    }

    @Override
    public Integer lastKey(){
        if (root==null) throw new NoSuchElementException();
        Node p=root;
        while (p.right !=null) p=p.right;
        splay(p);
        return p.key;
    }

    //наибольший ключ, кот строго меньше key
    //если текущий меньше-запоминанем и идем вправо, иначе влево
    @Override
    public Integer lowerKey(Integer key){
        if (key==null) throw new NullPointerException();
        Node p=root;
        Node candidate=null;
        while (p !=null){
            if (p.key<key){
                candidate=p;
                p=p.right;
            } else {
                p=p.left;
            }
        }
        if (candidate !=null){
            splay(candidate);
            return candidate.key;
        }
        return null;
    }

    //меньше или равно
    @Override
    public Integer floorKey(Integer key){
        if (key==null) throw new NullPointerException();
        Node p=root;
        Node candidate=null;
        while (p != null){
            if (p.key <= key){
                candidate=p;
                p=p.right;
            } else {
                p=p.left;
            }
        }
        if (candidate !=null){
            splay(candidate);
            return candidate.key;
        }
        return null;
    }

    //наименьший ключ, который больше или равен key
    @Override
    public Integer ceilingKey(Integer key){
        if (key==null) throw new NullPointerException();
        Node p=root;
        Node candidate=null;
        while (p != null){
            if (p.key >= key){
                candidate=p;
                p=p.left;
            } else {
                p=p.right;
            }
        }
        if (candidate != null){
            splay(candidate);
            return candidate.key;
        }
        return null;
    }

    //наименьший ключ, который строго больше key
    @Override
    public Integer higherKey(Integer key){
        if (key==null) throw new NullPointerException();
        Node p=root;
        Node candidate=null;
        while (p!=null){
            if (p.key>key){
                candidate=p;
                p=p.left;
            } else {
                p=p.right;
            }
        }
        if (candidate != null){
            splay(candidate);
            return candidate.key;
        }
        return null;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey){
        return headMap(toKey, false);
    }

    //создается новое пустое дерево, находим самый левый и идем оп всем элементам
    //записываются в дерево, если ключ меньше заданного
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive){
        if (toKey==null) throw new NullPointerException();
        MySplayMap subMap=new MySplayMap();
        Node p=root;
        if (p!=null){
            while (p.left != null) p=p.left;
            while (p!= null){
                boolean check=inclusive ? p.key <=toKey :p.key<toKey;
                if (check){
                    subMap.put(p.key, p.value);
                }
                p=successor(p);
            }
        }
        return subMap;
    }


    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey){
        return tailMap(fromKey, true);
    }


    //собираются все элементы, которые больше заданного
    @Override
    public NavigableMap<Integer, String > tailMap(Integer fromKey, boolean inclusive){
        if (fromKey==null) throw new NullPointerException();
        MySplayMap subMap=new MySplayMap();
        Node p=root;
        if (p!=null){
            while (p.left !=null) p=p.left;
            while(p !=null){
                boolean check=inclusive ? p.key >= fromKey : p.key >fromKey;
                if (check){
                    subMap.put(p.key, p.value);
                }
                p=successor(p);
            }
        }
        return subMap;
    }

    @Override
    public String toString() {
        if (root == null) return "{}";
        Node p = root;
        while (p.left != null) p = p.left;
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        boolean hasElements = false;
        while (p != null) {
            sb.append(p.key).append("=").append(p.value).append(", ");
            hasElements = true;
            p = successor(p);
        }
        if (hasElements) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("}");
        return sb.toString();
    }

    @Override public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
