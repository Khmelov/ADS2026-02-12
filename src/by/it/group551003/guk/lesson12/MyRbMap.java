package by.it.group551003.guk.lesson12;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, Node parent, boolean color) {
            this.key = key;
            this.value = value;
            this.parent = parent;
            this.color = color;
        }
    }

    private Node root;
    private int size;
    private final Comparator<? super Integer> comparator;

    public MyRbMap() {
        this.comparator = null;
    }

    public MyRbMap(Comparator<? super Integer> comparator) {
        this.comparator = comparator;
    }

    private int compare(Integer a, Integer b) {
        return comparator != null ? comparator.compare(a, b) : a.compareTo(b);
    }

    private static boolean colorOf(Node n) {
        return n == null ? BLACK : n.color;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        if (root == null) {
            root = new Node(key, value, null, BLACK);
            size = 1;
            return null;
        }
        Node cur = root;
        Node parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = compare(key, cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else {
                String old = cur.value;
                cur.value = value;
                return old;
            }
        }
        Node newNode = new Node(key, value, parent, RED);
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;
        size++;
        fixAfterInsert(newNode);
        return null;
    }

    private void fixAfterInsert(Node x) {
        x.color = RED;
        while (x != null && x != root && x.parent.color == RED) {
            Node p = x.parent;
            Node g = p.parent;
            if (p == g.left) {
                Node u = g.right;
                if (colorOf(u) == RED) {
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    x = g;
                } else {
                    if (x == p.right) {
                        x = p;
                        rotateLeft(x);
                    }
                    x.parent.color = BLACK;
                    x.parent.parent.color = RED;
                    rotateRight(x.parent.parent);
                }
            } else {
                Node u = g.left;
                if (colorOf(u) == RED) {
                    p.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    x = g;
                } else {
                    if (x == p.left) {
                        x = p;
                        rotateRight(x);
                    }
                    x.parent.color = BLACK;
                    x.parent.parent.color = RED;
                    rotateLeft(x.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    private void rotateLeft(Node p) {
        if (p == null) return;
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

    private void rotateRight(Node p) {
        if (p == null) return;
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

    private Node findNode(Integer key) {
        Node cur = root;
        while (cur != null) {
            int cmp = compare(key, cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur;
        }
        return null;
    }

    @Override
    public String remove(Object keyObj) {
        if (keyObj == null) return null;
        Integer key;
        try {
            key = (Integer) keyObj;
        } catch (ClassCastException e) {
            return null;
        }
        Node node = findNode(key);
        if (node == null) return null;
        String old = node.value;
        deleteNode(node);
        size--;
        return old;
    }

    private Node successor(Node t) {
        if (t == null) return null;
        if (t.right != null) {
            Node p = t.right;
            while (p.left != null) p = p.left;
            return p;
        }
        Node p = t.parent;
        Node ch = t;
        while (p != null && ch == p.right) {
            ch = p;
            p = p.parent;
        }
        return p;
    }

    private void deleteNode(Node p) {
        if (p.left != null && p.right != null) {
            Node s = successor(p);
            p.key = s.key;
            p.value = s.value;
            p = s;
        }
        Node replacement = (p.left != null ? p.left : p.right);
        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) root = replacement;
            else if (p == p.parent.left) p.parent.left = replacement;
            else p.parent.right = replacement;
            p.left = p.right = p.parent = null;
            if (p.color == BLACK) fixAfterDelete(replacement);
        } else if (p.parent == null) {
            root = null;
        } else {
            if (p.color == BLACK) fixAfterDelete(p);
            if (p.parent != null) {
                if (p == p.parent.left) p.parent.left = null;
                else p.parent.right = null;
                p.parent = null;
            }
        }
    }

    private void fixAfterDelete(Node x) {
        while (x != root && colorOf(x) == BLACK) {
            if (x == x.parent.left) {
                Node sib = x.parent.right;
                if (colorOf(sib) == RED) {
                    sib.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    sib = x.parent.right;
                }
                if (colorOf(sib.left) == BLACK && colorOf(sib.right) == BLACK) {
                    sib.color = RED;
                    x = x.parent;
                } else {
                    if (colorOf(sib.right) == BLACK) {
                        sib.left.color = BLACK;
                        sib.color = RED;
                        rotateRight(sib);
                        sib = x.parent.right;
                    }
                    sib.color = x.parent.color;
                    x.parent.color = BLACK;
                    sib.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node sib = x.parent.left;
                if (colorOf(sib) == RED) {
                    sib.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    sib = x.parent.left;
                }
                if (colorOf(sib.left) == BLACK && colorOf(sib.right) == BLACK) {
                    sib.color = RED;
                    x = x.parent;
                } else {
                    if (colorOf(sib.left) == BLACK) {
                        sib.right.color = BLACK;
                        sib.color = RED;
                        rotateLeft(sib);
                        sib = x.parent.left;
                    }
                    sib.color = x.parent.color;
                    x.parent.color = BLACK;
                    sib.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    @Override
    public String get(Object keyObj) {
        if (keyObj == null) return null;
        Integer key;
        try {
            key = (Integer) keyObj;
        } catch (ClassCastException e) {
            return null;
        }
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) return false;
        Integer k;
        try {
            k = (Integer) key;
        } catch (ClassCastException e) {
            return false;
        }
        return findNode(k) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        if (Objects.equals(value, n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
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
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap m = new MyRbMap(comparator);
        fillHead(root, toKey, m);
        return m;
    }

    private void fillHead(Node n, Integer toKey, MyRbMap m) {
        if (n == null) return;
        if (compare(n.key, toKey) < 0) {
            fillHead(n.left, toKey, m);
            m.put(n.key, n.value);
            fillHead(n.right, toKey, m);
        } else {
            fillHead(n.left, toKey, m);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap m = new MyRbMap(comparator);
        fillTail(root, fromKey, m);
        return m;
    }

    private void fillTail(Node n, Integer fromKey, MyRbMap m) {
        if (n == null) return;
        if (compare(n.key, fromKey) >= 0) {
            fillTail(n.left, fromKey, m);
            m.put(n.key, n.value);
            fillTail(n.right, fromKey, m);
        } else {
            fillTail(n.right, fromKey, m);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        return sb.append("}").toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        inorder(n.right, sb);
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return comparator;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }
}