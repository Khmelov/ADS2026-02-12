package by.it.group510902.Borisyuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right, parent;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private static class SimpleEntry implements Map.Entry<Integer, String> {
        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override public Integer getKey() { return key; }
        @Override public String getValue() { return value; }
        @Override public String setValue(String value) {
            String old = this.value;
            this.value = value;
            return old;
        }
        @Override public String toString() { return key + "=" + value; }
    }

    private Node root;
    private int size;

    public MySplayMap() {
        this.root = null;
        this.size = 0;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        if (y != null) {
            x.right = y.left;
            if (y.left != null) y.left.parent = x;
            y.parent = x.parent;
            if (x.parent == null) root = y;
            else if (x == x.parent.left) x.parent.left = y;
            else x.parent.right = y;
            y.left = x;
            x.parent = y;
        }
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        if (y != null) {
            x.left = y.right;
            if (y.right != null) y.right.parent = x;
            y.parent = x.parent;
            if (x.parent == null) root = y;
            else if (x == x.parent.left) x.parent.left = y;
            else x.parent.right = y;
            y.right = x;
            x.parent = y;
        }
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else {
                if (x == p.left && p == g.left) {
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
    }

    private Node findNode(int key) {
        Node z = root;
        Node last = null;
        while (z != null) {
            last = z;
            if (key < z.key) z = z.left;
            else if (key > z.key) z = z.right;
            else {
                splay(z);
                return z;
            }
        }
        if (last != null) splay(last);
        return null;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (value == null && node.value == null) return true;
        if (value != null && value.equals(node.value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        Node node = findNode(key);
        if (node != null) {
            String old = node.value;
            node.value = value;
            return old;
        }

        Node z = root;
        Node p = null;
        while (z != null) {
            p = z;
            if (key < z.key) z = z.left;
            else z = z.right;
        }

        Node newNode = new Node(key, value);
        newNode.parent = p;
        if (p == null) root = newNode;
        else if (key < p.key) p.left = newNode;
        else p.right = newNode;

        size++;
        splay(newNode);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = findNode((Integer) key);
        if (node == null) return null;

        String oldValue = node.value;

        if (node.left == null) {
            root = node.right;
            if (root != null) root.parent = null;
        } else {
            Node maxLeft = node.left;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splay(maxLeft);
            root.right = node.right;
            if (node.right != null) node.right.parent = root;
        }

        size--;
        return oldValue;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node node = root;
        while (node.left != null) node = node.left;
        splay(node);
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node node = root;
        while (node.right != null) node = node.right;
        splay(node);
        return node.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node p = root;
        Node best = null;
        while (p != null) {
            if (key > p.key) {
                best = p;
                p = p.right;
            } else {
                p = p.left;
            }
        }
        if (best != null) splay(best);
        return best == null ? null : best.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node p = root;
        Node best = null;
        while (p != null) {
            if (key >= p.key) {
                best = p;
                p = p.right;
            } else {
                p = p.left;
            }
        }
        if (best != null) splay(best);
        return best == null ? null : best.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node p = root;
        Node best = null;
        while (p != null) {
            if (p.key >= key) {
                best = p;
                p = p.left;
            } else {
                p = p.right;
            }
        }
        if (best != null) splay(best);
        return best == null ? null : best.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node p = root;
        Node best = null;
        while (p != null) {
            if (p.key > key) {
                best = p;
                p = p.left;
            } else {
                p = p.right;
            }
        }
        if (best != null) splay(best);
        return best == null ? null : best.key;
    }

    // Вспомогательный метод глубокого копирования диапазона для изоляции подкарт
    private void buildSubMap(Node node, Integer from, boolean fromInc, Integer to, boolean toInc, MySplayMap subMap) {
        if (node == null) return;
        buildSubMap(node.left, from, fromInc, to, toInc, subMap);

        boolean ok = true;
        if (from != null) {
            if (fromInc && node.key < from) ok = false;
            if (!fromInc && node.key <= from) ok = false;
        }
        if (to != null) {
            if (toInc && node.key > to) ok = false;
            if (!toInc && node.key >= to) ok = false;
        }
        if (ok) {
            subMap.put(node.key, node.value);
        }

        buildSubMap(node.right, from, fromInc, to, toInc, subMap);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap sub = new MySplayMap();
        buildSubMap(this.root, null, false, toKey, inclusive, sub);
        return sub;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap sub = new MySplayMap();
        buildSubMap(this.root, fromKey, inclusive, null, false, sub);
        return sub;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        MySplayMap sub = new MySplayMap();
        buildSubMap(this.root, fromKey, fromInclusive, toKey, toInclusive, sub);
        return sub;
    }

    @Override public SortedMap<Integer, String> headMap(Integer toKey) { return headMap(toKey, false); }
    @Override public SortedMap<Integer, String> tailMap(Integer fromKey) { return tailMap(fromKey, true); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return subMap(fromKey, true, toKey, false); }

    @Override
    public String toString() {
        if (isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        toStringHelper(root, sb);
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }
    private void toStringHelper(Node node, StringBuilder sb) {
        if (node == null) return;
        toStringHelper(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        toStringHelper(node.right, sb);
    }
    // Неиспользуемые навигационные Entry-методы и заглушки
    @Override public Map.Entry<Integer, String> firstEntry() { Node node = root; if (node == null) return null; while (node.left != null) node = node.left; return new SimpleEntry(node.key, node.value); }
    @Override public Map.Entry<Integer, String> lastEntry() { Node node = root; if (node == null) return null; while (node.right != null) node = node.right; return new SimpleEntry(node.key, node.value); }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { Map.Entry<Integer, String> e = firstEntry(); if (e != null) remove(e.getKey()); return e; }
    @Override public Map.Entry<Integer, String> pollLastEntry() { Map.Entry<Integer, String> e = lastEntry(); if (e != null) remove(e.getKey()); return e; }
    @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { Integer k = lowerKey(key); return k == null ? null : new SimpleEntry(k, get(k)); }
    @Override public Map.Entry<Integer, String> floorEntry(Integer key) { Integer k = floorKey(key); return k == null ? null : new SimpleEntry(k, get(k)); }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { Integer k = ceilingKey(key); return k == null ? null : new SimpleEntry(k, get(k)); }
    @Override public Map.Entry<Integer, String> higherEntry(Integer key) { Integer k = higherKey(key); return k == null ? null : new SimpleEntry(k, get(k)); }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet descendingKeySet() { throw new UnsupportedOperationException(); }
}
