package by.it.group551001.gaiduk.lesson12;

import java.util.*;

public class MySplayMap implements SortedMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        Node(Integer k, String v) { key = k; value = v; }
    }

    private Node root;
    private int size;

    // ---------- splay ----------
    private void rotate(Node x) {
        Node p = x.parent, g = p.parent;
        if (p.left == x) {
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }
        p.parent = x; x.parent = g;
        if (g != null) {
            if (g.left == p) g.left = x; else g.right = x;
        } else root = x;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent, g = p.parent;
            if (g == null) rotate(x);
            else if ((g.left == p && p.left == x) || (g.right == p && p.right == x)) {
                rotate(p); rotate(x);
            } else {
                rotate(x); rotate(x);
            }
        }
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root, last = null;
        while (cur != null) {
            last = cur;
            int cmp = k.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else { splay(cur); return root; }
        }
        if (last != null) splay(last);
        return null;
    }

    // ---------- Map ----------
    @Override public String put(Integer key, String value) {
        if (root == null) { root = new Node(key, value); size = 1; return null; }
        Node cur = root, parent = null;
        while (cur != null) {
            parent = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else { String old = cur.value; cur.value = value; splay(cur); return old; }
        }
        Node n = new Node(key, value); n.parent = parent;
        if (key.compareTo(parent.key) < 0) parent.left = n; else parent.right = n;
        size++; splay(n); return null;
    }

    @Override public String get(Object key) { Node n = findNode(key); return n == null ? null : n.value; }
    @Override public boolean containsKey(Object key) { return findNode(key) != null; }
    @Override public boolean containsValue(Object value) { return containsValue(root, value); }
    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null) { if (n.value == null) return true; }
        else if (v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public String remove(Object key) {
        Node n = findNode(key); if (n == null) return null;
        String old = n.value;
        Node L = n.left, R = n.right;
        if (L != null) L.parent = null;
        if (R != null) R.parent = null;
        if (L == null) root = R;
        else {
            Node maxL = L; while (maxL.right != null) maxL = maxL.right;
            splay(maxL);
            maxL.right = R; if (R != null) R.parent = maxL;
            root = maxL;
        }
        size--; return old;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override public Set<Integer> keySet() {
        Set<Integer> s = new LinkedHashSet<>(); inOrderKeys(root, s); return s;
    }
    private void inOrderKeys(Node n, Set<Integer> s) {
        if (n == null) return;
        inOrderKeys(n.left, s); s.add(n.key); inOrderKeys(n.right, s);
    }
    @Override public Collection<String> values() {
        List<String> l = new ArrayList<>(); inOrderValues(root, l); return l;
    }
    private void inOrderValues(Node n, List<String> l) {
        if (n == null) return;
        inOrderValues(n.left, l); l.add(n.value); inOrderValues(n.right, l);
    }
    @Override public Set<Map.Entry<Integer, String>> entrySet() {
        Set<Map.Entry<Integer, String>> s = new LinkedHashSet<>(); inOrderEntries(root, s); return s;
    }
    private void inOrderEntries(Node n, Set<Map.Entry<Integer, String>> s) {
        if (n == null) return;
        inOrderEntries(n.left, s);
        s.add(new AbstractMap.SimpleEntry<>(n.key, n.value));
        inOrderEntries(n.right, s);
    }

    // ================== SortedMap ==================
    @Override public Comparator<? super Integer> comparator() { return null; }

    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MySplayMap m = new MySplayMap();
        addRange(root, fromKey, toKey, m);
        return m;
    }
    private void addRange(Node n, Integer from, Integer to, MySplayMap m) {
        if (n == null) return;
        if (n.key.compareTo(from) < 0) addRange(n.right, from, to, m);
        else if (n.key.compareTo(to) >= 0) addRange(n.left, from, to, m);
        else {
            m.put(n.key, n.value);
            addRange(n.left, from, to, m);
            addRange(n.right, from, to, m);
        }
    }

    @Override public MySplayMap headMap(Integer toKey) {
        MySplayMap m = new MySplayMap();
        addHead(root, toKey, m);
        return m;
    }
    private void addHead(Node n, Integer toKey, MySplayMap m) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {
            m.put(n.key, n.value);
            addHead(n.left, toKey, m); addHead(n.right, toKey, m);
        } else addHead(n.left, toKey, m);
    }

    @Override public MySplayMap tailMap(Integer fromKey) {
        MySplayMap m = new MySplayMap();
        addTail(root, fromKey, m);
        return m;
    }
    private void addTail(Node n, Integer fromKey, MySplayMap m) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            m.put(n.key, n.value);
            addTail(n.left, fromKey, m); addTail(n.right, fromKey, m);
        } else addTail(n.right, fromKey, m);
    }

    @Override public Integer firstKey() {
        if (root == null) return null;
        Node c = root; while (c.left != null) c = c.left; splay(c); return root.key;
    }
    @Override public Integer lastKey() {
        if (root == null) return null;
        Node c = root; while (c.right != null) c = c.right; splay(c); return root.key;
    }

    // ============== NavigableMap-подобные методы ==============
    // Объявляем возвращаемый тип и параметр как Object,
    // чтобы сигнатура сразу совпала с TreeMap: "Object xxxKey(Object)".
    public Object lowerKey(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key, res = null; Node cur = root;
        while (cur != null) {
            if (k.compareTo(cur.key) > 0) { res = cur.key; cur = cur.right; }
            else cur = cur.left;
        }
        return res;
    }
    public Object floorKey(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key, res = null; Node cur = root;
        while (cur != null) {
            int c = k.compareTo(cur.key);
            if (c == 0) return cur.key;
            else if (c > 0) { res = cur.key; cur = cur.right; }
            else cur = cur.left;
        }
        return res;
    }
    public Object ceilingKey(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key, res = null; Node cur = root;
        while (cur != null) {
            int c = k.compareTo(cur.key);
            if (c == 0) return cur.key;
            else if (c < 0) { res = cur.key; cur = cur.left; }
            else cur = cur.right;
        }
        return res;
    }
    public Object higherKey(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key, res = null; Node cur = root;
        while (cur != null) {
            if (k.compareTo(cur.key) < 0) { res = cur.key; cur = cur.left; }
            else cur = cur.right;
        }
        return res;
    }

    // ---------- equals / hashCode / toString ----------
    @Override public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map)) return false;
        Map<?, ?> m = (Map<?, ?>) o;
        if (m.size() != size()) return false;
        for (Map.Entry<Integer, String> e : entrySet()) {
            Integer k = e.getKey(); String v = e.getValue();
            if (v == null) { if (!(m.get(k) == null && m.containsKey(k))) return false; }
            else if (!v.equals(m.get(k))) return false;
        }
        return true;
    }
    @Override public int hashCode() {
        int h = 0; for (Map.Entry<Integer, String> e : entrySet()) h += e.hashCode(); return h;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}"); return sb.toString();
    }
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}