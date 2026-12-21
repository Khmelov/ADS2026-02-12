package by.it.group510902.omelkovich.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right, parent;
        boolean red = true;

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    private boolean isRed(Node n) {
        return n != null && n.red;
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node n = root;
        while (n != null) {
            if (k < n.key) n = n.left;
            else if (k > n.key) n = n.right;
            else return n;
        }
        return null;
    }

    private Node minNode(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node maxNode(Node n) {
        while (n.right != null) n = n.right;
        return n;
    }

    private Node successor(Node n) {
        if (n.right != null) return minNode(n.right); //следующий узел по возрастанию ключей
        Node p = n.parent;
        while (p != null && n == p.right) {
            n = p;
            p = p.parent;
        }
        return p;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void fixAfterInsert(Node x) {
        while (x != root && x.parent.red) {
            Node parent = x.parent;
            Node grand = parent.parent;
            if (parent == grand.left) {
                Node uncle = grand.right;
                if (isRed(uncle)) {                  // случай 1
                    parent.red = false;
                    uncle.red = false;
                    grand.red = true;
                    x = grand;
                } else {
                    if (x == parent.right) {         // случай 2
                        x = parent;
                        rotateLeft(x);
                        parent = x.parent;
                    }
                    parent.red = false;              // случай 3
                    grand.red = true;
                    rotateRight(grand);
                }
            } else {                                 // зеркальные случаи
                Node uncle = grand.left;
                if (isRed(uncle)) {
                    parent.red = false;
                    uncle.red = false;
                    grand.red = true;
                    x = grand;
                } else {
                    if (x == parent.left) {
                        x = parent;
                        rotateRight(x);
                        parent = x.parent;
                    }
                    parent.red = false;
                    grand.red = true;
                    rotateLeft(grand);
                }
            }
        }
        root.red = false;                            // корень всегда чёрный
    }

    private void fixAfterDelete(Node x) {
        while (x != root && !isRed(x)) {
            Node parent = x.parent;
            if (x == parent.left) {
                Node sib = parent.right;
                if (isRed(sib)) {                    // случай 1
                    sib.red     = false;
                    parent.red = true;
                    rotateLeft(parent);
                    sib = parent.right;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {   // случай 2
                    sib.red = true;
                    x = parent;
                } else {
                    if (!isRed(sib.right)) {         // случай 3
                        sib.left.red = false;
                        sib.red = true;
                        rotateRight(sib);
                        sib = parent.right;
                    }
                    sib.red = parent.red;            // случай 4
                    parent.red = false;
                    sib.right.red = false;
                    rotateLeft(parent);
                    x = root;
                }
            } else {                                 // зеркальные случаи
                Node sib = parent.left;
                if (isRed(sib)) {
                    sib.red = false;
                    parent.red = true;
                    rotateRight(parent);
                    sib = parent.left;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {
                    sib.red = true;
                    x = parent;
                } else {
                    if (!isRed(sib.left)) {
                        sib.right.red = false;
                        sib.red = true;
                        rotateLeft(sib);
                        sib = parent.left;
                    }
                    sib.red = parent.red;
                    parent.red = false;
                    sib.left.red = false;
                    rotateRight(parent);
                    x = root;
                }
            }
        }
        x.red = false;
    }

    private void deleteNode(Node p) {
        size--;
        if (p.left != null && p.right != null) {     // два ребёнка: берём данные преемника
            Node s = minNode(p.right);
            p.key = s.key;
            p.value = s.value;
            p = s;                                   // удаляем преемника
        }
        Node child = p.left != null ? p.left : p.right;
        if (child != null) {
            child.parent = p.parent;
            if (p.parent == null) root = child;
            else if (p == p.parent.left) p.parent.left = child;
            else p.parent.right = child;
            p.left = p.right = p.parent = null;
            if (!p.red) fixAfterDelete(child);
        } else if (p.parent == null) {
            root = null;                             // удалили единственный узел
        } else {
            if (!p.red) fixAfterDelete(p);           // балансируем, пока p ещё в дереве
            if (p.parent != null) {
                if (p == p.parent.left) p.parent.left = null;
                else if (p == p.parent.right) p.parent.right = null;
                p.parent = null;
            }
        }
    }

    private MyRbMap copyRange(Integer from, Integer to) {
        MyRbMap result = new MyRbMap();
        if (root == null) return result;
        for (Node n = minNode(root); n != null; n = successor(n)) {
            if (from != null && n.key < from) continue;
            if (to != null && n.key >= to) break;
            result.put(n.key, n.value);
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        if (root != null) {
            for (Node n = minNode(root); n != null; n = successor(n)) {
                if (sb.length() > 1) sb.append(", ");
                sb.append(n.key).append('=').append(n.value);
            }
        }
        return sb.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        if (root == null) {
            root = new Node(key, value, null);
            root.red = false;
            size = 1;
            return null;
        }
        Node n = root;
        Node parent = null;
        while (n != null) {
            parent = n;
            if (key < n.key) n = n.left;
            else if (key > n.key) n = n.right;
            else {
                String old = n.value;
                n.value = value;
                return old;
            }
        }
        Node fresh = new Node(key, value, parent);
        if (key < parent.key) parent.left = fresh;
        else parent.right = fresh;
        size++;
        fixAfterInsert(fresh);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = findNode(key);
        if (n == null) return null;
        String old = n.value;
        deleteNode(n);
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        if (root == null) return false;
        for (Node n = minNode(root); n != null; n = successor(n)) {
            if (value == null ? n.value == null : value.equals(n.value)) return true;
        }
        return false;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return copyRange(null, toKey);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return copyRange(fromKey, null);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        return minNode(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        return maxNode(root).key;
    }

    /////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////////////////////

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return copyRange(fromKey, toKey); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
