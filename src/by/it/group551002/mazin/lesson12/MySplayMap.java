package by.it.group551002.mazin.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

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

    private Node root;
    private int size;

    public MySplayMap() {
        root = null;
        size = 0;
    }

    // =========================================================================
    // Повороты и операция splay (поднятие узла в корень)
    // =========================================================================

    private void rotateLeft(Node x) {
        Node y = x.right;
        if (y != null) {
            x.right = y.left;
            if (y.left != null) {
                y.left.parent = x;
            }
            y.parent = x.parent;
        }
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        if (y != null) {
            y.left = x;
        }
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        if (y != null) {
            x.left = y.right;
            if (y.right != null) {
                y.right.parent = x;
            }
            y.parent = x.parent;
        }
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        if (y != null) {
            y.right = x;
        }
        x.parent = y;
    }

    private void splay(Node x) {
        if (x == null) {
            return;
        }
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                // Шаг Zig
                if (x == p.left) {
                    rotateRight(p);
                } else {
                    rotateLeft(p);
                }
            } else if (x == p.left && p == g.left) {
                // Шаг Zig-Zig (левый-левый)
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                // Шаг Zig-Zig (правый-правый)
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                // Шаг Zig-Zag (левый-правый)
                rotateLeft(p);
                rotateRight(g);
            } else {
                // Шаг Zig-Zag (правый-левый)
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }

    // Поиск узла с поднятием его (или последнего посещенного узла) в корень
    private Node findAndSplay(Integer key) {
        if (key == null) {
            throw new NullPointerException("Null keys are not supported");
        }
        if (root == null) {
            return null;
        }
        Node current = root;
        Node lastVisited = root;

        while (current != null) {
            lastVisited = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                splay(current);
                return current;
            }
        }
        splay(lastVisited);
        return null;
    }

    // =========================================================================
    // Базовые операции Map
    // =========================================================================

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

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findAndSplay((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }
        return findAndSplay((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (Objects.equals(node.value, value)) {
            return true;
        }
        return containsValueRecursive(node.left, value) || containsValueRecursive(node.right, value);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Null keys are not supported");
        }
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            }
        }

        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (key.compareTo(parent.key) < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }

        size++;
        splay(newNode);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        Node target = findAndSplay((Integer) key);
        if (target == null) {
            return null;
        }

        // После findAndSplay удаляемый узел гарантированно находится в root
        String oldValue = root.value;
        Node leftSubtree = root.left;
        Node rightSubtree = root.right;

        if (leftSubtree != null) {
            leftSubtree.parent = null;
        }
        if (rightSubtree != null) {
            rightSubtree.parent = null;
        }

        if (leftSubtree == null) {
            root = rightSubtree;
        } else {
            // Находим максимум в левом поддереве и поднимаем его в корень левого поддерева
            root = leftSubtree;
            Node maxLeft = maximum(leftSubtree);
            splay(maxLeft);
            root.right = rightSubtree;
            if (rightSubtree != null) {
                rightSubtree.parent = root;
            }
        }

        size--;
        return oldValue;
    }

    private Node minimum(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node maximum(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderToString(root, sb);
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrderToString(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrderToString(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrderToString(node.right, sb);
    }

    // =========================================================================
    // Методы SortedMap и NavigableMap
    // =========================================================================

    @Override
    public Integer firstKey() {
        if (isEmpty()) {
            throw new NoSuchElementException("Map is empty");
        }
        Node min = minimum(root);
        splay(min);
        return min.key;
    }

    @Override
    public Integer lastKey() {
        if (isEmpty()) {
            throw new NoSuchElementException("Map is empty");
        }
        Node max = maximum(root);
        splay(max);
        return max.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key.compareTo(key) < 0) {
                candidate = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        if (candidate != null) {
            splay(candidate);
            return candidate.key;
        }
        return null;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        Node current = root;
        Node candidate = null;
        while (current != null) {
            int cmp = current.key.compareTo(key);
            if (cmp == 0) {
                splay(current);
                return current.key;
            } else if (cmp < 0) {
                candidate = current;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        if (candidate != null) {
            splay(candidate);
            return candidate.key;
        }
        return null;
    }
    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        Node current = root;
        Node candidate = null;
        while (current != null) {
            int cmp = current.key.compareTo(key);
            if (cmp == 0) {
                splay(current);
                return current.key;
            } else if (cmp > 0) {
                candidate = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        if (candidate != null) {
            splay(candidate);
            return candidate.key;
        }
        return null;
    }
    @Override
    public Integer higherKey(Integer key) {
        if (key == null) {
            throw new NullPointerException("Key cannot be null");
        }
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key.compareTo(key) > 0) {
                candidate = current;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        if (candidate != null) {
            splay(candidate);
            return candidate.key;
        }
        return null;
    }
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) {
            throw new NullPointerException("toKey cannot be null");
        }
        MySplayMap result = new MySplayMap();
        fillHeadMap(root, toKey, result);
        return result;
    }
    private void fillHeadMap(Node node, Integer toKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        if (node.key.compareTo(toKey) < 0) {
            fillHeadMap(node.left, toKey, result);
            result.put(node.key, node.value);
            fillHeadMap(node.right, toKey, result);
        } else {
            fillHeadMap(node.left, toKey, result);
        }
    }
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) {
            throw new NullPointerException("fromKey cannot be null");
        }
        MySplayMap result = new MySplayMap();
        fillTailMap(root, fromKey, result);
        return result;
    }
    private void fillTailMap(Node node, Integer fromKey, MySplayMap result) {
        if (node == null) {
            return;
        }
        if (node.key.compareTo(fromKey) >= 0) {
            fillTailMap(node.left, fromKey, result);
            result.put(node.key, node.value);
            fillTailMap(node.right, fromKey, result);
        } else {
            fillTailMap(node.right, fromKey, result);
        }
    }
    // =========================================================================
// Остальные методы интерфейса NavigableMap<Integer, String> (заглушки)
// =========================================================================
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }
    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableSet navigableKeySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableSet descendingKeySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        throw new UnsupportedOperationException();
    }
    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }
    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }
    @Override
    public Set keySet() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Collection values() {
        throw new UnsupportedOperationException();
    }
    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}