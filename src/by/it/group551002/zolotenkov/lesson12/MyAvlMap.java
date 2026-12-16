package by.it.group551002.zolotenkov.lesson12;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private Node head;
    private int size;
    private String res;

    private static class Node {
        String val;
        Node left;
        Node right;
        int key;
        int height;

        Node(int key, String val) {
            this.val = val;
            this.left = null;
            this.right = null;
            this.key = key;
            this.height = 0;
        }
    }

    public MyAvlMap() {
        this.size = 0;
        this.head = null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        appendInOrder(head, sb);
        return sb.append("}").toString();
    }

    private void appendInOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        appendInOrder(node.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(node.key).append("=").append(node.val);
        appendInOrder(node.right, sb);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    private Node find(int key) {
        Node node = head;
        while (node != null) {
            if (key < node.key) {
                node = node.left;
            } else if (key > node.key) {
                node = node.right;
            } else {
                return node;
            }
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return find((Integer) key) != null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = find((Integer) key);
        return node == null ? null : node.val;
    }

    private int getHeight(Node n) {
        return n == null ? -1 : n.height;
    }

    private int max(int a, int b) {
        return a > b ? a : b;
    }

    private void updateHeight(Node n) {
        n.height = 1 + max(getHeight(n.left), getHeight(n.right));
    }

    private Node rightRot(Node node) {
        Node l = node.left;
        node.left = l.right;
        l.right = node;
        updateHeight(node);
        updateHeight(l);
        return l;
    }

    private Node leftRot(Node node) {
        Node r = node.right;
        node.right = r.left;
        r.left = node;
        updateHeight(node);
        updateHeight(r);
        return r;
    }

    private Node balance(Node node) {
        updateHeight(node);
        int bf = getHeight(node.left) - getHeight(node.right);
        if (bf > 1) {
            if (getHeight(node.left.left) - getHeight(node.left.right) < 0) {
                node.left = leftRot(node.left);
            }
            return rightRot(node);
        } else if (bf < -1) {
            if (getHeight(node.right.left) - getHeight(node.right.right) > 0) {
                node.right = rightRot(node.right);
            }
            return leftRot(node);
        }
        return node;
    }

    private Node add(Node node, int key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = add(node.left, key, value);
        } else if (key > node.key) {
            node.right = add(node.right, key, value);
        } else {
            res = node.val;
            node.val = value;
            return node;
        }
        return balance(node);
    }

    @Override
    public String put(Integer key, String value) {
        res = null;
        head = add(head, key, value);
        return res;
    }

    private Node removeMin(Node node) {
        if (node.left == null) {
            return node.right;
        }
        node.left = removeMin(node.left);
        return balance(node);
    }

    private Node delete(Node node, int key) {
        if (node == null) {
            return null;
        }
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            res = node.val;
            size--;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node min = node.right;
            while (min.left != null) {
                min = min.left;
            }
            node.key = min.key;
            node.val = min.val;
            node.right = removeMin(node.right);
        }
        return balance(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        res = null;
        head = delete(head, (Integer) key);
        return res;
    }

    @Override
    public void clear() {
        head = null;
        size = 0;
    }

    /// /////////////////////////////////////////////  ///
    ///               дальше бога нет                  ///
    /// ////////////////////////////////////////////// ///

    @Override
    public Set<Integer> keySet() {
        return Set.of();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {

    }

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public Collection<String> values() {
        return List.of();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}
