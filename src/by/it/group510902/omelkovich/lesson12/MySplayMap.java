package by.it.group510902.omelkovich.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right, parent;

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    private void rotate(Node x) {
        Node p = x.parent;
        Node g = p.parent;
        if (x == p.left) {
            p.left = x.right;
            if (x.right != null) x.right.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (x.left != null) x.left.parent = p;
            x.left = p;
        }
        p.parent = x;
        x.parent = g;
        if (g == null) root = x;
        else if (g.left == p) g.left = x;
        else g.right = x;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                rotate(x);
            } else if ((g.left == p) == (p.left == x)) {
                rotate(p);
                rotate(x);
            } else {
                rotate(x);
                rotate(x);
            }
        }
    }

    private Node find(Object key) {
        if (!(key instanceof Integer) || root == null) return null;
        int k = (Integer) key;
        Node n = root;
        Node last = null;
        while (n != null) {
            last = n;
            if (k < n.key) n = n.left;
            else if (k > n.key) n = n.right;
            else break;
        }
        splay(last);
        return last.key == k ? last : null;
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
        if (n.right != null) return minNode(n.right);
        Node p = n.parent;
        while (p != null && n == p.right) {
            n = p;
            p = p.parent;
        }
        return p;
    }

    private MySplayMap copyRange(Integer from, boolean fromInc, Integer to, boolean toInc) {
        MySplayMap result = new MySplayMap();
        if (root == null) return result;
        for (Node n = minNode(root); n != null; n = successor(n)) {
            if (from != null && (n.key < from || (n.key == from && !fromInc))) continue;
            if (to != null && (n.key > to || (n.key == to && !toInc))) break;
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
                splay(n);
                return old;
            }
        }
        Node fresh = new Node(key, value, parent);
        if (key < parent.key) parent.left = fresh;
        else parent.right = fresh;
        size++;
        splay(fresh);
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = find(key);
        if (n == null) return null;
        String old = n.value;
        Node left = n.left;
        Node right = n.right;
        if (left == null) {
            root = right;
            if (right != null) right.parent = null;
        } else {
            left.parent = null;
            root = left;
            Node m = maxNode(left);              // его максимум поднимаем в корень
            splay(m);                            // у него нет правого ребёнка
            m.right = right;
            if (right != null) right.parent = m;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = find(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return find(key) != null;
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
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return copyRange(null, false, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return copyRange(fromKey, true, null, false);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = minNode(root);
        splay(n);
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = maxNode(root);
        splay(n);
        return n.key;
    }

    private Node neighbor(int k, boolean below, boolean inclusive) {
        Node n = root;
        Node best = null;
        while (n != null) {
            if (n.key == k && inclusive) {
                best = n;
                break;
            }
            if (below) {
                if (n.key < k) {
                    best = n;
                    n = n.right;
                } else {
                    n = n.left;
                }
            } else {
                if (n.key > k) {
                    best = n;
                    n = n.left;
                } else {
                    n = n.right;
                }
            }
        }
        if (best != null) splay(best);
        return best;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = neighbor(key, true, false);
        return n == null ? null : n.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = neighbor(key, true, true);
        return n == null ? null : n.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = neighbor(key, false, true);
        return n == null ? null : n.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = neighbor(key, false, false);
        return n == null ? null : n.key;
    }

    /////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////////////////////

    @Override public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { return copyRange(null, false, toKey, inclusive); }
    @Override public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { return copyRange(fromKey, inclusive, null, false); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { return copyRange(fromKey, fromInclusive, toKey, toInclusive); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return copyRange(fromKey, true, toKey, false); }
    @Override public Comparator<? super Integer> comparator() { return null; }

    @Override public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
