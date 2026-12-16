package by.it.group551004.kondratova.lesson12;

import java.util.Comparator;
import java.util.NavigableMap;
import java.util.NoSuchElementException;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    // ==================== Splay / rotations ====================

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
                // zig
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if ((x == p.left) == (p == g.left)) {
                // zig-zig
                if (p == g.left) {
                    rotateRight(g);
                    rotateRight(p);
                } else {
                    rotateLeft(g);
                    rotateLeft(p);
                }
            } else {
                // zig-zag
                if (p == g.left) {
                    rotateLeft(p);
                    rotateRight(g);
                } else {
                    rotateRight(p);
                    rotateLeft(g);
                }
            }
        }
    }

    // ==================== Search ====================

    private Node find(Integer key) {
        Node cur = root;
        Node last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        if (last != null) splay(last);
        return null;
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
        Node n = find((Integer) key);
        return n != null && n.key.equals(key);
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
        Node n = find((Integer) key);
        return n != null && n.key.equals(key) ? n.value : null;
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        Node cur = root;
        Node parent = null;
        while (cur != null) {
            parent = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            }
            cur = cmp < 0 ? cur.left : cur.right;
        }
        Node z = new Node(key, value);
        z.parent = parent;
        if (key.compareTo(parent.key) < 0) parent.left = z;
        else parent.right = z;
        size++;
        splay(z);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        if (n == null || !n.key.equals(key)) return null;

        String old = n.value;
        Node leftTree = n.left;
        Node rightTree = n.right;
        if (leftTree == null) {
            root = rightTree;
            if (root != null) root.parent = null;
        } else {
            leftTree.parent = null;
            root = leftTree;
            // максимум левого поддерева — корень левого
            Node max = root;
            while (max.right != null) max = max.right;
            splay(max);
            root.right = rightTree;
            if (rightTree != null) rightTree.parent = root;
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

    // ==================== Navigation ====================

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        return extremeKey(key, true, false);
    }

    @Override
    public Integer floorKey(Integer key) {
        return extremeKey(key, true, true);
    }

    @Override
    public Integer ceilingKey(Integer key) {
        return extremeKey(key, false, true);
    }

    @Override
    public Integer higherKey(Integer key) {
        return extremeKey(key, false, false);
    }

    /**
     * @param lower   true — ищем строго меньше / меньше-либо-равно
     * @param orEqual true — включать равенство
     */
    private Integer extremeKey(Integer key, boolean lower, boolean orEqual) {
        Node cur = root;
        Integer best = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (lower) {
                if (cmp > 0 || (orEqual && cmp == 0)) {
                    best = cur.key;
                    cur = cur.right;
                } else {
                    cur = cur.left;
                }
            } else {
                if (cmp < 0 || (orEqual && cmp == 0)) {
                    best = cur.key;
                    cur = cur.left;
                } else {
                    cur = cur.right;
                }
            }
        }
        return best;
    }

    // ==================== Sub-maps ====================

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        headHelper(root, toKey, inclusive, result);
        return result;
    }

    private void headHelper(Node n, Integer toKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        int cmp = n.key.compareTo(toKey);
        if (cmp < 0 || (inclusive && cmp == 0)) {
            headHelper(n.left, toKey, inclusive, result);
            result.put(n.key, n.value);
            headHelper(n.right, toKey, inclusive, result);
        } else {
            headHelper(n.left, toKey, inclusive, result);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        tailHelper(root, fromKey, inclusive, result);
        return result;
    }

    private void tailHelper(Node n, Integer fromKey, boolean inclusive, MySplayMap result) {
        if (n == null) return;
        int cmp = n.key.compareTo(fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            tailHelper(n.left, fromKey, inclusive, result);
            result.put(n.key, n.value);
            tailHelper(n.right, fromKey, inclusive, result);
        } else {
            tailHelper(n.right, fromKey, inclusive, result);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
        MySplayMap result = new MySplayMap();
        subHelper(root, fromKey, fromInclusive, toKey, toInclusive, result);
        return result;
    }

    private void subHelper(Node n, Integer fromKey, boolean fromInc,
                           Integer toKey, boolean toInc, MySplayMap result) {
        if (n == null) return;
        int cFrom = n.key.compareTo(fromKey);
        int cTo = n.key.compareTo(toKey);
        if ((cFrom > 0 || (fromInc && cFrom == 0)) &&
                (cTo < 0 || (toInc && cTo == 0))) {
            subHelper(n.left, fromKey, fromInc, toKey, toInc, result);
            result.put(n.key, n.value);
            subHelper(n.right, fromKey, fromInc, toKey, toInc, result);
        } else {
            subHelper(n.left, fromKey, fromInc, toKey, toInc, result);
            subHelper(n.right, fromKey, fromInc, toKey, toInc, result);
        }
    }

    // ==================== Entries ====================

    private static class SimpleEntry implements java.util.Map.Entry<Integer, String> {
        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override public Integer getKey() { return key; }
        @Override public String getValue() { return value; }
        @Override public String setValue(String v) {
            String old = value;
            value = v;
            return old;
        }
    }

    @Override
    public java.util.Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer k = lowerKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer k = floorKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer k = ceilingKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer k = higherKey(key);
        return k == null ? null : new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> firstEntry() {
        if (root == null) return null;
        Integer k = firstKey();
        return new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> lastEntry() {
        if (root == null) return null;
        Integer k = lastKey();
        return new SimpleEntry(k, get(k));
    }

    @Override
    public java.util.Map.Entry<Integer, String> pollFirstEntry() {
        if (root == null) return null;
        java.util.Map.Entry<Integer, String> e = firstEntry();
        remove(e.getKey());
        return e;
    }

    @Override
    public java.util.Map.Entry<Integer, String> pollLastEntry() {
        if (root == null) return null;
        java.util.Map.Entry<Integer, String> e = lastEntry();
        remove(e.getKey());
        return e;
    }

    // ==================== Не обязательные ====================

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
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