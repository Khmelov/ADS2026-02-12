package by.it.group510902.Borisyuk.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED;
        }
    }

    private Node root;
    private int size;

    private final Integer fromKey;
    private final Integer toKey;

    public MyRbMap() {
        this.fromKey = null;
        this.toKey = null;
    }

    private MyRbMap(Node root, int size, Integer fromKey, Integer toKey) {
        this.root = root;
        this.size = size;
        this.fromKey = fromKey;
        this.toKey = toKey;
    }

    private boolean inRange(int key) {
        if (fromKey != null && key < fromKey) return false;
        if (toKey != null && key >= toKey) return false;
        return true;
    }

    @Override
    public int size() {
        if (fromKey == null && toKey == null) return size;
        return countRange(root);
    }

    private int countRange(Node node) {
        if (node == null) return 0;
        int count = inRange(node.key) ? 1 : 0;
        return count + countRange(node.left) + countRange(node.right);
    }

    @Override public boolean isEmpty() { return size() == 0; }

    @Override
    public void clear() {
        if (fromKey == null && toKey == null) {
            root = null;
            size = 0;
        } else {
            while (true) {
                Integer keyToRemove = findAnyInRange(root);
                if (keyToRemove == null) break;
                remove(keyToRemove);
            }
        }
    }

    private Integer findAnyInRange(Node node) {
        if (node == null) return null;
        if (inRange(node.key)) return node.key;
        Integer left = findAnyInRange(node.left);
        if (left != null) return left;
        return findAnyInRange(node.right);
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        int intKey = (Integer) key;
        if (!inRange(intKey)) return false;
        return findNode(intKey) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node node, Object value) {
        if (node == null) return false;
        if (inRange(node.key)) {
            if (value == null && node.value == null) return true;
            if (value != null && value.equals(node.value)) return true;
        }
        return containsValueHelper(node.left, value) || containsValueHelper(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        int intKey = (Integer) key;
        if (!inRange(intKey)) return null;
        Node node = findNode(intKey);
        return node == null ? null : node.value;
    }

    private Node findNode(int key) {
        Node current = root;
        while (current != null) {
            if (key == current.key) return current;
            current = (key < current.key) ? current.left : current.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        if (!inRange(key)) throw new IllegalArgumentException();

        if (root == null) {
            root = new Node(key, value);
            root.color = BLACK;
            size++;
            return null;
        }

        Node current = root;
        Node parent = null;
        while (current != null) {
            parent = current;
            if (key == current.key) {
                String old = current.value;
                current.value = value;
                return old;
            }
            current = (key < current.key) ? current.left : current.right;
        }

        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (key < parent.key) parent.left = newNode;
        else parent.right = newNode;

        size++;
        fixAfterInsertion(newNode);
        return null;
    }

    private void fixAfterInsertion(Node x) {
        while (x != root && x.parent.color == RED) {
            if (x.parent == x.parent.parent.left) {
                Node y = x.parent.parent.right;
                if (y != null && y.color == RED) {
                    x.parent.color = BLACK;
                    y.color = BLACK;
                    x.parent.parent.color = RED;
                    x = x.parent.parent;
                } else {
                    if (x == x.parent.right) {
                        x = x.parent;
                        rotateLeft(x);
                    }
                    x.parent.color = BLACK;
                    x.parent.parent.color = RED;
                    rotateRight(x.parent.parent);
                }
            } else {
                Node y = x.parent.parent.left;
                if (y != null && y.color == RED) {
                    x.parent.color = BLACK;
                    y.color = BLACK;
                    x.parent.parent.color = RED;
                    x = x.parent.parent;
                } else {
                    if (x == x.parent.left) {
                        x = x.parent;
                        rotateRight(x);
                    }
                    x.parent.color = BLACK;
                    x.parent.parent.color = RED;
                    rotateLeft(x.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int intKey = (Integer) key;
        if (!inRange(intKey)) return null;

        Node node = findNode(intKey);
        if (node == null) return null;

        String oldValue = node.value;
        deleteNode(node);
        size--;
        return oldValue;
    }

    private void deleteNode(Node p) {
        if (p.left != null && p.right != null) {
            Node s = successor(p);
            p.key = s.key;
            p.value = s.value;
            p = s;
        }

        Node replacement = (p.left != null) ? p.left : p.right;

        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) root = replacement;
            else if (p == p.parent.left) p.parent.left = replacement;
            else p.parent.right = replacement;

            p.left = p.right = p.parent = null;
            if (p.color == BLACK) fixAfterDeletion(replacement);
        } else if (p.parent == null) {
            root = null;
        } else {
            if (p.color == BLACK) fixAfterDeletion(p);
            if (p.parent != null) {
                if (p == p.parent.left) p.parent.left = null;
                else if (p == p.parent.right) p.parent.right = null;
                p.parent = null;
            }
        }
    }

    private void fixAfterDeletion(Node x) {
        while (x != root && colorOf(x) == BLACK) {
            if (x == leftOf(parentOf(x))) {
                Node sib = rightOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateLeft(parentOf(x));
                    sib = rightOf(parentOf(x));
                }
                if (colorOf(leftOf(sib)) == BLACK && colorOf(rightOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                } else {
                    if (colorOf(rightOf(sib)) == BLACK) {
                        setColor(leftOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateRight(sib);
                        sib = rightOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(rightOf(sib), BLACK);
                    rotateLeft(parentOf(x));
                    x = root;
                }
            } else {
                Node sib = leftOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateRight(parentOf(x));
                    sib = leftOf(parentOf(x));
                }
                if (colorOf(rightOf(sib)) == BLACK && colorOf(leftOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                } else {
                    if (colorOf(leftOf(sib)) == BLACK) {
                        setColor(rightOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateLeft(sib);
                        sib = leftOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(leftOf(sib), BLACK);
                    rotateRight(parentOf(x));
                    x = root;
                }
            }
        }
        setColor(x, BLACK);
    }

    @Override public Comparator<? super Integer> comparator() { return null; }

    @Override
    public Integer firstKey() {
        Node node = root;
        if (node == null) throw new java.util.NoSuchElementException();
        Node minNode = null;
        while (node != null) {
            if (inRange(node.key)) { minNode = node; node = node.left; }
            else if (fromKey != null && node.key < fromKey) node = node.right;
            else node = node.left;
        }
        if (minNode == null) throw new java.util.NoSuchElementException();
        return minNode.key;
    }
    @Override
    public Integer lastKey() {
        Node node = root;
        if (node == null) throw new java.util.NoSuchElementException();
        Node maxNode = null;
        while (node != null) {
            if (inRange(node.key)) { maxNode = node; node = node.right; }
            else if (toKey != null && node.key >= toKey) node = node.left;
            else node = node.right;
        }
        if (maxNode == null) throw new java.util.NoSuchElementException();
        return maxNode.key;
    }
    @Override public SortedMap<Integer, String> headMap(Integer toKey) { return new MyRbMap(this.root, this.size, this.fromKey, toKey); }
    @Override public SortedMap<Integer, String> tailMap(Integer fromKey) { return new MyRbMap(this.root, this.size, fromKey, this.toKey); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { return new MyRbMap(this.root, this.size, fromKey, toKey); }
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
        if (inRange(node.key)) sb.append(node.key).append("=").append(node.value).append(", ");
        toStringHelper(node.right, sb);
    }
    private Node successor(Node t) {
        if (t == null) return null;
        if (t.right != null) { Node p = t.right; while (p.left != null) p = p.left; return p; }
        Node p = t.parent; Node ch = t;
        while (p != null && ch == p.right) { ch = p; p = p.parent; }
        return p;
    }
    private boolean colorOf(Node p) { return p == null ? BLACK : p.color; }
    private void setColor(Node p, boolean c) { if (p != null) p.color = c; }
    private Node leftOf(Node p) { return p == null ? null : p.left; }
    private Node rightOf(Node p) { return p == null ? null : p.right; }
    private Node parentOf(Node p) { return p == null ? null : p.parent; }
    private void rotateLeft(Node p) {
        if (p != null) {
            Node r = p.right; p.right = r.left; if (r.left != null) r.left.parent = p;
            r.parent = p.parent; if (p.parent == null) root = r; else if (p.parent.left == p) p.parent.left = r; else p.parent.right = r;
            r.left = p; p.parent = r;
        }
    }
    private void rotateRight(Node p) {
        if (p != null) {
            Node l = p.left; p.left = l.right; if (l.right != null) l.right.parent = p;
            l.parent = p.parent; if (p.parent == null) root = l; else if (p.parent.right == p) p.parent.right = l; else p.parent.left = l;
            l.right = p; p.parent = l;
        }
    }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}