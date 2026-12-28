package by.it.group510902.paleychik.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        boolean color;
        Node left;
        Node right;
        Node parent;

        Node(int key, String value, boolean color, Node parent) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    private final Integer fromKey;
    private final Integer toKey;

    public MyRbMap() {
        this.root = null;
        this.size = 0;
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
        if (fromKey != null && key < fromKey) {
            return false;
        }
        if (toKey != null && key >= toKey) {
            return false;
        }
        return true;
    }


    private boolean isRed(Node node) {
        return node != null && node.color == RED;
    }

    private boolean colorOf(Node node) {
        return node == null ? BLACK : node.color;
    }

    private Node parentOf(Node node) {
        return node == null ? null : node.parent;
    }

    private void setColor(Node node, boolean color) {
        if (node != null) {
            node.color = color;
        }
    }

    private Node leftOf(Node node) {
        return node == null ? null : node.left;
    }

    private Node rightOf(Node node) {
        return node == null ? null : node.right;
    }

    private void rotateLeft(Node p) {
        if (p != null) {
            Node r = p.right;
            p.right = r.left;
            if (r.left != null) {
                r.left.parent = p;
            }
            r.parent = p.parent;
            if (p.parent == null) {
                root = r;
            } else if (p.parent.left == p) {
                p.parent.left = r;
            } else {
                p.parent.right = r;
            }
            r.left = p;
            p.parent = r;
        }
    }

    private void rotateRight(Node p) {
        if (p != null) {
            Node l = p.left;
            p.left = l.right;
            if (l.right != null) {
                l.right.parent = p;
            }
            l.parent = p.parent;
            if (p.parent == null) {
                root = l;
            } else if (p.parent.right == p) {
                p.parent.right = l;
            } else {
                p.parent.left = l;
            }
            l.right = p;
            p.parent = l;
        }
    }

    private void fixAfterInsertion(Node x) {
        x.color = RED;

        while (x != null && x != root && x.parent.color == RED) {
            if (parentOf(x) == leftOf(parentOf(parentOf(x)))) {
                Node y = rightOf(parentOf(parentOf(x)));
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } else {
                    if (x == rightOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateLeft(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateRight(parentOf(parentOf(x)));
                }
            } else {
                Node y = leftOf(parentOf(parentOf(x)));
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } else {
                    if (x == leftOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateRight(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateLeft(parentOf(parentOf(x)));
                }
            }
        }
        root.color = BLACK;
    }

    private Node getNode(int key) {
        Node curr = root;
        while (curr != null) {
            if (key < curr.key) {
                curr = curr.left;
            } else if (key > curr.key) {
                curr = curr.right;
            } else {
                return curr;
            }
        }
        return null;
    }

    private Node successor(Node t) {
        if (t == null) {
            return null;
        } else if (t.right != null) {
            Node p = t.right;
            while (p.left != null) {
                p = p.left;
            }
            return p;
        } else {
            Node p = t.parent;
            Node ch = t;
            while (p != null && ch == p.right) {
                ch = p;
                p = p.parent;
            }
            return p;
        }
    }

    private void deleteNode(Node p) {
        size--;

        if (p.left != null && p.right != null) {
            Node s = successor(p);
            p.key = s.key;
            p.value = s.value;
            p = s;
        }

        Node replacement = (p.left != null ? p.left : p.right);

        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) {
                root = replacement;
            } else if (p == p.parent.left) {
                p.parent.left = replacement;
            } else {
                p.parent.right = replacement;
            }

            p.left = p.right = p.parent = null;

            if (p.color == BLACK) {
                fixAfterDeletion(replacement);
            }
        } else if (p.parent == null) {
            root = null;
        } else {
            if (p.color == BLACK) {
                fixAfterDeletion(p);
            }

            if (p.parent != null) {
                if (p == p.parent.left) {
                    p.parent.left = null;
                } else if (p == p.parent.right) {
                    p.parent.right = null;
                }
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

    @Override
    public int size() {
        if (fromKey == null && toKey == null) {
            return size;
        }
        int count = 0;
        Node curr = getFirstNode();
        while (curr != null && inRange(curr.key)) {
            count++;
            curr = successor(curr);
        }
        return count;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void clear() {
        if (fromKey == null && toKey == null) {
            root = null;
            size = 0;
        } else {
            Node curr = getFirstNode();
            while (curr != null && inRange(curr.key)) {
                Node next = successor(curr);
                remove(curr.key);
                curr = next;
            }
        }
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) {
            return false;
        }
        int k = (Integer) key;
        return inRange(k) && getNode(k) != null;
    }

    private boolean containsValueNode(Node node, String value) {
        if (node == null) {
            return false;
        }
        if (inRange(node.key)) {
            if (value == null ? node.value == null : value.equals(node.value)) {
                return true;
            }
        }
        return containsValueNode(node.left, value) || containsValueNode(node.right, value);
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueNode(root, (String) value);
    }

    @Override
    public String get(Object key) {
        if (key == null) {
            return null;
        }
        int k = (Integer) key;
        if (!inRange(k)) {
            return null;
        }
        Node node = getNode(k);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }
        if (!inRange(key)) {
            throw new IllegalArgumentException("Key out of range");
        }

        Node t = root;
        if (t == null) {
            root = new Node(key, value, BLACK, null);
            size = 1;
            return null;
        }

        Node parent;
        int cmp;
        do {
            parent = t;
            cmp = key.compareTo(t.key);
            if (cmp < 0) {
                t = t.left;
            } else if (cmp > 0) {
                t = t.right;
            } else {
                String oldVal = t.value;
                t.value = value;
                return oldVal;
            }
        } while (t != null);

        Node e = new Node(key, value, BLACK, parent);
        if (cmp < 0) {
            parent.left = e;
        } else {
            parent.right = e;
        }

        fixAfterInsertion(e);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (key == null) {
            return null;
        }
        int k = (Integer) key;
        if (!inRange(k)) {
            return null;
        }
        Node p = getNode(k);
        if (p == null) {
            return null;
        }
        String oldValue = p.value;
        deleteNode(p);
        return oldValue;
    }

    private Node getFirstNode() {
        Node curr = root;
        if (curr == null) {
            return null;
        }
        while (curr.left != null) {
            curr = curr.left;
        }
        while (curr != null && fromKey != null && curr.key < fromKey) {
            curr = successor(curr);
        }
        return curr;
    }

    private Node getLastNode() {
        Node curr = root;
        if (curr == null) {
            return null;
        }
        while (curr.right != null) {
            curr = curr.right;
        }
        while (curr != null && toKey != null && curr.key >= toKey) {
            Node p = curr.parent;
            Node ch = curr;
            while (p != null && ch == p.left) {
                ch = p;
                p = p.parent;
            }
            curr = p;
        }
        return curr;
    }

    @Override
    public Integer firstKey() {
        Node n = getFirstNode();
        if (n == null || !inRange(n.key)) {
            throw new NoSuchElementException();
        }
        return n.key;
    }

    @Override
    public Integer lastKey() {
        Node n = getLastNode();
        if (n == null || !inRange(n.key)) {
            throw new NoSuchElementException();
        }
        return n.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }
        return new MyRbMap(root, size, fromKey, toKey);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }
        return new MyRbMap(root, size, fromKey, toKey);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey == null || toKey == null) {
            throw new NullPointerException();
        }
        if (fromKey > toKey) {
            throw new IllegalArgumentException();
        }
        return new MyRbMap(root, size, fromKey, toKey);
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        if (inRange(node.key)) {
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(node.key).append("=").append(node.value);
        }
        inOrder(node.right, sb);
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }


    @Override public void putAll(java.util.Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}