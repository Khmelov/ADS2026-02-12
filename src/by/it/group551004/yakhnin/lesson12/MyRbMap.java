package by.it.group551004.yakhnin.lesson12;

import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    public MyRbMap() {
        root = null;
        size = 0;
    }

    // ===================== Обязательные методы =====================

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value, BLACK);
            size = 1;
            return null;
        }

        Node current = root;
        Node parent = null;
        int cmp = 0;

        while (current != null) {
            parent = current;
            cmp = key.compareTo(current.key);
            if (cmp == 0) {
                String old = current.value;
                current.value = value;
                return old;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        Node newNode = new Node(key, value, RED);
        newNode.parent = parent;
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;

        size++;
        fixAfterInsert(newNode);
        return null;
    }

    @Override
    public String get(Object key) {
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public String remove(Object key) {
        Node node = findNode((Integer) key);
        if (node == null) return null;

        String oldValue = node.value;
        deleteNode(node);
        size--;
        return oldValue;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueRec(root, value);
    }

    private boolean containsValueRec(Node node, Object value) {
        if (node == null) return false;
        if (value == null) {
            if (node.value == null) return true;
        } else if (value.equals(node.value)) {
            return true;
        }
        return containsValueRec(node.left, value) || containsValueRec(node.right, value);
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        return n.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new java.util.NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        collectHead(root, toKey, result);
        return result;
    }

    private void collectHead(Node node, Integer toKey, MyRbMap result) {
        if (node == null) return;
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0) {
            collectHead(node.left, toKey, result);
            result.put(node.key, node.value);
            collectHead(node.right, toKey, result);
        } else {
            collectHead(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        collectTail(root, fromKey, result);
        return result;
    }

    private void collectTail(Node node, Integer fromKey, MyRbMap result) {
        if (node == null) return;
        int cmp = node.key.compareTo(fromKey);
        if (cmp >= 0) {
            collectTail(node.left, fromKey, result);
            result.put(node.key, node.value);
            collectTail(node.right, fromKey, result);
        } else {
            collectTail(node.right, fromKey, result);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    // ===================== Остальные методы интерфейса SortedMap =====================

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null; // натуральный порядок
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MyRbMap result = new MyRbMap();
        collectSub(root, fromKey, toKey, result);
        return result;
    }

    private void collectSub(Node node, Integer fromKey, Integer toKey, MyRbMap result) {
        if (node == null) return;
        if (node.key.compareTo(fromKey) >= 0 && node.key.compareTo(toKey) < 0) {
            collectSub(node.left, fromKey, toKey, result);
            result.put(node.key, node.value);
            collectSub(node.right, fromKey, toKey, result);
        } else if (node.key.compareTo(fromKey) < 0) {
            collectSub(node.right, fromKey, toKey, result);
        } else {
            collectSub(node.left, fromKey, toKey, result);
        }
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (java.util.Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public java.util.Set<Integer> keySet() {
        java.util.Set<Integer> set = new java.util.LinkedHashSet<>();
        collectKeys(root, set);
        return set;
    }

    private void collectKeys(Node node, java.util.Set<Integer> set) {
        if (node == null) return;
        collectKeys(node.left, set);
        set.add(node.key);
        collectKeys(node.right, set);
    }

    @Override
    public java.util.Collection<String> values() {
        java.util.List<String> list = new java.util.ArrayList<>();
        collectValues(root, list);
        return list;
    }

    private void collectValues(Node node, java.util.List<String> list) {
        if (node == null) return;
        collectValues(node.left, list);
        list.add(node.value);
        collectValues(node.right, list);
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() {
        java.util.Set<java.util.Map.Entry<Integer, String>> set = new java.util.LinkedHashSet<>();
        collectEntries(root, set);
        return set;
    }

    private void collectEntries(Node node, java.util.Set<java.util.Map.Entry<Integer, String>> set) {
        if (node == null) return;
        collectEntries(node.left, set);
        set.add(new java.util.AbstractMap.SimpleEntry<>(node.key, node.value));
        collectEntries(node.right, set);
    }

    // ===================== Поиск узла =====================

    private Node findNode(Integer key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) return current;
            current = cmp < 0 ? current.left : current.right;
        }
        return null;
    }

    // ===================== Вставка: балансировка =====================

    private void fixAfterInsert(Node node) {
        while (node.parent != null && isRed(node.parent)) {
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
                    }
                    parent.color = BLACK;
                    grand.color = RED;
                    rotateLeft(grand);
                }
            }
        }
        root.color = BLACK;
    }

    // ===================== Удаление =====================

    private void deleteNode(Node z) {
        Node y = z;
        boolean yOriginalColor = y.color;
        Node x;
        Node xParent;

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
                if (x != null) x.parent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == BLACK) {
            fixAfterDelete(x, xParent);
        }
    }

    private void fixAfterDelete(Node x, Node parent) {
        while (x != root && isBlack(x)) {
            if (parent == null) break;
            if (x == parent.left) {
                Node sibling = parent.right;
                if (isRed(sibling)) {
                    sibling.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    sibling = parent.right;
                }
                if (isBlack(sibling == null ? null : sibling.left) &&
                        isBlack(sibling == null ? null : sibling.right)) {
                    if (sibling != null) sibling.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (isBlack(sibling == null ? null : sibling.right)) {
                        if (sibling != null && sibling.left != null) sibling.left.color = BLACK;
                        if (sibling != null) sibling.color = RED;
                        rotateRight(sibling);
                        sibling = parent.right;
                    }
                    if (sibling != null) sibling.color = parent.color;
                    parent.color = BLACK;
                    if (sibling != null && sibling.right != null) sibling.right.color = BLACK;
                    rotateLeft(parent);
                    x = root;
                    break;
                }
            } else {
                Node sibling = parent.left;
                if (isRed(sibling)) {
                    sibling.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    sibling = parent.left;
                }
                if (isBlack(sibling == null ? null : sibling.left) &&
                        isBlack(sibling == null ? null : sibling.right)) {
                    if (sibling != null) sibling.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (isBlack(sibling == null ? null : sibling.left)) {
                        if (sibling != null && sibling.right != null) sibling.right.color = BLACK;
                        if (sibling != null) sibling.color = RED;
                        rotateLeft(sibling);
                        sibling = parent.left;
                    }
                    if (sibling != null) sibling.color = parent.color;
                    parent.color = BLACK;
                    if (sibling != null && sibling.left != null) sibling.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                    break;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node minimum(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // ===================== Вращения =====================

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private boolean isRed(Node n) { return n != null && n.color == RED; }
    private boolean isBlack(Node n) { return n == null || n.color == BLACK; }
}