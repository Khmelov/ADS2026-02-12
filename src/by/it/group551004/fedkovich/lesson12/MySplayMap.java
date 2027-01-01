package by.it.group551004.fedkovich.lesson12;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null)
            y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null)
            root = y;
        else if (x == x.parent.left)
            x.parent.left = y;
        else
            x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null)
            y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null)
            root = y;
        else if (x == x.parent.left)
            x.parent.left = y;
        else
            x.parent.right = y;
        y.right = x;
        x.parent = y;
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                if (x == p.left)
                    rotateRight(p);
                else
                    rotateLeft(p);
            } else if (x == p.left && p == g.left) {
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.left && p == g.right) {
                rotateRight(p);
                rotateLeft(g);
            } else {
                rotateLeft(p);
                rotateRight(g);
            }
        }
    }

    private Node findNode(Integer key) {
        Node node = root;
        Node last = null;
        while (node != null) {
            last = node;
            int cmp = key.compareTo(node.key);
            if (cmp < 0)
                node = node.left;
            else if (cmp > 0)
                node = node.right;
            else {
                splay(node);
                return node;
            }
        }
        if (last != null)
            splay(last);
        return null;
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
    public boolean containsKey(Object key) {
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return false;
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null)
            return false;
        if (value == null ? node.value == null : value.equals(node.value))
            return true;
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return null;
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null)
            throw new NullPointerException();
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        Node node = root;
        while (true) {
            int cmp = key.compareTo(node.key);
            if (cmp < 0) {
                if (node.left == null) {
                    Node newNode = new Node(key, value);
                    node.left = newNode;
                    newNode.parent = node;
                    splay(newNode);
                    size++;
                    return null;
                }
                node = node.left;
            } else if (cmp > 0) {
                if (node.right == null) {
                    Node newNode = new Node(key, value);
                    node.right = newNode;
                    newNode.parent = node;
                    splay(newNode);
                    size++;
                    return null;
                }
                node = node.right;
            } else {
                String old = node.value;
                node.value = value;
                splay(node);
                return old;
            }
        }
    }

    @Override
    public String remove(Object key) {
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return null;
        Node node = findNode((Integer) key);
        if (node == null)
            return null;
        String old = node.value;

        Node left = root.left;
        Node right = root.right;

        if (left == null) {
            root = right;
            if (root != null)
                root.parent = null;
        } else if (right == null) {
            root = left;
            root.parent = null;
        } else {
            left.parent = null;
            right.parent = null;
            root = left;
            Node maxLeft = left;
            while (maxLeft.right != null)
                maxLeft = maxLeft.right;
            splay(maxLeft);
            root.right = right;
            right.parent = root;
        }

        size--;
        return old;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null)
            throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        collectHead(root, toKey, result);
        return result;
    }

    private void collectHead(Node node, Integer toKey, MySplayMap result) {
        if (node == null)
            return;
        if (node.key.compareTo(toKey) < 0) {
            collectHead(node.left, toKey, result);
            result.put(node.key, node.value);
            collectHead(node.right, toKey, result);
        } else {
            collectHead(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null)
            throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        collectTail(root, fromKey, result);
        return result;
    }

    private void collectTail(Node node, Integer fromKey, MySplayMap result) {
        if (node == null)
            return;
        if (node.key.compareTo(fromKey) >= 0) {
            collectTail(node.left, fromKey, result);
            result.put(node.key, node.value);
            collectTail(node.right, fromKey, result);
        } else {
            collectTail(node.right, fromKey, result);
        }
    }

    @Override
    public Integer firstKey() {
        if (root == null)
            throw new NoSuchElementException();
        Node node = root;
        while (node.left != null)
            node = node.left;
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null)
            throw new NoSuchElementException();
        Node node = root;
        while (node.right != null)
            node = node.right;
        return node.key;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        Integer k = lowerKey(key);
        return k == null ? null : new AbstractMap.SimpleImmutableEntry<>(k, get(k));
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null)
            throw new NullPointerException();
        Node node = root;
        Node result = null;
        while (node != null) {
            if (node.key.compareTo(key) < 0) {
                result = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return result == null ? null : result.key;
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        Integer k = floorKey(key);
        return k == null ? null : new AbstractMap.SimpleImmutableEntry<>(k, get(k));
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null)
            throw new NullPointerException();
        Node node = root;
        Node result = null;
        while (node != null) {
            if (node.key.compareTo(key) <= 0) {
                result = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return result == null ? null : result.key;
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        Integer k = ceilingKey(key);
        return k == null ? null : new AbstractMap.SimpleImmutableEntry<>(k, get(k));
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null)
            throw new NullPointerException();
        Node node = root;
        Node result = null;
        while (node != null) {
            if (node.key.compareTo(key) >= 0) {
                result = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return result == null ? null : result.key;
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        Integer k = higherKey(key);
        return k == null ? null : new AbstractMap.SimpleImmutableEntry<>(k, get(k));
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null)
            throw new NullPointerException();
        Node node = root;
        Node result = null;
        while (node != null) {
            if (node.key.compareTo(key) > 0) {
                result = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return result == null ? null : result.key;
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey,
            boolean toInclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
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
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb, new boolean[] { true });
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb, boolean[] first) {
        if (node == null)
            return;
        inOrder(node.left, sb, first);
        if (!first[0])
            sb.append(", ");
        sb.append(node.key).append('=').append(node.value);
        first[0] = false;
        inOrder(node.right, sb, first);
    }
}
