package by.it.group510902.yantsukevich.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean red;

        Node(Integer key, String value, Node nil) {
            this.key = key;
            this.value = value;
            this.left = nil;
            this.right = nil;
            this.parent = nil;
            this.red = true;
        }
    }

    private final Node NIL = new Node(null, null, null);
    private Node root = NIL;
    private int size;

    public MyRbMap() {
        NIL.red = false;
        NIL.left = NIL;
        NIL.right = NIL;
        NIL.parent = NIL;
    }

    private Node find(Node node, Integer key) {
        while (node != NIL) {
            int cmp = key.compareTo(node.key);

            if (cmp < 0) {
                node = node.left;
            } else if (cmp > 0) {
                node = node.right;
            } else {
                return node;
            }
        }

        return NIL;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;

        x.right = y.left;

        if (y.left != NIL) {
            y.left.parent = x;
        }

        y.parent = x.parent;

        if (x.parent == NIL) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }

        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        Node x = y.left;

        y.left = x.right;

        if (x.right != NIL) {
            x.right.parent = y;
        }

        x.parent = y.parent;

        if (y.parent == NIL) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }

        x.right = y;
        y.parent = x;
    }

    private void fixInsert(Node z) {
        while (z.parent.red) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;

                if (uncle.red) {
                    z.parent.red = false;
                    uncle.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }

                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;

                if (uncle.red) {
                    z.parent.red = false;
                    uncle.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }

                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateLeft(z.parent.parent);
                }
            }
        }

        root.red = false;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node existing = find(root, key);

        if (existing != NIL) {
            String oldValue = existing.value;
            existing.value = value;
            return oldValue;
        }

        Node z = new Node(key, value, NIL);
        Node parent = NIL;
        Node current = root;

        while (current != NIL) {
            parent = current;

            if (z.key.compareTo(current.key) < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        z.parent = parent;

        if (parent == NIL) {
            root = z;
        } else if (z.key.compareTo(parent.key) < 0) {
            parent.left = z;
        } else {
            parent.right = z;
        }

        size++;
        fixInsert(z);

        return null;
    }

    private Node minimum(Node node) {
        while (node.left != NIL) {
            node = node.left;
        }

        return node;
    }

    private Node maximum(Node node) {
        while (node.right != NIL) {
            node = node.right;
        }

        return node;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == NIL) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }

        v.parent = u.parent;
    }

    private void fixDelete(Node x) {
        while (x != root && !x.red) {
            if (x == x.parent.left) {
                Node w = x.parent.right;

                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }

                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.right.red) {
                        w.left.red = false;
                        w.red = true;
                        rotateRight(w);
                        w = x.parent.right;
                    }

                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.right.red = false;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;

                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }

                if (!w.right.red && !w.left.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.left.red) {
                        w.right.red = false;
                        w.red = true;
                        rotateLeft(w);
                        w = x.parent.left;
                    }

                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.left.red = false;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }

        x.red = false;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node z = find(root, (Integer) key);

        if (z == NIL) {
            return null;
        }

        String oldValue = z.value;
        Node y = z;
        Node x;
        boolean originalColor = y.red;

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            originalColor = y.red;
            x = y.right;

            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }

            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }

        size--;

        if (!originalColor) {
            fixDelete(x);
        }

        return oldValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = find(root, (Integer) key);
        return node == NIL ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer
                && find(root, (Integer) key) != NIL;
    }

    private boolean containsValue(Node node, String value) {
        if (node == NIL) {
            return false;
        }

        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }

        return containsValue(node.left, value)
                || containsValue(node.right, value);
    }

    @Override
    public boolean containsValue(Object value) {
        if (value != null && !(value instanceof String)) {
            return false;
        }

        return containsValue(root, (String) value);
    }

    private void buildString(Node node, StringBuilder result) {
        if (node == NIL) {
            return;
        }

        buildString(node.left, result);

        if (result.length() > 1) {
            result.append(", ");
        }

        result.append(node.key).append("=").append(node.value);

        buildString(node.right, result);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{");
        buildString(root, result);
        result.append("}");
        return result.toString();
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
        root = NIL;
        size = 0;
        NIL.parent = NIL;
    }

    @Override
    public Integer firstKey() {
        if (root == NIL) {
            throw new NoSuchElementException();
        }

        return minimum(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == NIL) {
            throw new NoSuchElementException();
        }

        return maximum(root).key;
    }

    private void copyRange(Node node, MyRbMap result,
                           Integer from, boolean hasFrom,
                           Integer to, boolean hasTo) {
        if (node == NIL) {
            return;
        }

        copyRange(node.left, result, from, hasFrom, to, hasTo);

        boolean aboveFrom = !hasFrom || node.key.compareTo(from) >= 0;
        boolean belowTo = !hasTo || node.key.compareTo(to) < 0;

        if (aboveFrom && belowTo) {
            result.put(node.key, node.value);
        }

        copyRange(node.right, result, from, hasFrom, to, hasTo);
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();
        copyRange(root, result, null, false, toKey, true);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException();
        }

        MyRbMap result = new MyRbMap();
        copyRange(root, result, fromKey, true, null, false);
        return result;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey, Integer toKey) {
        if (fromKey == null || toKey == null) {
            throw new NullPointerException();
        }

        if (fromKey.compareTo(toKey) > 0) {
            throw new IllegalArgumentException();
        }

        MyRbMap result = new MyRbMap();
        copyRange(root, result, fromKey, true, toKey, true);
        return result;
    }

    @Override
    public Set<Integer> keySet() {
        return null;
    }

    @Override
    public Collection<String> values() {
        return null;
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return null;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
    }
}