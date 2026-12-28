package by.it.group510902.karcheuski.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {

    private Node root;
    private int size;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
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

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if (x == p.left && p == g.left) {
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                rotateLeft(p);
                rotateRight(g);
            } else {
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }


    private Node find(Integer key) {
        Node t = root;
        Node last = null;
        while (t != null) {
            last = t;
            int cmp = key.compareTo(t.key);
            if (cmp < 0) t = t.left;
            else if (cmp > 0) t = t.right;
            else {
                splay(t);
                return t;
            }
        }
        if (last != null) splay(last);
        return null;
    }


    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("null key");
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node t = root;
        Node parent = null;
        int cmp = 0;
        while (t != null) {
            parent = t;
            cmp = key.compareTo(t.key);
            if (cmp < 0) t = t.left;
            else if (cmp > 0) t = t.right;
            else {
                String old = t.value;
                t.value = value;
                splay(t);
                return old;
            }
        }
        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;
        size++;
        splay(newNode);
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer && find((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) return false;
        return containsValueHelper(root, (String) value);
    }

    private boolean containsValueHelper(Node node, String value) {
        if (node == null) return false;
        if (node.value.equals(value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        deleteRoot();
        size--;
        return old;
    }

    private void deleteRoot() {
        if (root.left == null) {
            root = root.right;
            if (root != null) root.parent = null;
        } else if (root.right == null) {
            root = root.left;
            if (root != null) root.parent = null;
        } else {
            Node leftTree = root.left;
            Node rightTree = root.right;
            leftTree.parent = null;
            rightTree.parent = null;
            Node maxLeft = leftTree;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            root = leftTree;
            splay(maxLeft);
            root.right = rightTree;
            rightTree.parent = root;
        }
    }


    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }


    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node t = root;
        while (t.left != null) t = t.left;
        splay(t);
        return t.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node t = root;
        while (t.right != null) t = t.right;
        splay(t);
        return t.key;
    }


    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        addHead(root, toKey, inclusive, result);
        return result;
    }

    private void addHead(Node node, Integer toKey, boolean inc, MySplayMap res) {
        if (node == null) return;
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0 || (inc && cmp == 0)) {
            res.put(node.key, node.value);
            addHead(node.left, toKey, inc, res);
            addHead(node.right, toKey, inc, res);
        } else {
            addHead(node.left, toKey, inc, res);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        addTail(root, fromKey, inclusive, result);
        return result;
    }

    private void addTail(Node node, Integer fromKey, boolean inc, MySplayMap res) {
        if (node == null) return;
        int cmp = node.key.compareTo(fromKey);
        if (cmp > 0 || (inc && cmp == 0)) {
            res.put(node.key, node.value);
            addTail(node.left, fromKey, inc, res);
            addTail(node.right, fromKey, inc, res);
        } else {
            addTail(node.right, fromKey, inc, res);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInc,
                                                Integer toKey, boolean toInc) {
        MySplayMap result = new MySplayMap();
        addSub(root, fromKey, fromInc, toKey, toInc, result);
        return result;
    }

    private void addSub(Node node, Integer from, boolean fi, Integer to, boolean ti, MySplayMap res) {
        if (node == null) return;
        int cf = node.key.compareTo(from);
        int ct = node.key.compareTo(to);
        boolean geFrom = cf > 0 || (fi && cf == 0);
        boolean ltTo = ct < 0 || (ti && ct == 0);
        if (geFrom && ltTo) res.put(node.key, node.value);
        if (cf > 0) addSub(node.left, from, fi, to, ti, res);
        if (ct < 0) addSub(node.right, from, fi, to, ti, res);
    }


    @Override public Integer lowerKey(Integer key)   { return findBound(key, false, false); }
    @Override public Integer floorKey(Integer key)   { return findBound(key, true, false); }
    @Override public Integer ceilingKey(Integer key) { return findBound(key, true, true); }
    @Override public Integer higherKey(Integer key)  { return findBound(key, false, true); }

    private Integer findBound(Integer key, boolean inclusive, boolean greater) {
        if (key == null) return null;
        Node t = root;
        Node candidate = null;
        while (t != null) {
            int cmp = key.compareTo(t.key);
            if (greater) {
                if (cmp < 0 || (inclusive && cmp == 0)) {
                    candidate = t;
                    t = t.left;
                } else t = t.right;
            } else {
                if (cmp > 0 || (inclusive && cmp == 0)) {
                    candidate = t;
                    t = t.right;
                } else t = t.left;
            }
        }
        return candidate == null ? null : candidate.key;
    }


    @Override
    public String toString() {
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(node.key).append("=").append(node.value);
        inOrder(node.right, sb);
    }


    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public boolean equals(Object o) { return this == o; }
    @Override public int hashCode() { return 0; }
}
