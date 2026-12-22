package by.it.group551003.molchan.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    //Создайте class MyAvlMap, который реализует интерфейс Map<Integer, String>
    //и работает на основе АВЛ-дерева
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        int height;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size = 0;

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    private void updateHeight(Node node) {
        int leftHeight = height(node.left);
        int rightHeight = height(node.right);
        if (leftHeight > rightHeight) {
            node.height = leftHeight + 1;
        } else {
            node.height = rightHeight + 1;
        }
    }

    private int balance(Node node) {
        return height(node.left) - height(node.right);
    }

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private Node rebalance(Node node) {
        updateHeight(node);
        if (balance(node) > 1) {
            if (balance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (balance(node) < -1) {
            if (balance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) {
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else {
            node.right = insert(node.right, key, value);
        }
        return rebalance(node);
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
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node minNode = node.right;
            while (minNode.left != null) {
                minNode = minNode.left;
            }
            node.key = minNode.key;
            node.value = minNode.value;
            node.right = delete(node.right, minNode.key);
        }
        return rebalance(node);
    }

    private Node findNode(int key) {
        Node node = root;
        while (node != null && node.key != key) {
            if (key < node.key) {
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return node;
    }

    private String entriesToString(Node node) {
        if (node == null) {
            return "";
        }
        String result = node.key + "=" + node.value;
        String left = entriesToString(node.left);
        String right = entriesToString(node.right);
        if (!left.isEmpty()) {
            result = left + ", " + result;
        }
        if (!right.isEmpty()) {
            result = result + ", " + right;
        }
        return result;
    }

    @Override
    public String toString() {
        return "{" + entriesToString(root) + "}";
    }

    @Override
    public String put(Integer key, String value) {
        Node node = findNode(key);
        if (node != null) {
            String oldValue = node.value;
            node.value = value;
            return oldValue;
        }
        root = insert(root, key, value);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node node = findNode((Integer) key);
        if (node == null) {
            return null;
        }
        String oldValue = node.value;
        root = delete(root, (Integer) key);
        size--;
        return oldValue;
    }

    @Override
    public String get(Object key) {
        Node node = findNode((Integer) key);
        if (node == null) {
            return null;
        }
        return node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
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

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public void putAll(Map m) {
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
    public Set<Map.Entry<Integer, String>> entrySet() {
        return null;
    }

}