package by.it.group551004.yakhnin.lesson12;

import java.util.NavigableMap;
import java.util.Set;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.SortedMap;
import java.util.NavigableSet;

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

    // ---------- Splay helpers ----------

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
        Node cur = root, last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur;
            } else if (cmp < 0) {
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        if (last != null) splay(last);
        return null;
    }

    // ---------- Map basics ----------

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() { root = null; size = 0; }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node cur = root;
        while (true) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                String old = cur.value;
                cur.value = value;
                splay(cur);
                return old;
            } else if (cmp < 0) {
                if (cur.left == null) {
                    Node n = new Node(key, value);
                    cur.left = n;
                    n.parent = cur;
                    size++;
                    splay(n);
                    return null;
                }
                cur = cur.left;
            } else {
                if (cur.right == null) {
                    Node n = new Node(key, value);
                    cur.right = n;
                    n.parent = cur;
                    size++;
                    splay(n);
                    return null;
                }
                cur = cur.right;
            }
        }
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find((Integer) key) != null;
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
    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) return null;
        String old = n.value;
        if (n.left == null) {
            root = n.right;
            if (root != null) root.parent = null;
        } else {
            Node leftTree = n.left;
            leftTree.parent = null;
            Node rightTree = n.right;
            if (rightTree != null) rightTree.parent = null;
            // max of left tree
            Node maxLeft = leftTree;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splayRoot(leftTree, maxLeft);
            maxLeft.right = rightTree;
            if (rightTree != null) rightTree.parent = maxLeft;
            root = maxLeft;
        }
        size--;
        return old;
    }

    private void splayRoot(Node subRoot, Node x) {
        // splay x to the root of the subtree (without parent)
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left) rotateRightSub(p);
                else rotateLeftSub(p);
            } else if (x == p.left && p == g.left) {
                rotateRightSub(g); rotateRightSub(p);
            } else if (x == p.right && p == g.right) {
                rotateLeftSub(g); rotateLeftSub(p);
            } else if (x == p.right && p == g.left) {
                rotateLeftSub(p); rotateRightSub(g);
            } else {
                rotateRightSub(p); rotateLeftSub(g);
            }
        }
    }

    private void rotateLeftSub(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y; // won't happen in sub case if handled properly
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRightSub(Node x) {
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

    // ---------- Navigation ----------

    @Override
    public Integer firstKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        splay(cur);
        return cur.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node cur = root;
        Integer best = null;
        while (cur != null) {
            if (key.compareTo(cur.key) > 0) {
                best = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return best;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node cur = root;
        Integer best = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur.key;
            } else if (cmp > 0) {
                best = cur.key;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return best;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node cur = root;
        Integer best = null;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) {
                splay(cur);
                return cur.key;
            } else if (cmp < 0) {
                best = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return best;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node cur = root;
        Integer best = null;
        while (cur != null) {
            if (key.compareTo(cur.key) < 0) {
                best = cur.key;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return best;
    }

    // ---------- toString ----------

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inorder(n.right, sb);
    }

    // ---------- Submaps (simple snapshot-based) ----------

    private class SubMap implements NavigableMap<Integer, String> {
        private final Integer from, to;
        private final boolean fromInc, toInc;

        SubMap(Integer from, boolean fromInc, Integer to, boolean toInc) {
            this.from = from; this.fromInc = fromInc;
            this.to = to; this.toInc = toInc;
        }

        private boolean inRange(Integer k) {
            if (from != null) {
                int c = k.compareTo(from);
                if (c < 0 || (c == 0 && !fromInc)) return false;
            }
            if (to != null) {
                int c = k.compareTo(to);
                if (c > 0 || (c == 0 && !toInc)) return false;
            }
            return true;
        }

        @Override public int size() {
            int c = 0;
            for (Integer k : keySet()) c++;
            return c;
        }
        @Override public boolean isEmpty() { return size() == 0; }
        @Override public boolean containsKey(Object key) {
            return MySplayMap.this.containsKey(key) && inRange((Integer) key);
        }
        @Override public boolean containsValue(Object value) {
            for (Map.Entry<Integer, String> e : entrySet()) {
                if (value == null ? e.getValue() == null : value.equals(e.getValue())) return true;
            }
            return false;
        }
        @Override public String get(Object key) {
            if (!inRange((Integer) key)) return null;
            return MySplayMap.this.get(key);
        }
        @Override public String put(Integer key, String value) {
            if (!inRange(key)) throw new IllegalArgumentException();
            return MySplayMap.this.put(key, value);
        }
        @Override public String remove(Object key) {
            if (!inRange((Integer) key)) return null;
            return MySplayMap.this.remove(key);
        }
        @Override public void putAll(Map<? extends Integer, ? extends String> m) {
            for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
        }
        @Override public void clear() {
            for (Integer k : keySet().toArray(new Integer[0])) MySplayMap.this.remove(k);
        }
        @Override public NavigableSet<Integer> keySet() {
            java.util.TreeSet<Integer> s = new java.util.TreeSet<>();
            for (Integer k : MySplayMap.this.keySet()) if (inRange(k)) s.add(k);
            return s;
        }
        @Override public Set<Map.Entry<Integer, String>> entrySet() {
            java.util.TreeSet<Map.Entry<Integer, String>> s = new java.util.TreeSet<>((a, b) -> a.getKey() - b.getKey());
            for (Integer k : keySet()) s.add(new java.util.AbstractMap.SimpleEntry<>(k, MySplayMap.this.get(k)));
            return s;
        }
        @Override public Collection<String> values() {
            java.util.ArrayList<String> list = new java.util.ArrayList<>();
            for (Integer k : keySet()) list.add(MySplayMap.this.get(k));
            return list;
        }
        @Override public Comparator<? super Integer> comparator() { return null; }
        @Override public Integer firstKey() { return keySet().first(); }
        @Override public Integer lastKey() { return keySet().last(); }
        @Override public SortedMap<Integer, String> headMap(Integer toKey) { return headMap(toKey, false); }
        @Override public SortedMap<Integer, String> tailMap(Integer fromKey) { return tailMap(fromKey, true); }
        @Override public SortedMap<Integer, String> subMap(Integer f, Integer t) { return subMap(f, true, t, false); }
        @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inc) {
            Integer newTo = to;
            boolean newInc = toInc;
            if (to == null || toKey.compareTo(to) < 0) { newTo = toKey; newInc = inc; }
            return new SubMap(from, fromInc, newTo, newInc);
        }
        @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inc) {
            Integer newFrom = from;
            boolean newFromInc = fromInc;
            if (from == null || fromKey.compareTo(from) > 0) { newFrom = fromKey; newFromInc = inc; }
            return new SubMap(newFrom, newFromInc, to, toInc);
        }
        @Override public NavigableMap<Integer, String> subMap(Integer f, boolean fi, Integer t, boolean ti) {
            return new SubMap(f, fi, t, ti);
        }
        @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { Integer k = lowerKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Integer lowerKey(Integer key) {
            Integer best = null;
            for (Integer k : keySet()) if (k < key && (best == null || k > best)) best = k;
            return best;
        }
        @Override public Map.Entry<Integer, String> floorEntry(Integer key) { Integer k = floorKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Integer floorKey(Integer key) {
            Integer best = null;
            for (Integer k : keySet()) if (k <= key && (best == null || k > best)) best = k;
            return best;
        }
        @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { Integer k = ceilingKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Integer ceilingKey(Integer key) {
            Integer best = null;
            for (Integer k : keySet()) if (k >= key && (best == null || k < best)) best = k;
            return best;
        }
        @Override public Map.Entry<Integer, String> higherEntry(Integer key) { Integer k = higherKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Integer higherKey(Integer key) {
            Integer best = null;
            for (Integer k : keySet()) if (k > key && (best == null || k < best)) best = k;
            return best;
        }
        @Override public Map.Entry<Integer, String> firstEntry() { Integer k = firstKey(); return new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Map.Entry<Integer, String> lastEntry() { Integer k = lastKey(); return new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
        @Override public Map.Entry<Integer, String> pollFirstEntry() { Integer k = firstKey(); String v = remove(k); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, v); }
        @Override public Map.Entry<Integer, String> pollLastEntry() { Integer k = lastKey(); String v = remove(k); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, v); }
        @Override public NavigableSet<Integer> navigableKeySet() { return keySet(); }
        @Override public NavigableSet<Integer> descendingKeySet() { return keySet().descendingSet(); }
        @Override public NavigableMap<Integer, String> descendingMap() {
            SubMap d = new SubMap(to, toInc, from, fromInc) {
                @Override public Integer firstKey() { return super.lastKey(); }
                @Override public Integer lastKey() { return super.firstKey(); }
            };
            return d;
        }
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) { return headMap(toKey, false); }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) { return tailMap(fromKey, true); }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        return new SubMap(null, false, toKey, inclusive);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        return new SubMap(fromKey, inclusive, null, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc) {
        return new SubMap(fromKey, fromInc, toKey, toInc);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    // ---------- Extra NavigableMap required stubs ----------

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) { Integer k = lowerKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) { Integer k = floorKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) { Integer k = ceilingKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) { Integer k = higherKey(key); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> firstEntry() { Integer k = firstKey(); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> lastEntry() { Integer k = lastKey(); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, get(k)); }
    @Override
    public Map.Entry<Integer, String> pollFirstEntry() { Integer k = firstKey(); String v = remove(k); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, v); }
    @Override
    public Map.Entry<Integer, String> pollLastEntry() { Integer k = lastKey(); String v = remove(k); return k == null ? null : new java.util.AbstractMap.SimpleEntry<>(k, v); }
    @Override
    public NavigableSet<Integer> navigableKeySet() {
        java.util.TreeSet<Integer> s = new java.util.TreeSet<>();
        collectKeys(root, s);
        return s;
    }
    private void collectKeys(Node n, java.util.TreeSet<Integer> s) {
        if (n == null) return;
        collectKeys(n.left, s);
        s.add(n.key);
        collectKeys(n.right, s);
    }
    @Override
    public NavigableSet<Integer> descendingKeySet() { return navigableKeySet().descendingSet(); }
    @Override
    public NavigableMap<Integer, String> descendingMap() { return new SubMap(null, false, null, false); }

    @Override
    public Set<Integer> keySet() { return navigableKeySet(); }

    @Override
    public Collection<String> values() {
        java.util.ArrayList<String> list = new java.util.ArrayList<>();
        collectValues(root, list);
        return list;
    }
    private void collectValues(Node n, java.util.ArrayList<String> list) {
        if (n == null) return;
        collectValues(n.left, list);
        list.add(n.value);
        collectValues(n.right, list);
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        java.util.TreeSet<Map.Entry<Integer, String>> s = new java.util.TreeSet<>((a, b) -> a.getKey() - b.getKey());
        collectEntries(root, s);
        return s;
    }
    private void collectEntries(Node n, java.util.TreeSet<Map.Entry<Integer, String>> s) {
        if (n == null) return;
        collectEntries(n.left, s);
        s.add(new java.util.AbstractMap.SimpleEntry<>(n.key, n.value));
        collectEntries(n.right, s);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }
}