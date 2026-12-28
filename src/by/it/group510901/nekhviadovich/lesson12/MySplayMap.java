package by.it.group510901.nekhviadovich.lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size = 0;

    // --- Базовые операции Splay-дерева (повороты и splay) ---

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

    private void rotateRight(Node y) {
        Node x = y.left;
        if (x != null) {
            y.left = x.right;
            if (x.right != null) {
                x.right.parent = y;
            }
            x.parent = y.parent;
        }
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        if (x != null) {
            x.right = y;
        }
        y.parent = x;
    }

    // Поднятие узла x в корень дерева (Zig, Zig-Zig, Zig-Zag)
    private void splay(Node x) {
        if (x == null) return;
        while (x.parent != null) {
            Node parent = x.parent;
            Node grandParent = parent.parent;

            if (grandParent == null) {
                // Шаг Zig
                if (x == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            } else if (x == parent.left && parent == grandParent.left) {
                // Шаг Zig-Zig (левый-левый)
                rotateRight(grandParent);
                rotateRight(parent);
            } else if (x == parent.right && parent == grandParent.right) {
                // Шаг Zig-Zig (правый-правый)
                rotateLeft(grandParent);
                rotateLeft(parent);
            } else if (x == parent.right && parent == grandParent.left) {
                // Шаг Zig-Zag (левый-правый)
                rotateLeft(parent);
                rotateRight(grandParent);
            } else {
                // Шаг Zig-Zag (правый-левый)
                rotateRight(parent);
                rotateLeft(grandParent);
            }
        }
    }

    // Поиск узла с автоматическим поднятием (splay) найденного или последнего посещенного узла
    private Node findAndSplay(int key) {
        Node current = root;
        Node lastVisited = null;
        while (current != null) {
            lastVisited = current;
            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                splay(current);
                return current;
            }
        }
        if (lastVisited != null) {
            splay(lastVisited);
        }
        return null;
    }

    private Node findMin(Node node) {
        if (node == null) return null;
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node findMax(Node node) {
        if (node == null) return null;
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // --- Обязательные методы ---

    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        String content = inOrderToString(root);
        return "{" + content.substring(0, content.length() - 2) + "}";
    }

    private String inOrderToString(Node node) {
        if (node == null) {
            return "";
        }
        String res = "";
        res += inOrderToString(node.left);
        res += node.key + "=" + node.value + ", ";
        res += inOrderToString(node.right);
        return res;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }
        if (root == null) {
            root = new Node(key, value, null);
            size = 1;
            return null;
        }

        Node current = root;
        Node parent = null;
        int k = key;

        while (current != null) {
            parent = current;
            if (k < current.key) {
                current = current.left;
            } else if (k > current.key) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            }
        }

        Node newNode = new Node(k, value, parent);
        if (k < parent.key) {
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
        if (!(key instanceof Integer)) {
            return null;
        }
        Node target = findAndSplay((Integer) key);
        if (target == null) {
            return null;
        }

        // После findAndSplay удаляемый узел гарантированно находится в корне (root)
        String oldValue = target.value;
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
            // Находим максимум в левом поддереве, поднимаем его в корень левого поддерева
            // и прикрепляем к нему правое поддерево
            Node maxLeft = findMax(leftSubtree);
            root = leftSubtree;
            splay(maxLeft);
            root.right = rightSubtree;
            if (rightSubtree != null) {
                rightSubtree.parent = root;
            }
        }

        size--;
        return oldValue;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node found = findAndSplay((Integer) key);
        return found == null ? null : found.value;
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
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return containsValueRecursive(node.left, value) || containsValueRecursive(node.right, value);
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
    public Integer firstKey() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        Node min = findMin(root);
        splay(min);
        return min.key;
    }

    @Override
    public Integer lastKey() {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        Node max = findMax(root);
        splay(max);
        return max.key;
    }

    // --- Навигационные методы (lowerKey, floorKey, ceilingKey, higherKey) ---

    // Строго меньше (< key)
    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key < key) {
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

    // Меньше или равно (<= key)
    @Override
    public Integer floorKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key <= key) {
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

    // Больше или равно (>= key)
    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key >= key) {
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
    // Строго больше (> key)
    @Override
    public Integer higherKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node current = root;
        Node candidate = null;
        while (current != null) {
            if (current.key > key) {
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
    // --- Подкарты headMap и tailMap ---
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        if (toKey == null) throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        fillHeadMap(root, toKey, inclusive, result);
        return result;
    }
    private void fillHeadMap(Node node, int toKey, boolean inclusive, MySplayMap result) {
        if (node == null) return;
        boolean matches = inclusive ? (node.key <= toKey) : (node.key < toKey);
        if (matches) {
            fillHeadMap(node.left, toKey, inclusive, result);
            result.put(node.key, node.value);
            fillHeadMap(node.right, toKey, inclusive, result);
        } else {
            fillHeadMap(node.left, toKey, inclusive, result);
        }
    }
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        if (fromKey == null) throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        fillTailMap(root, fromKey, inclusive, result);
        return result;
    }
    private void fillTailMap(Node node, int fromKey, boolean inclusive, MySplayMap result) {
        if (node == null) return;
        boolean matches = inclusive ? (node.key >= fromKey) : (node.key > fromKey);
        if (matches) {
            fillTailMap(node.left, fromKey, inclusive, result);
            result.put(node.key, node.value);
            fillTailMap(node.right, fromKey, inclusive, result);
        } else {
            fillTailMap(node.right, fromKey, inclusive, result);
        }
    }








    // --- Необязательные методы (заглушки по условию) ---
    @Override
    public Entry<Integer, String> lowerEntry(Integer key) {
        return null;
    }
    @Override
    public Entry<Integer, String> floorEntry(Integer key) {
        return null;
    }
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) {
        return null;
    }
    @Override
    public Entry<Integer, String> higherEntry(Integer key) {
        return null;
    }
    @Override
    public Entry<Integer, String> firstEntry() {
        return null;
    }
    @Override
    public Entry<Integer, String> lastEntry() {
        return null;
    }
    @Override
    public Entry<Integer, String> pollFirstEntry() {
        return null;
    }
    @Override
    public Entry<Integer, String> pollLastEntry() {
        return null;
    }
    @Override
    public NavigableMap<Integer, String> descendingMap() {
        return null;
    }
    @Override
    public NavigableSet navigableKeySet() {
        return null;
    }
    @Override
    public NavigableSet descendingKeySet() {
        return null;
    }
    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        return null;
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
    public void putAll(Map<? extends Integer, ? extends String> m) {
    }
    @Override
    public Set keySet() {
        return Set.of();
    }
    @Override
    public Collection values() {
        return List.of();
    }
    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }
}