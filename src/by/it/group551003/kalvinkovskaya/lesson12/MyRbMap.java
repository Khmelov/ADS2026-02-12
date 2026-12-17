package by.it.group551003.kalvinkovskaya.lesson12;

import java.util.NoSuchElementException;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private enum Color { RED, BLACK }

    private static class Node {
        Node left;
        Node right;
        Node parent;
        Integer key;
        String value;
        Color color;

        Node(Integer key, String value, Color color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    public MyRbMap() {
        this.root = null;
        this.size = 0;
    }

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

    @Override
    public Integer firstKey() {
        if (isEmpty()) throw new NoSuchElementException("Map is empty");
        Node curr = root;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr.key;
    }

    @Override
    public Integer lastKey() {
        if (isEmpty()) throw new NoSuchElementException("Map is empty");
        Node curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.key;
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

    private StringBuilder getStrInOrder(StringBuilder str, Node n) {
        if (n == null) return str;
        getStrInOrder(str, n.left);
        str.append(n.key).append("=").append(n.value).append(", ");
        getStrInOrder(str, n.right);
        return str;
    }

    @Override
    public String toString() {
        if (size == 0) return "{}";

        StringBuilder str = new StringBuilder();
        str.append("{");
        str = getStrInOrder(str, root);

        if (str.length() >= 2) {
            str.delete(str.length() - 2, str.length());
        }

        str.append("}");
        return str.toString();
    }

    @Override
    public String get(Object key) {
        if (key == null)
            return null;

        Integer k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            int cmp = k.compareTo(curr.key);
            if (cmp == 0)
                return curr.value;
            else
                if (cmp < 0)
                    curr = curr.left;
            else {
                curr = curr.right;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key == null) return false;

        Integer k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            int cmp = k.compareTo(curr.key);
            if (cmp == 0)
                return true;
            else
                if (cmp < 0)
                    curr = curr.left;
            else {
                curr = curr.right;
            }
        }
        return false;
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) return false;
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node n, Object value) {
        if (n == null) return false;
        if (value.equals(n.value)) return true;
        return containsValueRecursive(n.left, value) || containsValueRecursive(n.right, value);
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException("Ключ toKey не может быть null");
        }

        MyRbMap result = new MyRbMap();
        collectHeadMap(this.root, toKey, result);
        return result;
    }

    private void collectHeadMap(Node node, Integer toKey, MyRbMap result) {
        if (node == null) {
            return;
        }
        collectHeadMap(node.left, toKey, result);
        if (node.key < toKey) {
            result.put(node.key, node.value);
            collectHeadMap(node.right, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException("Ключ fromKey не может быть null");
        }

        MyRbMap result = new MyRbMap();
        collectTailMap(this.root, fromKey, result);
        return result;
    }


    private void collectTailMap(Node node, Integer fromKey, MyRbMap result) {
        if (node == null) {
            return;
        }

        if (node.key >= fromKey) {
            collectTailMap(node.left, fromKey, result);
            result.put(node.key, node.value);
            collectTailMap(node.right, fromKey, result);
        } else {
            collectTailMap(node.right, fromKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey == null || toKey == null) throw new NullPointerException();
        if (fromKey > toKey) throw new IllegalArgumentException("fromKey > toKey");
        MyRbMap result = new MyRbMap();
        collectSubMap(this.root, fromKey, toKey, result);
        return result;
    }

    private void collectSubMap(Node node, Integer fromKey, Integer toKey, MyRbMap result) {
        if (node == null) return;
        if (node.key >= fromKey) {
            collectSubMap(node.left, fromKey, toKey, result);
        }
        if (node.key >= fromKey && node.key < toKey) {
            result.put(node.key, node.value);
        }
        if (node.key < toKey) {
            collectSubMap(node.right, fromKey, toKey, result);
        }
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("Ключ не может быть null");

        if (root == null) {
            root = new Node(key, value, Color.BLACK);
            size = 1;
            return null;
        }

        Node curr = root;
        Node p = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                String oldVal = curr.value;
                curr.value = value;
                return oldVal;
            }

            p = curr;
            if (cmp < 0)
                curr = curr.left;
            else
                curr = curr.right;

        }

        Node newNode = new Node(key, value, Color.RED);
        newNode.parent = p;
        if (newNode.key < p.key)
            p.left = newNode;
        else
            p.right = newNode;
        fixInsertion(newNode);
        size++;
        return null;
    }

    private void fixInsertion(Node node) {
        while (node.parent != null && node.parent.color == Color.RED) {

            if (node.parent == node.parent.parent.left) {
                Node uncle = node.parent.parent.right;

                if (uncle != null && uncle.color == Color.RED) {
                    node.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    node.parent.parent.color = Color.RED;
                    node = node.parent.parent;
                }
                else {
                    if (node == node.parent.right) {
                        node = node.parent;
                        rotateLeft(node);
                    }
                    node.parent.color = Color.BLACK;
                    node.parent.parent.color = Color.RED;
                    rotateRight(node.parent.parent);
                }
            }
            else {
                Node uncle = node.parent.parent.left;
                if (uncle != null && uncle.color == Color.RED) {
                    node.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    node.parent.parent.color = Color.RED;
                    node = node.parent.parent;
                } else {
                    if (node == node.parent.left) {
                        node = node.parent;
                        rotateRight(node);
                    }
                    node.parent.color = Color.BLACK;
                    node.parent.parent.color = Color.RED;
                    rotateLeft(node.parent.parent);
                }
            }
        }
        root.color = Color.BLACK;
    }

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null;
    }

    private void fixDeletion(Node x, Node xParent) {
        while (x != root && (x == null || x.color == Color.BLACK)) {

            if (x == xParent.left) {
                Node w = xParent.right;

                if (w.color == Color.RED) {
                    w.color = Color.BLACK;
                    xParent.color = Color.RED;
                    rotateLeft(xParent);
                    w = xParent.right;
                }

                if ((w.left == null || w.left.color == Color.BLACK) &&
                        (w.right == null || w.right.color == Color.BLACK)) {
                    w.color = Color.RED;
                    x = xParent;
                    xParent = x.parent;
                }
                else {
                    if (w.right == null || w.right.color == Color.BLACK) {
                        if (w.left != null) w.left.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateRight(w);
                        w = xParent.right;
                    }
                    w.color = xParent.color;
                    xParent.color = Color.BLACK;
                    if (w.right != null) w.right.color = Color.BLACK;
                    rotateLeft(xParent);
                    x = root;
                }
            }
            else {
                Node w = xParent.left;
                if (w.color == Color.RED) {
                    w.color = Color.BLACK;
                    xParent.color = Color.RED;
                    rotateRight(xParent);
                    w = xParent.left;
                }
                if ((w.right == null || w.right.color == Color.BLACK) &&
                        (w.left == null || w.left.color == Color.BLACK)) {
                    w.color = Color.RED;
                    x = xParent;
                    xParent = x.parent;
                } else {
                    if (w.left == null || w.left.color == Color.BLACK) {
                        if (w.right != null) w.right.color = Color.BLACK;
                        w.color = Color.RED;
                        rotateLeft(w);
                        w = xParent.left;
                    }
                    w.color = xParent.color;
                    xParent.color = Color.BLACK;
                    if (w.left != null) w.left.color = Color.BLACK;
                    rotateRight(xParent);
                    x = root;
                }
            }
        }
        if (x != null) x.color = Color.BLACK;
    }

    @Override
    public String remove(Object key) {
        if (key == null || root == null) return null;

        Node curr = root;
        while (curr != null) {
            int cmp = ((Integer) key).compareTo(curr.key);
            if (cmp == 0) break;
            curr = (cmp < 0) ? curr.left : curr.right;
        }
        if (curr == null) return null;

        String oldValue = curr.value;
        Node y = curr;
        Color yOriginalColor = y.color;
        Node x, xParent;

        if (curr.left == null) {
            x = curr.right;
            xParent = curr.parent;
            transplant(curr, curr.right);
        }
        else if (curr.right == null) {
            x = curr.left;
            xParent = curr.parent;
            transplant(curr, curr.left);
        }
        else {
            y = minimum(curr.right);
            yOriginalColor = y.color;
            x = y.right;

            if (y.parent == curr) {
                xParent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = curr.right;
                y.right.parent = y;
            }
            transplant(curr, y);
            y.left = curr.left;
            y.left.parent = y;
            y.color = curr.color;
        }

        if (yOriginalColor == Color.BLACK) {
            fixDeletion(x, xParent);
        }

        size--;
        if (root != null) root.color = Color.BLACK;
        return oldValue;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null)
            root = v;
        else
            if (u == u.parent.left)
                u.parent.left = v;
        else {
                u.parent.right = v;
            }
        if (v != null)
            v.parent = u.parent;
    }

    private Node minimum(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException("Not implemented");
    }

}
