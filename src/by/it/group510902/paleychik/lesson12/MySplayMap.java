package by.it.group510902.paleychik.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    public MySplayMap() {
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        if (y != null) {
            x.right = y.left;
            if (y.left != null) {
                y.left.parent = x;
            }
            y.parent = x.parent;
            if (x.parent == null) {
                root = y;
            } else if (x == x.parent.left) {
                x.parent.left = y;
            } else {
                x.parent.right = y;
            }
            y.left = x;
            x.parent = y;
        }
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        if (y != null) {
            x.left = y.right;
            if (y.right != null) {
                y.right.parent = x;
            }
            y.parent = x.parent;
            if (x.parent == null) {
                root = y;
            } else if (x == x.parent.right) {
                x.parent.right = y;
            } else {
                x.parent.left = y;
            }
            y.right = x;
            x.parent = y;
        }
    }

    private void splay(Node x) {
        if (x == null) return;
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) {
                if (x == p.left) {
                    rotateRight(p);
                } else {
                    rotateLeft(p);
                }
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

    private Node findNode(Integer key) {
        if (key == null || root == null) return null;
        Node curr = root;
        Node lastVisited = null;
        while (curr != null) {
            lastVisited = curr;
            int cmp = key.compareTo(curr.key);
            if (cmp < 0) {
                curr = curr.left;
            } else if (cmp > 0) {
                curr = curr.right;
            } else {
                splay(curr);
                return curr;
            }
        }
        if (lastVisited != null) {
            splay(lastVisited);
        }
        return null;
    }

    private Node getMin(Node node) {
        if (node == null) return null;
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node getMax(Node node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("Key cannot be null");
        if (root == null) {
            root = new Node(key, value, null);
            size++;
            return null;
        }

        Node node = findNode(key);
        if (node != null) {
            String oldValue = node.value;
            node.value = value;
            return oldValue;
        }

        Node parent = root;
        Node newNode = new Node(key, value, null);
        int cmp = key.compareTo(parent.key);

        if (cmp < 0) {
            newNode.left = parent.left;
            if (newNode.left != null) newNode.left.parent = newNode;
            newNode.right = parent;
            parent.left = null;
            parent.parent = newNode;
        } else {
            newNode.right = parent.right;
            if (newNode.right != null) newNode.right.parent = newNode;
            newNode.left = parent;
            parent.right = null;
            parent.parent = newNode;
        }

        root = newNode;
        size++;
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node node = findNode((Integer) key);
        return (node != null) ? node.value : null;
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
        if ((value == null && node.value == null) || (value != null && value.equals(node.value))) {
            splay(node);
            return true;
        }
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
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
            Node rightSubtree = node.right;
            root = node.left;
            root.parent = null;

            Node maxLeft = getMax(root);
            splay(maxLeft);

            root.right = rightSubtree;
            if (rightSubtree != null) rightSubtree.parent = root;
        }

        size--;
        return oldValue;
    }

    @Override
    public Integer firstKey() {
        if (root == null) return null;
        Node min = getMin(root);
        splay(min);
        return min.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) return null;
        Node max = getMax(root);
        splay(max);
        return max.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null || root == null) return null;
        findNode(key);
        Node curr = root;
        if (curr.key.compareTo(key) < 0) return curr.key;

        curr = curr.left;
        if (curr == null) return null;
        return getMax(curr).key;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null || root == null) return null;
        findNode(key);
        Node curr = root;
        if (curr.key.compareTo(key) <= 0) return curr.key;

        curr = curr.left;
        if (curr == null) return null;
        return getMax(curr).key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null || root == null) return null;
        findNode(key);
        Node curr = root;
        if (curr.key.compareTo(key) >= 0) return curr.key;

        curr = curr.right;
        if (curr == null) return null;
        return getMin(curr).key;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null || root == null) return null;
        findNode(key);
        Node curr = root;
        if (curr.key.compareTo(key) > 0) return curr.key;

        curr = curr.right;
        if (curr == null) return null;
        return getMin(curr).key;
    }

    // Поддеревья и вывод в строку

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap subMap = new MySplayMap();
        fillSubMap(root, subMap, null, false, toKey, inclusive);
        return subMap;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap subMap = new MySplayMap();
        fillSubMap(root, subMap, fromKey, inclusive, null, false);
        return subMap;
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        MySplayMap subMap = new MySplayMap();
        fillSubMap(root, subMap, fromKey, fromInclusive, toKey, toInclusive);
        return subMap;
    }

    private void fillSubMap(Node node, MySplayMap target, Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        if (node == null) return;
        fillSubMap(node.left, target, fromKey, fromInclusive, toKey, toInclusive);

        boolean afterFrom = (fromKey == null) || (fromInclusive ? node.key.compareTo(fromKey) >= 0 : node.key.compareTo(fromKey) > 0);
        boolean beforeTo = (toKey == null) || (toInclusive ? node.key.compareTo(toKey) <= 0 : node.key.compareTo(toKey) < 0);

        if (afterFrom && beforeTo) {
            target.put(node.key, node.value);
        }

        fillSubMap(node.right, target, fromKey, fromInclusive, toKey, toInclusive);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderTraversal(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("}");
        return sb.toString();
    }

    private void inOrderTraversal(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrderTraversal(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrderTraversal(node.right, sb);
    }


    @Override public Entry<Integer, String> lowerEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return null; }
    @Override public Entry<Integer, String> firstEntry() { return null; }
    @Override public Entry<Integer, String> lastEntry() { return null; }
    @Override public Entry<Integer, String> pollFirstEntry() { return null; }
    @Override public Entry<Integer, String> pollLastEntry() { return null; }
    @Override public NavigableMap<Integer, String> descendingMap() { return null; }
    @Override public NavigableSet<Integer> navigableKeySet() { return null; }
    @Override public NavigableSet<Integer> descendingKeySet() { return null; }
    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {}
}