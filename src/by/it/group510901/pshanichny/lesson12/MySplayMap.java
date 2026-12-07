package by.it.group510901.pshanichny.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    public MySplayMap() {
        this.root = null;
        this.size = 0;
    }

    // ПОВОРОТЫ И ОПЕРАЦИЯ SPLAY

    private void rotateLeft(Node p) {
        if (p == null || p.right == null) {
            return;
        }
        Node r = p.right;
        p.right = r.left;
        if (r.left != null) {
            r.left.parent = p;
        }
        r.parent = p.parent;
        if (p.parent == null) {
            root = r;
        } else if (p == p.parent.left) {
            p.parent.left = r;
        } else {
            p.parent.right = r;
        }
        r.left = p;
        p.parent = r;
    }

    private void rotateRight(Node p) {
        if (p == null || p.left == null) {
            return;
        }
        Node l = p.left;
        p.left = l.right;
        if (l.right != null) {
            l.right.parent = p;
        }
        l.parent = p.parent;
        if (p.parent == null) {
            root = l;
        } else if (p == p.parent.right) {
            p.parent.right = l;
        } else {
            p.parent.left = l;
        }
        l.right = p;
        p.parent = l;
    }

    // Поднимает узел x в самый корень дерева (Zig, Zig-Zig, Zig-Zag)
    private void splay(Node x) {
        if (x == null) {
            return;
        }
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) {
                // Zig: родитель уже корень
                if (x == p.left) {
                    rotateRight(p);
                } else {
                    rotateLeft(p);
                }
            } else if (x == p.left && p == g.left) {
                // Zig-Zig (левый-левый): сначала дед, потом отец
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                // Zig-Zig (правый-правый): сначала дед, потом отец
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                // Zig-Zag (левый-правый): сначала отец, потом дед
                rotateLeft(p);
                rotateRight(g);
            } else {
                // Zig-Zag (правый-левый): сначала отец, потом дед
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }

    // БАЗОВЫЕ МЕТОДЫ MAP (ПОИСК, РАЗМЕР)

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
    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }

    @Override
    public String get(Object key) {
        Node found = findNode(key);
        return found == null ? null : found.value;
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer) || root == null) {
            return null;
        }
        Integer target = (Integer) key;
        Node current = root;
        Node lastVisited = null;

        while (current != null) {
            lastVisited = current;
            int cmp = target.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                splay(current); // Найденный узел поднимаем в корень
                return current;
            }
        }

        // Если не нашли — поднимаем последний проверенный узел
        splay(lastVisited);
        return null;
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

    // ВСТАВКА И УДАЛЕНИЕ (PUT / REMOVE)

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Ключ не может быть null");
        }
        if (root == null) {
            root = new Node(key, value, null);
            size = 1;
            return null;
        }

        Node current = root;
        Node parent = null;
        int cmp = 0;

        while (current != null) {
            parent = current;
            cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                String oldValue = current.value;
                current.value = value;
                splay(current); // Обновлённый узел поднимаем в корень
                return oldValue;
            }
        }

        Node newNode = new Node(key, value, parent);
        if (cmp < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        size++;
        splay(newNode); // Новый узел поднимаем в корень
        return null;
    }

    @Override
    public String remove(Object key) {
        Node target = findNode(key);
        if (target == null) {
            return null;
        }

        // После findNode(key) удаляемый узел target уже находится в root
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
            // Находим максимум в левом поддереве и поднимаем его в корень левой части
            Node maxLeft = leftSubtree;
            while (maxLeft.right != null) {
                maxLeft = maxLeft.right;
            }
            root = leftSubtree;
            splay(maxLeft);

            // У maxLeft после splay нет правого ребёнка — прикрепляем туда правое поддерево
            root.right = rightSubtree;
            if (rightSubtree != null) {
                rightSubtree.parent = root;
            }
        }

        size--;
        return oldValue;
    }

    // МЕТОДЫ НАВИГАЦИИ (NAVIGABLEMAP / SORTEDMAP)

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        splay(current);
        return current.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        splay(current);
        return current.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) {
            throw new NullPointerException();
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
            throw new NullPointerException();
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
            throw new NullPointerException();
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
            throw new NullPointerException();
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
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        if (toKey == null) {
            throw new NullPointerException();
        }
        MySplayMap result = new MySplayMap();
        fillHeadMap(root, toKey, inclusive, result);
        return result;
    }

    private void fillHeadMap(Node node, Integer toKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0 || (inclusive && cmp == 0)) {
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
        if (fromKey == null) {
            throw new NullPointerException();
        }
        MySplayMap result = new MySplayMap();
        fillTailMap(root, fromKey, inclusive, result);
        return result;
    }

    private void fillTailMap(Node node, Integer fromKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            fillTailMap(node.left, fromKey, inclusive, result);
            result.put(node.key, node.value);
            fillTailMap(node.right, fromKey, inclusive, result);
        } else {
            fillTailMap(node.right, fromKey, inclusive, result);
        }
    }

    // ВЫВОД В СТРОКУ (TOSTRING)

    @Override
    public String toString() {
        if (size == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    // ЗАГЛУШКИ ИНТЕРФЕЙСОВ NAVIGABLEMAP И SORTEDMAP

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
