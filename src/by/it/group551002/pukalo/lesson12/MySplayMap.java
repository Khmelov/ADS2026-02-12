package by.it.group551002.pukalo.lesson12;

import java.util.NavigableMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key; String value;
        Node left, right, parent;
        Node(Integer k, String v) { key = k; value = v; }
    }

    private Node root;
    private int size;

    // --- Splay helpers ---
    private void rotL(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x; x.parent = y;
    }
    private void rotR(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y; y.parent = x;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent, g = p.parent;
            if (g == null) { if (x == p.left) rotR(p); else rotL(p); }
            else if ((x == p.left) == (p == g.left)) {
                if (x == p.left) { rotR(g); rotR(p); } else { rotL(g); rotL(p); }
            } else {
                if (x == p.left) { rotR(p); rotL(g); } else { rotL(p); rotR(g); }
            }
        }
    }

    private Node find(Integer k) {
        Node n = root, last = null;
        while (n != null) {
            last = n;
            int c = k.compareTo(n.key);
            if (c == 0) { splay(n); return root; }
            n = c < 0 ? n.left : n.right;
        }
        if (last != null) splay(last);
        return null;
    }

    private Node minNode(Node n) { if (n == null) return null; while (n.left != null) n = n.left; return n; }
    private Node maxNode(Node n) { if (n == null) return null; while (n.right != null) n = n.right; return n; }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override public String put(Integer key, String value) {
        if (root == null) { root = new Node(key, value); size++; return null; }
        Node n = root, last = null;
        while (n != null) {
            last = n;
            int c = key.compareTo(n.key);
            if (c == 0) { String old = n.value; n.value = value; splay(n); return old; }
            n = c < 0 ? n.left : n.right;
        }
        Node z = new Node(key, value);
        z.parent = last;
        if (key.compareTo(last.key) < 0) last.left = z; else last.right = z;
        size++;
        splay(z);
        return null;
    }

    @Override public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        // splay already brings n to root
        Node L = root.left, R = root.right;
        if (L != null) L.parent = null;
        if (R != null) R.parent = null;
        if (L == null) root = R;
        else {
            L.parent = null;
            Node m = maxNode(L);
            // splay max of L to root of L
            Node tmp = L;
            while (tmp.parent != null) tmp = tmp.parent;
            // splay m within L tree
            splayRoot(L, m);
            L = m;
            L.right = R;
            if (R != null) R.parent = L;
            root = L;
        }
        if (root != null) root.parent = null;
        size--;
        return old;
    }

    // splay a node to root of a given subtree
    private void splayRoot(Node subtreeRoot, Node x) {
        while (x.parent != null && x != subtreeRoot) {
            Node p = x.parent, g = p.parent;
            if (g == null || g == subtreeRoot && p == subtreeRoot) {
                if (x == p.left) rotR(p); else rotL(p);
            } else if ((x == p.left) == (p == g.left)) {
                if (x == p.left) { rotR(g); rotR(p); } else { rotL(g); rotL(p); }
            } else {
                if (x == p.left) { rotR(p); rotL(g); } else { rotL(p); rotR(g); }
            }
        }
    }

    @Override public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override public boolean containsKey(Object key) { return key instanceof Integer && find((Integer) key) != null; }

    @Override public boolean containsValue(Object v) { return containsValue(root, v); }
    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null ? n.value == null : v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public Integer firstKey() { if (root == null) throw new java.util.NoSuchElementException(); return minNode(root).key; }
    @Override public Integer lastKey() { if (root == null) throw new java.util.NoSuchElementException(); return maxNode(root).key; }

    // lower < key
    @Override public Integer lowerKey(Integer key) {
        Node n = root, best = null;
        while (n != null) { if (n.key < key) { best = n; n = n.right; } else n = n.left; }
        return best == null ? null : best.key;
    }
    // floor <= key
    @Override public Integer floorKey(Integer key) {
        Node n = root, best = null;
        while (n != null) { if (n.key <= key) { best = n; n = n.right; } else n = n.left; }
        return best == null ? null : best.key;
    }
    // ceiling >= key
    @Override public Integer ceilingKey(Integer key) {
        Node n = root, best = null;
        while (n != null) { if (n.key >= key) { best = n; n = n.left; } else n = n.right; }
        return best == null ? null : best.key;
    }
    // higher > key
    @Override public Integer higherKey(Integer key) {
        Node n = root, best = null;
        while (n != null) { if (n.key > key) { best = n; n = n.left; } else n = n.right; }
        return best == null ? null : best.key;
    }

    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap m = new MySplayMap();
        headMap(root, toKey, inclusive, m);
        return m;
    }
    private void headMap(Node n, Integer to, boolean inc, MySplayMap m) {
        if (n == null) return;
        int c = n.key.compareTo(to);
        if (c < 0 || (inc && c == 0)) { m.put(n.key, n.value); headMap(n.right, to, inc, m); }
        headMap(n.left, to, inc, m);
    }

    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap m = new MySplayMap();
        tailMap(root, fromKey, inclusive, m);
        return m;
    }
    private void tailMap(Node n, Integer from, boolean inc, MySplayMap m) {
        if (n == null) return;
        int c = n.key.compareTo(from);
        if (c > 0 || (inc && c == 0)) { m.put(n.key, n.value); tailMap(n.left, from, inc, m); }
        tailMap(n.right, from, inc, m);
    }

    @Override public NavigableMap<Integer, String> headMap(Integer toKey) { return headMap(toKey, false); }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey) { return tailMap(fromKey, true); }

    @Override public NavigableMap<Integer, String> subMap(Integer f, boolean fi, Integer t, boolean ti) {
        MySplayMap m = new MySplayMap();
        subMap(root, f, fi, t, ti, m);
        return m;
    }
    private void subMap(Node n, Integer f, boolean fi, Integer t, boolean ti, MySplayMap m) {
        if (n == null) return;
        int cf = n.key.compareTo(f), ct = n.key.compareTo(t);
        boolean okF = fi ? cf >= 0 : cf > 0;
        boolean okT = ti ? ct <= 0 : ct < 0;
        if (okF && okT) m.put(n.key, n.value);
        subMap(n.left, f, fi, t, ti, m);
        subMap(n.right, f, fi, t, ti, m);
    }
    @Override public NavigableMap<Integer, String> subMap(Integer f, Integer t) { return subMap(f, true, t, false); }

    @Override public java.util.Map.Entry<Integer, String> lowerEntry(Integer key) { Integer k = lowerKey(key); return k == null ? null : entry(k); }
    @Override public java.util.Map.Entry<Integer, String> floorEntry(Integer key) { Integer k = floorKey(key); return k == null ? null : entry(k); }
    @Override public java.util.Map.Entry<Integer, String> ceilingEntry(Integer key) { Integer k = ceilingKey(key); return k == null ? null : entry(k); }
    @Override public java.util.Map.Entry<Integer, String> higherEntry(Integer key) { Integer k = higherKey(key); return k == null ? null : entry(k); }
    private java.util.Map.Entry<Integer, String> entry(Integer k) { return new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }

    @Override public java.util.Map.Entry<Integer, String> firstEntry() { return root == null ? null : entry(firstKey()); }
    @Override public java.util.Map.Entry<Integer, String> lastEntry() { return root == null ? null : entry(lastKey()); }
    @Override public java.util.Map.Entry<Integer, String> pollFirstEntry() { if (root == null) return null; Integer k = firstKey(); String v = get(k); remove(k); return new java.util.AbstractMap.SimpleEntry<>(k, v); }
    @Override public java.util.Map.Entry<Integer, String> pollLastEntry() { if (root == null) return null; Integer k = lastKey(); String v = get(k); remove(k); return new java.util.AbstractMap.SimpleEntry<>(k, v); }

    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public java.util.NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }

    @Override public java.util.Comparator<? super Integer> comparator() { return null; }

    @Override public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (java.util.Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        build(root, sb, new boolean[]{true});
        return sb.append("}").toString();
    }
    private void build(Node n, StringBuilder sb, boolean[] first) {
        if (n == null) return;
        build(n.left, sb, first);
        if (!first[0]) sb.append(", ");
        first[0] = false;
        sb.append(n.key).append("=").append(n.value);
        build(n.right, sb, first);
    }
}