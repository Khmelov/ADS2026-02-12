package by.it.group551001.romanov.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {
    private static class Node {
        int key;
        String value;
        int height = 1;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;
    private String lastValue;
    private boolean lastFound;

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        appendInOrder(root, sb);
        sb.append('}');
        return sb.toString();
    }

    private void appendInOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        appendInOrder(n.left, sb);
        if (sb.length() > 1) {            // в строке уже есть что-то кроме "{"
            sb.append(", ");              // значит нужен разделитель
        }
        sb.append(n.key).append('=').append(n.value);
        appendInOrder(n.right, sb);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("null keys are not supported");
        lastValue = null;                      // сбрасываем "результат прошлой операции"
        root = insert(root, key, value);       // корень мог измениться из-за поворота
        return lastValue;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) {
            size++;
            return new Node(key, value);
        }
        if (key < n.key) {
            n.left = insert(n.left, key, value);
        } else if (key > n.key) {
            n.right = insert(n.right, key, value);
        } else {
            lastValue = n.value;
            n.value = value;
            return n;
        }
        return rebalance(n);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        lastValue = null;
        lastFound = false;
        root = delete(root, (Integer) key);
        if (lastFound) size--;
        return lastValue;
    }

    private Node delete(Node n, int key) {
        if (n == null) return null;

        if (key < n.key) {
            n.left = delete(n.left, key);
        } else if (key > n.key) {
            n.right = delete(n.right, key);
        } else {
            lastFound = true;
            lastValue = n.value;

            if (n.left == null) return n.right;
            if (n.right == null) return n.left;

            Node succ = minimum(n.right);
            n.key = succ.key;
            n.value = succ.value;
            n.right = deleteMin(n.right);
        }
        return rebalance(n);
    }

    private Node deleteMin(Node n) {
        if (n.left == null) return n.right;
        n.left = deleteMin(n.left);
        return rebalance(n);
    }

    @Override
    public String get(Object key) {
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != null;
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

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            if (k < cur.key) cur = cur.left;
            else if (k > cur.key) cur = cur.right;
            else return cur;
        }
        return null;
    }

    private Node minimum(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;      // поддерево b переходит к y
        x.right = y;
        updateHeight(y);       // сначала нижний узел (y), потом верхний (x)
        updateHeight(x);
        return x;              // новый корень этого поддерева
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node rebalance(Node n) {
        updateHeight(n);
        int bf = balance(n);

        if (bf > 1) {                              // перекос влево
            if (balance(n.left) < 0) {             // случай LR
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);                 // случаи LL и LR
        }
        if (bf < -1) {                             // перекос вправо
            if (balance(n.right) > 0) {            // случай RL
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);                  // случаи RR и RL
        }
        return n;                                  // баланс в норме, ничего не делаем
    }

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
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
}