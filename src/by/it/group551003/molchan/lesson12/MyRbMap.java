package by.it.group551003.molchan.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    //Создайте class MyRbMap, который реализует интерфейс SortedMap<Integer, String>
    //и работает на основе красно-черного дерева
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        boolean isRed;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.isRed = true;
        }
    }

    private Node root;
    private int size = 0;

    private boolean isNodeRed(Node node) {
        return node != null && node.isRed;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        newRoot.isRed = node.isRed;
        node.isRed = true;
        return newRoot;
    }

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        newRoot.isRed = node.isRed;
        node.isRed = true;
        return newRoot;
    }

    private void flipColors(Node node) {
        node.isRed = !node.isRed;
        node.left.isRed = !node.left.isRed;
        node.right.isRed = !node.right.isRed;
    }

    private Node fixUp(Node node) {
        if (isNodeRed(node.right) && !isNodeRed(node.left)) {
            node = rotateLeft(node);
        }
        if (isNodeRed(node.left) && isNodeRed(node.left.left)) {
            node = rotateRight(node);
        }
        if (isNodeRed(node.left) && isNodeRed(node.right)) {
            flipColors(node);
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
        return fixUp(node);
    }

    private Node moveRedLeft(Node node) {
        flipColors(node);
        if (isNodeRed(node.right.left)) {
            node.right = rotateRight(node.right);
            node = rotateLeft(node);
            flipColors(node);
        }
        return node;
    }

    private Node moveRedRight(Node node) {
        flipColors(node);
        if (isNodeRed(node.left.left)) {
            node = rotateRight(node);
            flipColors(node);
        }
        return node;
    }

    private Node deleteMin(Node node) {
        if (node.left == null) {
            return null;
        }
        if (!isNodeRed(node.left) && !isNodeRed(node.left.left)) {
            node = moveRedLeft(node);
        }
        node.left = deleteMin(node.left);
        return fixUp(node);
    }

    private Node delete(Node node, int key) {
        if (key < node.key) {
            if (!isNodeRed(node.left) && !isNodeRed(node.left.left)) {
                node = moveRedLeft(node);
            }
            node.left = delete(node.left, key);
        } else {
            if (isNodeRed(node.left)) {
                node = rotateRight(node);
            }
            if (key == node.key && node.right == null) {
                return null;
            }
            if (!isNodeRed(node.right) && !isNodeRed(node.right.left)) {
                node = moveRedRight(node);
            }
            if (key == node.key) {
                Node minNode = node.right;
                while (minNode.left != null) {
                    minNode = minNode.left;
                }
                node.key = minNode.key;
                node.value = minNode.value;
                node.right = deleteMin(node.right);
            } else {
                node.right = delete(node.right, key);
            }
        }
        return fixUp(node);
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

    private boolean hasValue(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return hasValue(node.left, value) || hasValue(node.right, value);
    }

    private void copyHead(Node node, int toKey, MyRbMap target) {
        if (node != null) {
            copyHead(node.left, toKey, target);
            if (node.key < toKey) {
                target.put(node.key, node.value);
                copyHead(node.right, toKey, target);
            }
        }
    }

    private void copyTail(Node node, int fromKey, MyRbMap target) {
        if (node != null) {
            if (node.key >= fromKey) {
                copyTail(node.left, fromKey, target);
                target.put(node.key, node.value);
            }
            copyTail(node.right, fromKey, target);
        }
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
        root.isRed = false;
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
        if (!isNodeRed(root.left) && !isNodeRed(root.right)) {
            root.isRed = true;
        }
        root = delete(root, (Integer) key);
        if (root != null) {
            root.isRed = false;
        }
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
    public boolean containsValue(Object value) {
        return hasValue(root, value);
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

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        copyHead(root, toKey, result);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        copyTail(root, fromKey, result);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return null;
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