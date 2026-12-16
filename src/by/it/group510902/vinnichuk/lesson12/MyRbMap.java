package by.it.group510902.vinnichuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
//каждый узел или красный или черный
//корень всегда черный
//все пустые ссылки-черные
//у красного узла дети черные(нельзя 2 красных подряд)
//справа и слева одинаковое количество черных

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        boolean color;
        Node left, right, parent;

        Node(int key, String value, boolean color, Node parent) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    public MyRbMap() {
    }

    //проверка на null, в colorOf если null, то черное
    private boolean colorOf(Node p) {
        return p == null ? BLACK : p.color;
    }

    private Node parentOf(Node p) {
        return p == null ? null : p.parent;
    }

    private void setColor(Node p, boolean c) {
        if (p != null) p.color = c;
    }

    private Node leftOf(Node p) {
        return p == null ? null : p.left;
    }

    private Node rightOf(Node p) {
        return p == null ? null : p.right;
    }

    private void rotateLeft(Node p) {
        if (p != null) {
            Node r = p.right;
            p.right = r.left;
            if (r.left != null) r.left.parent = p;
            r.parent = p.parent;
            if (p.parent == null) root = r;
            else if (p.parent.left == p) p.parent.left = r;
            else p.parent.right = r;
            r.left = p;
            p.parent = r;
        }
    }

    private void rotateRight(Node p) {
        if (p != null) {
            Node l = p.left;
            p.left = l.right;
            if (l.right != null) l.right.parent = p;
            l.parent = p.parent;
            if (p.parent == null) root = l;
            else if (p.parent.right == p) p.parent.right = l;
            else p.parent.left = l;
            l.right = p;
            p.parent = l;
        }
    }

    private void fixAfterInsertion(Node x) {
        //пока текущий узел не корень и родитель красный, смотрим на брата родителя
        x.color = RED;
        while (x != null && x != root && x.parent.color == RED) {
            if (parentOf(x) == leftOf(parentOf(parentOf(x)))) {
                Node y = rightOf(parentOf(parentOf(x)));
                //дядя-красный, родитель и дядя-черные, дед-красный и с него проверяем выше
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } //дядя-черный, если есть правый ребенок левого родителя(зигзаг), то rotateleft
                else {
                    if (x == rightOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateLeft(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateRight(parentOf(parentOf(x)));
                }
            }
            //затем родитель-черный, дед-красный и вокруг деда-rotateright
            else {
                Node y = leftOf(parentOf(parentOf(x)));
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } else {
                    if (x == leftOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateRight(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateLeft(parentOf(parentOf(x)));
                }
            }
        }
        //корень-черный
        if (root != null) root.color = BLACK;
    }

    //восстановление черного
    private void fixAfterDeletion(Node x) {
        while (x != root && colorOf(x) == BLACK) {
            if (x == leftOf(parentOf(x))) {
                //брат sib красный: красим брата в чёрный, родителя в красный и делаем поворот
                Node sib = rightOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateLeft(parentOf(x));
                    sib = rightOf(parentOf(x));
                }
                //брат sib чёрный и оба его ребёнка чёрные: красим брата в красный
                //переходим на родителя (x = parentOf(x))
                if (colorOf(leftOf(sib)) == BLACK && colorOf(rightOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                } else {
                    if (colorOf(rightOf(sib)) == BLACK) {
                        setColor(leftOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateRight(sib);
                        sib = rightOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(rightOf(sib), BLACK);
                    rotateLeft(parentOf(x));
                    x = root;
                }
            }
            //брат sib чёрный, его левый ребёнок красный, а правый чёрный
            //перекрашиваем их и делаем малый поворот вокруг брата
            else {
                Node sib = leftOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateRight(parentOf(x));
                    sib = leftOf(parentOf(x));
                }
                if (colorOf(rightOf(sib)) == BLACK && colorOf(leftOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                }
                //брат sib чёрный, а его правый (внешний) ребёнок красный: перекрашиваем брата в цвет родителя, родителя и правого племянника в чёрный
                //делаем поворот вокруг родителя
                else {
                    if (colorOf(leftOf(sib)) == BLACK) {
                        setColor(rightOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateLeft(sib);
                        sib = leftOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(leftOf(sib), BLACK);
                    rotateRight(parentOf(x));
                    x = root;
                }
            }
        }
        setColor(x, BLACK);
    }

    private Node getNode(int key) {
        Node p = root;
        while (p != null) {
            if (key == p.key) return p;
            else if (key < p.key) p = p.left;
            else p = p.right;
        }
        return null;
    }

    //поиск следующего и предыдущего по величине элемента
    private Node successor(Node t) {
        if (t == null) return null;
        else if (t.right != null) {
            Node p = t.right;
            while (p.left != null) p = p.left;
            return p;
        } else {
            Node p = t.parent;
            Node ch = t;
            while (p != null && ch == p.right) {
                ch = p;
                p = p.parent;
            }
            return p;
        }
    }

    private Node predecessor(Node t) {
        if (t == null) return null;
        else if (t.left != null) {
            Node p = t.left;
            while (p.right != null) p = p.right;
            return p;
        } else {
            Node p = t.parent;
            Node ch = t;
            while (p != null && ch == p.left) {
                ch = p;
                p = p.parent;
            }
            return p;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return getNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        Node p = root;
        if (p != null) {
            while (p.left != null) p = p.left;
            while (p != null) {
                if (value == null && p.value == null) return true;
                if (value != null && value.equals(p.value)) return true;
                p = successor(p);
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node p = getNode((Integer) key);
        return p == null ? null : p.value;
    }

    @Override
    public String put(Integer key, String value) {
        //если дерево пустое, то корень черный
        if (key == null) throw new NullPointerException();
        Node t = root;
        if (t == null) {
            root = new Node(key, value, BLACK, null);
            size = 1;
            return null;
        }
        Node parent;
        int cmp;
        //если есть, просто перезаписываем
        do {
            parent = t;
            cmp = key.compareTo(t.key);
            if (cmp < 0) t = t.left;
            else if (cmp > 0) t = t.right;
            else {
                String oldValue = t.value;
                t.value = value;
                return oldValue;
            }
        } while (t != null);

        //новый узел всегда красный
        Node e = new Node(key, value, RED, parent);
        if (cmp < 0) parent.left = e;
        else parent.right = e;
        //но если родитель тоже оказался красным вызываем fix..
        fixAfterInsertion(e);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node p = getNode((Integer) key);
        if (p == null) return null;
        String oldValue = p.value;
        deleteNode(p);
        return oldValue;
    }

    private void deleteNode(Node p) {
        size--;
        //2 ребенка, находим преемника(мин в правом поддереве)
        //копируем его в p, удаляем узел s
        if (p.left != null && p.right != null) {
            Node s = successor(p);
            p.key = s.key;
            p.value = s.value;
            p = s;
        }

        //1 ребенок, он становится на место родителя(p)
        //если p был черный, то вызываем fix.
        Node replacement = (p.left != null ? p.left : p.right);
        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) root = replacement;
            else if (p == p.parent.left) p.parent.left = replacement;
            else p.parent.right = replacement;

            p.left = p.right = p.parent = null;
            if (p.color == BLACK) fixAfterDeletion(replacement);
        } else if (p.parent == null) {
            root = null;
        }
        //у p нет детей, если был черный, то чиним баланс и потом отрезаем
        else {
            if (p.color == BLACK) fixAfterDeletion(p);
            if (p.parent != null) {
                if (p == p.parent.left) p.parent.left = null;
                else if (p == p.parent.right) p.parent.right = null;
                p.parent = null;
            }
        }
    }
    //спуск до упора влево(мин) или вправо(макс)
    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node p = root;
        while (p.left != null) p = p.left;
        return p.key;
    }
    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node p = root;
        while (p.right != null) p = p.right;
        return p.key;
    }
    //обходят слева и переносят только если строго меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException();
        MyRbMap subMap = new MyRbMap();
        Node p = root;
        if (p != null) {
            while (p.left != null) p = p.left;
            while (p != null) {
                if (p.key < toKey) {
                    subMap.put(p.key, p.value);
                }
                p = successor(p);
            }
        }
        return subMap;
    }
    //обходят слева и переносят если больше или равны fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException();
        MyRbMap subMap = new MyRbMap();
        Node p = root;
        if (p != null) {
            while (p.left != null) p = p.left;
            while (p != null) {
                if (p.key >= fromKey) {
                    subMap.put(p.key, p.value);
                }
                p = successor(p);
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
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}