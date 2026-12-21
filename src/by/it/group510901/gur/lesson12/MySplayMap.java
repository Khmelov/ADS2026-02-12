package by.it.group510901.gur.lesson12;

import java.util.*;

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
    private String oldValue;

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

    private void rotateLeft(Node p) {
        Node r = p.right;
        if (r != null) {
            p.right = r.left;
            if (r.left != null) r.left.parent = p;
            r.parent = p.parent;
            if (p.parent == null) root = r;
            else if (p.parent.left == p) p.parent.left = r;
            else p.parent.right = r;
            r.left = p;
            p.parent = r;
        }
    }

    private void rotateRight(Node p) {
        Node l = p.left;
        if (l != null) {
            p.left = l.right;
            if (l.right != null) l.right.parent = p;
            l.parent = p.parent;
            if (p.parent == null) root = l;
            else if (p.parent.right == p) p.parent.right = l;
            else p.parent.left = l;
            l.right = p;
            p.parent = l;
        }
    }

    @Override
    public String put(Integer key, String value) {
        oldValue = null;
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        Node current = root;
        while (true) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            } else if (cmp < 0) {
                if (current.left == null) {
                    current.left = new Node(key, value);
                    current.left.parent = current;
                    splay(current.left);
                    size++;
                    return null;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new Node(key, value);
                    current.right.parent = current;
                    splay(current.right);
                    size++;
                    return null;
                }
                current = current.right;
            }
        }
    }

    @Override
    public String remove(Object key) {
        Node node = findNode((Integer) key);
        if (node == null) return null;

        oldValue = node.value;
        splay(node);

        Node leftTree = node.left;
        Node rightTree = node.right;

        if (leftTree != null) leftTree.parent = null;
        if (rightTree != null) rightTree.parent = null;

        if (leftTree == null) {
            root = rightTree;
        } else {
            root = leftTree;
            Node maxLeft = leftTree;
            while (maxLeft.right != null) maxLeft = maxLeft.right;
            splay(maxLeft);
            maxLeft.right = rightTree;
            if (rightTree != null) rightTree.parent = maxLeft;
        }
        size--;
        return oldValue;
    }

    @Override
    public String get(Object key) {
        Node node = findNode((Integer) key);
        if (node != null) {
            splay(node);
            return node.value;
        }
        return null;
    }

    private Node findNode(Integer key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) return current;
            current = (cmp < 0) ? current.left : current.right;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (Objects.equals(node.value, value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        splay(n);
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        splay(n);
        return n.key;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap subMap = new MySplayMap();
        addToMap(root, subMap, toKey, inclusive, true);
        return subMap;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap subMap = new MySplayMap();
        addToMap(root, subMap, fromKey, inclusive, false);
        return subMap;
    }

    private void addToMap(Node node, MySplayMap map, Integer key, boolean inclusive, boolean isHead) {
        if (node == null) return;
        addToMap(node.left, map, key, inclusive, isHead);
        int cmp = node.key.compareTo(key);
        if (isHead) {
            if (cmp < 0 || (inclusive && cmp == 0)) map.put(node.key, node.value);
        } else {
            if (cmp > 0 || (inclusive && cmp == 0)) map.put(node.key, node.value);
        }
        addToMap(node.right, map, key, inclusive, isHead);
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) < 0) {
                result = n.key;
                n = n.right;
            } else {
                n = n.left;
            }
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) <= 0) {
                result = n.key;
                n = n.right;
            } else {
                n = n.left;
            }
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) >= 0) {
                result = n.key;
                n = n.left;
            } else {
                n = n.right;
            }
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node n = root;
        Integer result = null;
        while (n != null) {
            if (n.key.compareTo(key) > 0) {
                result = n.key;
                n = n.left;
            } else {
                n = n.right;
            }
        }
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        return sb.append("}").toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node != null) {
            inOrder(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrder(node.right, sb);
        }
    }

    @Override public Map.Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Map.Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public Comparator<? super Integer> comparator() { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
}