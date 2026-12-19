package by.it.group510901.sinyak.lesson12;

import java.util.*;

public class MySplayMap<I extends Comparable<I>, S> implements NavigableMap<I, S> {

    private Node root;
    private int size;

    private class Node {
        I key;
        S value;
        Node left, right, parent;

        Node(I key, S value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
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
            } else if (x == x.parent.left) {
                x.parent.left = y;
            } else {
                x.parent.right = y;
            }
            y.right = x;
            x.parent = y;
        }
    }

    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) { // Zig
                if (x == p.left) {
                    rotateRight(p);
                } else {
                    rotateLeft(p);
                }

            } else {
                if (x == p.left && p == g.left) { // left Zig-Zig
                    rotateRight(g);
                    rotateRight(p);
                } else if (x == p.right && p == g.right) { // right Zig-Zig
                    rotateLeft(g);
                    rotateLeft(p);
                } else if (x == p.right && p == g.left) { // Zig-Zag
                    rotateLeft(p);
                    rotateRight(g);
                } else { // Zig-Zag
                    rotateRight(p);
                    rotateLeft(g);
                }
            }
        }
    }

    private Node findNode(I key) {
        Node curr = root;
        Node lastNonNull = null;
        while (curr != null) {
            lastNonNull = curr;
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
        if (lastNonNull != null) {
            splay(lastNonNull);
        }
        return null;
    }

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderToString(root, sb);
        sb.delete(sb.length() - 2, sb.length());
        sb.append("}");
        return sb.toString();
    }

    private void inOrderToString(Node node, StringBuilder sb) {
        if (node != null) {
            inOrderToString(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrderToString(node.right, sb);
        }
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
        if (key == null) return false;
        @SuppressWarnings("unchecked")
        I k = (I) key;
        return findNode(k) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) return true;
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public S get(Object key) {
        if (key == null) return null;
        I k = (I) key;
        Node node = findNode(k);
        return node == null ? null : node.value;
    }

    @Override
    public S put(I key, S value) {
        if (key == null) throw new NullPointerException("Key is null");
        if (root == null) {
            root = new Node(key, value, null);
            size++;
            return null;
        }
        Node node = findNode(key);
        if (node != null) {
            S oldVal = node.value;
            node.value = value;
            return oldVal;
        }

        Node oldRoot = root;
        Node newNode = new Node(key, value, null);
        int cmp = key.compareTo(oldRoot.key);
        if (cmp < 0) {
            newNode.left = oldRoot.left;
            if (newNode.left != null) newNode.left.parent = newNode;
            newNode.right = oldRoot;
            oldRoot.parent = newNode;
            oldRoot.left = null;
        } else {
            newNode.right = oldRoot.right;
            if (newNode.right != null) newNode.right.parent = newNode;
            newNode.left = oldRoot;
            oldRoot.parent = newNode;
            oldRoot.right = null;
        }
        root = newNode;
        size++;
        return null;
    }

    @Override
    public S remove(Object key) {
        if (key == null) return null;

        I k = (I) key;
        Node node = findNode(k);
        if (node == null) return null;

        S oldVal = node.value;
        if (node.left == null) {
            root = node.right;
            if (root != null) root.parent = null;
        } else {
            Node leftSubtree = node.left;
            leftSubtree.parent = null;
            root = leftSubtree;
            // Splay the maximum key of the left subtree
            Node maxNode = leftSubtree;
            while (maxNode.right != null) {
                maxNode = maxNode.right;
            }
            splay(maxNode);
            root.right = node.right;
            if (node.right != null) node.right.parent = root;
        }
        size--;
        return oldVal;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public I firstKey() {
        if (root == null) return null;
        Node curr = root;
        while (curr.left != null) {
            curr = curr.left;
        }
        splay(curr);
        return curr.key;
    }

    @Override
    public I lastKey() {
        if (root == null) return null;
        Node curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        splay(curr);
        return curr.key;
    }

    // вспомогательные методы
    private Node floorNode(Node node, I key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp == 0) return node;
        if (cmp < 0) return floorNode(node.left, key);
        Node r = floorNode(node.right, key);
        return r != null ? r : node;
    }

    private Node ceilingNode(Node node, I key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp == 0) return node;
        if (cmp > 0) return ceilingNode(node.right, key);
        Node l = ceilingNode(node.left, key);
        return l != null ? l : node;
    }

    private Node lowerNode(Node node, I key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp <= 0) return lowerNode(node.left, key);
        Node r = lowerNode(node.right, key);
        return r != null ? r : node;
    }

    private Node higherNode(Node node, I key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp >= 0) return higherNode(node.right, key);
        Node l = higherNode(node.left, key);
        return l != null ? l : node;
    }

    @Override
    public I lowerKey(I key) {
        Node n = lowerNode(root, key);
        if (n != null) {
            splay(n);
            return n.key;
        }
        return null;
    }

    @Override
    public I floorKey(I key) {
        Node n = floorNode(root, key);
        if (n != null) {
            splay(n);
            return n.key;
        }
        return null;
    }

    @Override
    public I ceilingKey(I key) {
        Node n = ceilingNode(root, key);
        if (n != null) {
            splay(n);
            return n.key;
        }
        return null;
    }

    @Override
    public I higherKey(I key) {
        Node n = higherNode(root, key);
        if (n != null) {
            splay(n);
            return n.key;
        }
        return null;
    }

    @Override
    public SortedMap<I, S> headMap(I toKey) {
        MySplayMap<I, S> map = new MySplayMap<>();
        headMapHelper(root, toKey, map);
        return map;
    }

    private void headMapHelper(Node node, I toKey, MySplayMap<I, S> map) {
        if (node == null) return;
        if (node.key.compareTo(toKey) < 0) {
            map.put(node.key, node.value);
            headMapHelper(node.left, toKey, map);
            headMapHelper(node.right, toKey, map);
        } else {
            headMapHelper(node.left, toKey, map);
        }
    }

    @Override
    public SortedMap<I, S> tailMap(I fromKey) {
        MySplayMap<I, S> map = new MySplayMap<>();
        tailMapHelper(root, fromKey, map);
        return map;
    }

    private void tailMapHelper(Node node, I fromKey, MySplayMap<I, S> map) {
        if (node == null) return;
        if (node.key.compareTo(fromKey) >= 0) {
            map.put(node.key, node.value);
            tailMapHelper(node.left, fromKey, map);
            tailMapHelper(node.right, fromKey, map);
        } else {
            tailMapHelper(node.right, fromKey, map);
        }
    }

    // Методы которые просто нужно унаследовать но не обязательно реализовывать
    @Override
    public Entry<I, S> lowerEntry(I key) { return null; }

    @Override
    public Entry<I, S> floorEntry(I key) { return null; }

    @Override
    public Entry<I, S> ceilingEntry(I key) { return null; }

    @Override
    public Entry<I, S> higherEntry(I key) { return null; }

    @Override
    public Entry<I, S> firstEntry() { return null; }

    @Override
    public Entry<I, S> lastEntry() { return null; }

    @Override
    public Entry<I, S> pollFirstEntry() { return null; }

    @Override
    public Entry<I, S> pollLastEntry() { return null; }

    @Override
    public NavigableMap<I, S> descendingMap() { return null; }

    @Override
    public NavigableSet<I> navigableKeySet() { return null; }

    @Override
    public NavigableSet<I> descendingKeySet() { return null; }

    @Override
    public NavigableMap<I, S> subMap(I fromKey, boolean fromInclusive, I toKey, boolean toInclusive) { return null; }

    @Override
    public NavigableMap<I, S> headMap(I toKey, boolean inclusive) { return null; }

    @Override
    public NavigableMap<I, S> tailMap(I fromKey, boolean inclusive) { return null; }

    @Override
    public Comparator<? super I> comparator() { return null; }

    @Override
    public SortedMap<I, S> subMap(I fromKey, I toKey) { return null; }

    @Override
    public void putAll(Map<? extends I, ? extends S> m) {}

    @Override
    public Set<I> keySet() { return null; }

    @Override
    public Collection<S> values() { return null; }

    @Override
    public Set<Entry<I, S>> entrySet() { return null; }
}