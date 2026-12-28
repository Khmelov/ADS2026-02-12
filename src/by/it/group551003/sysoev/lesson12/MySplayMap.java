package by.it.group551003.sysoev.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private Node root;
    private int size;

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

    private void rotateLeft(Node node) {
        Node right = node.right;
        if (right == null) return;

        node.right = right.left;
        if (right.left != null) {
            right.left.parent = node;
        }

        right.parent = node.parent;

        if (node.parent == null) {
            root = right;
        } else if (node == node.parent.left) {
            node.parent.left = right;
        } else {
            node.parent.right = right;
        }

        right.left = node;
        node.parent = right;
    }

    private void rotateRight(Node node) {
        Node left = node.left;
        if (left == null) return;

        node.left = left.right;
        if (left.right != null) {
            left.right.parent = node;
        }

        left.parent = node.parent;

        if (node.parent == null) {
            root = left;
        } else if (node == node.parent.left) {
            node.parent.left = left;
        } else {
            node.parent.right = left;
        }

        left.right = node;
        node.parent = left;
    }

    private void splay(Node node) {
        while (node != null && node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;

            if (grandparent == null) {
                if (node == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            } else if (node == parent.left && parent == grandparent.left) {
                rotateRight(grandparent);
                rotateRight(parent);
            } else if (node == parent.right && parent == grandparent.right) {
                rotateLeft(grandparent);
                rotateLeft(parent);
            } else if (node == parent.right && parent == grandparent.left) {
                rotateLeft(parent);
                rotateRight(grandparent);
            } else {
                rotateRight(parent);
                rotateLeft(grandparent);
            }
        }
    }

    private Node findNode(Integer key) {
        if (key == null) return null;

        Node current = root;
        Node last = null;

        while (current != null) {
            last = current;
            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                splay(current);
                return current;
            }

            current = cmp < 0 ? current.left : current.right;
        }

        if (last != null) {
            splay(last);
        }

        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Ключ не может быть null");
        }

        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;
            int cmp = key.compareTo(current.key);

            if (cmp == 0) {
                String oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            }

            current = cmp < 0 ? current.left : current.right;
        }

        Node node = new Node(key, value);
        node.parent = parent;

        if (key.compareTo(parent.key) < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }

        size++;
        splay(node);

        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;

        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer
                && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null) return false;

        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }

        return containsValue(node.left, value)
                || containsValue(node.right, value);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;

        Node node = findNode((Integer) key);
        if (node == null) return null;

        String oldValue = node.value;
        splay(node);

        Node left = root.left;
        Node right = root.right;

        if (left != null) left.parent = null;
        if (right != null) right.parent = null;

        root.left = null;
        root.right = null;

        if (left == null) {
            root = right;
        } else {
            root = left;

            Node maximum = left;
            while (maximum.right != null) {
                maximum = maximum.right;
            }

            splay(maximum);
            root.right = right;

            if (right != null) {
                right.parent = root;
            }
        }

        size--;
        return oldValue;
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
        root = null;
        size = 0;
    }

    private Node minimum(Node node) {
        if (node == null) return null;

        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    private Node maximum(Node node) {
        if (node == null) return null;

        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    @Override
    public Integer firstKey() {
        Node node = minimum(root);
        if (node == null) {
            throw new java.util.NoSuchElementException();
        }

        Integer key = node.key;
        splay(node);
        return key;
    }

    @Override
    public Integer lastKey() {
        Node node = maximum(root);
        if (node == null) {
            throw new java.util.NoSuchElementException();
        }

        Integer key = node.key;
        splay(node);
        return key;
    }

    private Node lowerNode(Integer key) {
        Node current = root;
        Node result = null;

        while (current != null) {
            if (current.key < key) {
                result = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }

        if (result != null) splay(result);
        return result;
    }

    private Node floorNode(Integer key) {
        Node current = root;
        Node result = null;

        while (current != null) {
            if (current.key <= key) {
                result = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }

        if (result != null) splay(result);
        return result;
    }

    private Node ceilingNode(Integer key) {
        Node current = root;
        Node result = null;

        while (current != null) {
            if (current.key >= key) {
                result = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        if (result != null) splay(result);
        return result;
    }

    private Node higherNode(Integer key) {
        Node current = root;
        Node result = null;

        while (current != null) {
            if (current.key > key) {
                result = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }

        if (result != null) splay(result);
        return result;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node node = lowerNode(key);
        return node == null ? null : node.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node node = floorNode(key);
        return node == null ? null : node.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node node = ceilingNode(key);
        return node == null ? null : node.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node node = higherNode(key);
        return node == null ? null : node.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap result = new MySplayMap();
        copyHead(root, result, toKey);
        return result;
    }

    private void copyHead(Node node, MySplayMap result, Integer key) {
        if (node == null) return;

        copyHead(node.left, result, key);

        if (node.key < key) {
            result.put(node.key, node.value);
            copyHead(node.right, result, key);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
        copyTail(root, result, fromKey);
        return result;
    }

    private void copyTail(Node node, MySplayMap result, Integer key) {
        if (node == null) return;

        copyTail(node.right, result, key);

        if (node.key >= key) {
            result.put(node.key, node.value);
            copyTail(node.left, result, key);
        }
    }

    private void appendInOrder(Node node, StringBuilder result) {
        if (node == null) return;

        appendInOrder(node.left, result);

        if (result.length() > 1) {
            result.append(", ");
        }

        result.append(node.key).append("=").append(node.value);

        appendInOrder(node.right, result);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{");
        appendInOrder(root, result);
        return result.append("}").toString();
    }


    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        return null;
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        return null;
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> subMap(
            Integer fromKey, boolean fromInclusive,
            Integer toKey, boolean toInclusive) {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> headMap(
            Integer toKey, boolean inclusive) {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(
            Integer fromKey, boolean inclusive) {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> firstEntry() {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        return null;
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        return null;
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

    public static void main(String[] args) {
        MySplayMap map = new MySplayMap();

        map.put(3, "Three");
        map.put(1, "One");
        map.put(5, "Five");
        map.put(2, "Two");
        map.put(4, "Four");

        System.out.println(map);
        System.out.println("lowerKey(3): " + map.lowerKey(3));
        System.out.println("floorKey(3): " + map.floorKey(3));
        System.out.println("ceilingKey(3): " + map.ceilingKey(3));
        System.out.println("higherKey(3): " + map.higherKey(3));
        System.out.println("headMap(3): " + map.headMap(3));
        System.out.println("tailMap(3): " + map.tailMap(3));

        map.remove(3);
        System.out.println("После удаления: " + map);
    }
}