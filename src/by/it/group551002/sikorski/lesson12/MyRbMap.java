package by.it.group551002.sikorski.lesson12;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

/**
 * Карта на основе красно-чёрного дерева.
 * Свойства красно-чёрного дерева (корень чёрный, красные узлы имеют
 * чёрных детей, одинаковое число чёрных узлов на всех путях от корня
 * до листьев) восстанавливаются после вставки и удаления.
 */
public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color = BLACK;

        Node(Integer key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    // Фиктивный нулевой узел упрощает обработку граничных случаев при удалении
    private final Node NIL = new Node(null, null, null);
    private Node root;
    private int size;

    public MyRbMap() {
        NIL.left = NIL;
        NIL.right = NIL;
        NIL.parent = NIL;
        root = NIL;
    }

    private boolean isRed(Node node) {
        return node.color == RED;
    }

    private void setColor(Node node, boolean color) {
        if (node != NIL) {
            node.color = color;
        }
    }

    private void rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;
        if (right.left != NIL) {
            right.left.parent = node;
        }
        right.parent = node.parent;
        if (node.parent == NIL) {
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
        node.left = left.right;
        if (left.right != NIL) {
            left.right.parent = node;
        }
        left.parent = node.parent;
        if (node.parent == NIL) {
            root = left;
        } else if (node == node.parent.right) {
            node.parent.right = left;
        } else {
            node.parent.left = left;
        }
        left.right = node;
        node.parent = left;
    }

    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.parent == NIL) {
            root = newNode;
        } else if (oldNode == oldNode.parent.left) {
            oldNode.parent.left = newNode;
        } else {
            oldNode.parent.right = newNode;
        }
        newNode.parent = oldNode.parent;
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

    private Node findNode(Integer key) {
        Node node = root;
        while (node != NIL) {
            int cmp = Integer.compare(key, node.key);
            if (cmp == 0) {
                return node;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return null;
    }

    private void insertFix(Node node) {
        while (isRed(node.parent)) {
            Node parent = node.parent;
            Node grand = parent.parent;
            if (parent == grand.left) {
                Node uncle = grand.right;
                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    node = grand;
                } else {
                    if (node == parent.right) {
                        node = parent;
                        rotateLeft(node);
                        parent = node.parent;
                        grand = parent.parent;
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateRight(grand);
                }
            } else {
                Node uncle = grand.left;
                if (isRed(uncle)) {
                    parent.color = BLACK;
                    uncle.color = BLACK;
                    grand.color = RED;
                    node = grand;
                } else {
                    if (node == parent.left) {
                        node = parent;
                        rotateRight(node);
                        parent = node.parent;
                        grand = parent.parent;
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = BLACK;
    }

    private void deleteFix(Node node) {
        while (node != root && !isRed(node)) {
            Node parent = node.parent;
            if (node == parent.left) {
                Node sibling = parent.right;
                if (isRed(sibling)) {
                    setColor(sibling, BLACK);
                    setColor(parent, RED);
                    rotateLeft(parent);
                    sibling = parent.right;
                }
                if (!isRed(sibling.left) && !isRed(sibling.right)) {
                    setColor(sibling, RED);
                    node = parent;
                } else {
                    if (!isRed(sibling.right)) {
                        setColor(sibling.left, BLACK);
                        setColor(sibling, RED);
                        rotateRight(sibling);
                        sibling = parent.right;
                    }
                    setColor(sibling, parent.color);
                    setColor(parent, BLACK);
                    setColor(sibling.right, BLACK);
                    rotateLeft(parent);
                    node = root;
                }
            } else {
                Node sibling = parent.left;
                if (isRed(sibling)) {
                    setColor(sibling, BLACK);
                    setColor(parent, RED);
                    rotateRight(parent);
                    sibling = parent.left;
                }
                if (!isRed(sibling.right) && !isRed(sibling.left)) {
                    setColor(sibling, RED);
                    node = parent;
                } else {
                    if (!isRed(sibling.left)) {
                        setColor(sibling.right, BLACK);
                        setColor(sibling, RED);
                        rotateLeft(sibling);
                        sibling = parent.left;
                    }
                    setColor(sibling, parent.color);
                    setColor(parent, BLACK);
                    setColor(sibling.left, BLACK);
                    rotateRight(parent);
                    node = root;
                }
            }
        }
        setColor(node, BLACK);
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        appendInOrder(root, out);
        return out.append('}').toString();
    }

    private void appendInOrder(Node node, StringBuilder out) {
        if (node == NIL) {
            return;
        }
        appendInOrder(node.left, out);
        if (out.length() > 1) {
            out.append(", ");
        }
        out.append(node.key).append('=').append(node.value);
        appendInOrder(node.right, out);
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
    }

    @Override
    public boolean containsKey(Object key) {
        return key instanceof Integer && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node node : nodes()) {
            if (Objects.equals(node.value, value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key);
        Node parent = NIL;
        Node node = root;
        while (node != NIL) {
            parent = node;
            int cmp = Integer.compare(key, node.key);
            if (cmp == 0) {
                String old = node.value;
                node.value = value;
                return old;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        Node created = new Node(key, value, parent);
        created.left = NIL;
        created.right = NIL;
        created.color = RED;
        if (parent == NIL) {
            root = created;
        } else if (key < parent.key) {
            parent.left = created;
        } else {
            parent.right = created;
        }
        insertFix(created);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node removed = findNode((Integer) key);
        if (removed == null) {
            return null;
        }
        String old = removed.value;
        Node current = removed;
        Node replacement;
        boolean removedWasRed = isRed(current);

        if (current.left == NIL) {
            replacement = current.right;
            transplant(current, current.right);
        } else if (current.right == NIL) {
            replacement = current.left;
            transplant(current, current.left);
        } else {
            current = minimum(current.right);
            removedWasRed = isRed(current);
            replacement = current.right;
            if (current.parent == removed) {
                replacement.parent = current;
            } else {
                transplant(current, current.right);
                current.right = removed.right;
                current.right.parent = current;
            }
            transplant(removed, current);
            current.left = removed.left;
            current.left.parent = current;
            current.color = removed.color;
        }
        if (!removedWasRed) {
            deleteFix(replacement);
        }
        size--;
        return old;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        SortedMap<Integer, String> result = new MyRbMap();
        for (Node node : nodes()) {
            if (node.key >= fromKey && node.key < toKey) {
                result.put(node.key, node.value);
            }
        }
        return result;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        SortedMap<Integer, String> result = new MyRbMap();
        for (Node node : nodes()) {
            if (node.key >= toKey) {
                break;
            }
            result.put(node.key, node.value);
        }
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        SortedMap<Integer, String> result = new MyRbMap();
        for (Node node : nodes()) {
            if (node.key >= fromKey) {
                result.put(node.key, node.value);
            }
        }
        return result;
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

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> keys = new LinkedHashSet<>();
        for (Node node : nodes()) {
            keys.add(node.key);
        }
        return keys;
    }

    @Override
    public Collection<String> values() {
        Collection<String> values = new ArrayList<>();
        for (Node node : nodes()) {
            values.add(node.value);
        }
        return values;
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        Set<Entry<Integer, String>> entries = new LinkedHashSet<>();
        for (Node node : nodes()) {
            entries.add(new AbstractMap.SimpleEntry<>(node.key, node.value));
        }
        return entries;
    }

    private Collection<Node> nodes() {
        Collection<Node> result = new ArrayList<>();
        collect(root, result);
        return result;
    }

    private void collect(Node node, Collection<Node> result) {
        if (node == NIL) {
            return;
        }
        collect(node.left, result);
        result.add(node);
        collect(node.right, result);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}
