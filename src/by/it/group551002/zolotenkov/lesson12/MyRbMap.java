package by.it.group551002.zolotenkov.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        int key;
        String val;
        Node left;
        Node right;
        Node parent;
        boolean red;

        Node(int key, String val) {
            this.key = key;
            this.val = val;
        }
    }

    private final Node nil = new Node(0, null);
    private Node root;
    private int size;
    private String res;

    public MyRbMap() {
        nil.red = false;
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        root = nil;
        size = 0;
    }


    private Node find(int key) {
        Node node = root;
        while (node != nil) {
            if (key < node.key) node = node.left;
            else if (key > node.key) node = node.right;
            else return node;
        }
        return nil;
    }

    private void leftRot(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == nil) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rightRot(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != nil) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == nil) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        v.parent = u.parent;
    }

    private Node minimum(Node node) {
        while (node.left != nil) node = node.left;
        return node;
    }

    private void fixInsert(Node z) {
        while (z.parent.red) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        leftRot(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rightRot(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rightRot(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    leftRot(z.parent.parent);
                }
            }
        }
        root.red = false;
    }

    private void fixDelete(Node x) {
        while (x != root && !x.red) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    leftRot(x.parent);
                    w = x.parent.right;
                }
                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.right.red) {
                        w.left.red = false;
                        w.red = true;
                        rightRot(w);
                        w = x.parent.right;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.right.red = false;
                    leftRot(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rightRot(x.parent);
                    w = x.parent.left;
                }
                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.left.red) {
                        w.right.red = false;
                        w.red = true;
                        leftRot(w);
                        w = x.parent.left;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.left.red = false;
                    rightRot(x.parent);
                    x = root;
                }
            }
        }
        x.red = false;
    }

    private void delete(Node z) {
        Node x;
        Node y = z;
        boolean yWasRed = y.red;
        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yWasRed = y.red;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }
        if (!yWasRed) fixDelete(x);
    }

    private void appendInOrder(Node node, StringBuilder sb) {
        if (node == nil) return;
        appendInOrder(node.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(node.key).append("=").append(node.val);
        appendInOrder(node.right, sb);
    }

    private boolean hasValue(Node node, Object value) {
        if (node == nil) return false;
        if (value == null ? node.val == null : value.equals(node.val)) return true;
        return hasValue(node.left, value) || hasValue(node.right, value);
    }


   private void collect(Node node, MyRbMap dst, Integer lo, boolean loInc, Integer hi, boolean hiInc) {
        if (node == nil) return;
        collect(node.left, dst, lo, loInc, hi, hiInc);
        boolean okLo = lo == null || node.key > lo || (loInc && node.key == lo);
        boolean okHi = hi == null || node.key < hi || (hiInc && node.key == hi);
        if (okLo && okHi) dst.put(node.key, node.val);
        collect(node.right, dst, lo, loInc, hi, hiInc);
    }

    private MyRbMap range(Integer lo, boolean loInc, Integer hi, boolean hiInc) {
        MyRbMap result = new MyRbMap();
        collect(root, result, lo, loInc, hi, hiInc);
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        appendInOrder(root, sb);
        return sb.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        Node y = nil;
        Node x = root;
        while (x != nil) {
            y = x;
            if (key < x.key) x = x.left;
            else if (key > x.key) x = x.right;
            else {
                String old = x.val;
                x.val = value;
                return old;
            }
        }
        Node z = new Node(key, value);
        z.parent = y;
        z.left = nil;
        z.right = nil;
        z.red = true;
        if (y == nil) root = z;
        else if (key < y.key) y.left = z;
        else y.right = z;
        size++;
        fixInsert(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node z = find((Integer) key);
        if (z == nil) return null;
        res = z.val;
        delete(z);
        size--;
        return res;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = find((Integer) key);
        return node == nil ? null : node.val;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return find((Integer) key) != nil;
    }

    @Override
    public boolean containsValue(Object value) {
        return hasValue(root, value);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = nil;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return range(null, false, toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return range(fromKey, true, null, false);
    }

    @Override
    public Integer firstKey() {
        if (root == nil) throw new NoSuchElementException();
        return minimum(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == nil) throw new NoSuchElementException();
        Node node = root;
        while (node.right != nil) node = node.right;
        return node.key;
    }

    /// /////////////////////////////////////////////  ///
    ///               дальше бога нет                  ///
    /// ////////////////////////////////////////////// ///

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return range(fromKey, true, toKey, false);
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override
    public Set<Integer> keySet() {
        return Set.of();
    }

    @Override
    public Collection<String> values() {
        return List.of();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}