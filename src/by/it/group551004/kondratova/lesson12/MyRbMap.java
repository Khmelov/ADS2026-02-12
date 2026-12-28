package by.it.group551004.kondratova.lesson12;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    // ==================== Rotations ====================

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

    private boolean isRed(Node n) {
        return n != null && n.color == RED;
    }

    // ==================== Insert fixup ====================

    private void fixInsert(Node z) {
        while (z.parent != null && isRed(z.parent)) {
            Node p = z.parent;
            Node g = p.parent;
            if (p == g.left) {
                Node uncle = g.right;
                if (isRed(uncle)) {
                    p.color = BLACK;
                    uncle.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == p.right) {
                        z = p;
                        rotateLeft(z);
                        p = z.parent;
                    }
                    p.color = BLACK;
                    g.color = RED;
                    rotateRight(g);
                }
            } else {
                Node uncle = g.left;
                if (isRed(uncle)) {
                    p.color = BLACK;
                    uncle.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == p.left) {
                        z = p;
                        rotateRight(z);
                        p = z.parent;
                    }
                    p.color = BLACK;
                    g.color = RED;
                    rotateLeft(g);
                }
            }
        }
        root.color = BLACK;
    }

    // ==================== Delete helpers ====================

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node minimum(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private void fixDelete(Node x, Node parent) {
        while (x != root && (x == null || x.color == BLACK)) {
            if (parent != null && x == parent.left) {
                Node w = parent.right;
                if (isRed(w)) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    w = parent.right;
                }
                if ((w.left == null || w.left.color == BLACK) &&
                        (w.right == null || w.right.color == BLACK)) {
                    if (w != null) w.color = RED;
                    x = parent;
                    parent = parent.parent;
                } else {
                    if (w.right == null || w.right.color == BLACK) {
                        if (w.left != null) w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = parent.right;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    if (w.right != null) w.right.color = BLACK;
                    rotateLeft(parent);
                    x = root;
                    parent = null;
                }
            } else if (parent != null) {
                Node w = parent.left;
                if (isRed(w)) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    w = parent.left;
                }
                if ((w.right == null || w.right.color == BLACK) &&
                        (w.left == null || w.left.color == BLACK)) {
                    if (w != null) w.color = RED;
                    x = parent;
                    parent = parent.parent;
                } else {
                    if (w.left == null || w.left.color == BLACK) {
                        if (w.right != null) w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = parent.left;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    if (w.left != null) w.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                    parent = null;
                }
            } else {
                break;
            }
        }
        if (x != null) x.color = BLACK;
    }

    // ==================== Map basics ====================

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return true;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return false;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return cur.value;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        Node parent = null;
        Node cur = root;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                return old;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        Node z = new Node(key, value, RED);
        z.parent = parent;
        if (parent == null) root = z;
        else if (cmp < 0) parent.left = z;
        else parent.right = z;
        size++;
        fixInsert(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node z = root;
        while (z != null) {
            int cmp = k.compareTo(z.key);
            if (cmp == 0) break;
            z = cmp < 0 ? z.left : z.right;
        }
        if (z == null) return null;

        String old = z.value;
        Node y = z;
        Node x;
        Node xParent;
        boolean yOriginalColor = y.color;

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                if (x != null) x.parent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        if (yOriginalColor == BLACK) {
            fixDelete(x, xParent);
        }
        size--;
        return old;
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (java.util.Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // ==================== SortedMap extras ====================

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        return minimum(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    /** TreeMap.headMap(toKey): граница НЕ включается. */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        headHelper(root, toKey, result);
        return result;
    }

    private void headHelper(Node n, Integer toKey, MyRbMap result) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {              // < 0 — как TreeMap.headMap
            headHelper(n.left, toKey, result);
            result.put(n.key, n.value);
            headHelper(n.right, toKey, result);
        } else {
            headHelper(n.left, toKey, result);
        }
    }

    /** TreeMap.tailMap(fromKey): граница ВКЛЮЧАЕТСЯ. */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        tailHelper(root, fromKey, result);
        return result;
    }

    private void tailHelper(Node n, Integer fromKey, MyRbMap result) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {           // ✅ >= 0 — как TreeMap.tailMap
            tailHelper(n.left, fromKey, result);
            result.put(n.key, n.value);
            tailHelper(n.right, fromKey, result);
        } else {
            tailHelper(n.right, fromKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inorder(n.right, sb);
    }
}