package by.it.group551003.molchan.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    //Создайте class MySplayMap, который реализует интерфейс NavigableMap<Integer, String>
    //и работает на основе splay-дерева
    //БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        return newRoot;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        return newRoot;
    }

    private Node splay(Node node, int key) {
        if (node == null || node.key == key) {
            return node;
        }
        if (key < node.key) {
            if (node.left == null) {
                return node;
            }
            if (key < node.left.key) {
                node.left.left = splay(node.left.left, key);
                node = rotateRight(node);
            } else if (key > node.left.key) {
                node.left.right = splay(node.left.right, key);
                if (node.left.right != null) {
                    node.left = rotateLeft(node.left);
                }
            }
            if (node.left == null) {
                return node;
            }
            return rotateRight(node);
        }
        if (node.right == null) {
            return node;
        }
        if (key > node.right.key) {
            node.right.right = splay(node.right.right, key);
            node = rotateLeft(node);
        } else if (key < node.right.key) {
            node.right.left = splay(node.right.left, key);
            if (node.right.left != null) {
                node.right = rotateRight(node.right);
            }
        }
        if (node.right == null) {
            return node;
        }
        return rotateLeft(node);
    }

    private Integer splayAndGetKey(Node node) {
        if (node == null) {
            return null;
        }
        root = splay(root, node.key);
        return node.key;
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

    private void copyHead(Node node, int toKey, MySplayMap target) {
        if (node != null) {
            copyHead(node.left, toKey, target);
            if (node.key < toKey) {
                target.put(node.key, node.value);
                copyHead(node.right, toKey, target);
            }
        }
    }

    private void copyTail(Node node, int fromKey, MySplayMap target) {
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
        int newKey = key;
        root = splay(root, newKey);
        if (root == null) {
            root = new Node(newKey, value);
            size++;
            return null;
        }
        if (root.key == newKey) {
            String oldValue = root.value;
            root.value = value;
            return oldValue;
        }
        Node node = new Node(newKey, value);
        if (newKey < root.key) {
            node.right = root;
            node.left = root.left;
            root.left = null;
        } else {
            node.left = root;
            node.right = root.right;
            root.right = null;
        }
        root = node;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        int removedKey = (Integer) key;
        root = splay(root, removedKey);
        if (root == null || root.key != removedKey) {
            return null;
        }
        String oldValue = root.value;
        if (root.left == null) {
            root = root.right;
        } else {
            Node right = root.right;
            root = splay(root.left, removedKey);
            root.right = right;
        }
        size--;
        return oldValue;
    }

    @Override
    public String get(Object key) {
        int searchKey = (Integer) key;
        root = splay(root, searchKey);
        if (root == null || root.key != searchKey) {
            return null;
        }
        return root.value;
    }

    @Override
    public boolean containsKey(Object key) {
        int searchKey = (Integer) key;
        root = splay(root, searchKey);
        return root != null && root.key == searchKey;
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
        MySplayMap result = new MySplayMap();
        copyHead(root, toKey, result);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap result = new MySplayMap();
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
        return splayAndGetKey(node);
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
        return splayAndGetKey(node);
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node found = null;
        Node node = root;
        while (node != null) {
            if (node.key < key) {
                found = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return splayAndGetKey(found);
    }

    @Override
    public Integer floorKey(Integer key) {
        Node found = null;
        Node node = root;
        while (node != null) {
            if (node.key <= key) {
                found = node;
                node = node.right;
            } else {
                node = node.left;
            }
        }
        return splayAndGetKey(found);
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node found = null;
        Node node = root;
        while (node != null) {
            if (node.key >= key) {
                found = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return splayAndGetKey(found);
    }

    @Override
    public Integer higherKey(Integer key) {
        Node found = null;
        Node node = root;
        while (node != null) {
            if (node.key > key) {
                found = node;
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return splayAndGetKey(found);
    }

    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////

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
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        return null;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return null;
    }

    @Override
    public Comparator<? super Integer> comparator() {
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