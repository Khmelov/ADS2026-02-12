package by.it.group510902.kozak.lesson12;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.TreeSet;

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



    private void rotateLeft(Node node) {
        Node rightChild = node.right;

        if (rightChild == null) {
            return;
        }

        node.right = rightChild.left;

        if (rightChild.left != null) {
            rightChild.left.parent = node;
        }

        rightChild.parent = node.parent;

        if (node.parent == null) {
            root = rightChild;
        } else if (node == node.parent.left) {
            node.parent.left = rightChild;
        } else {
            node.parent.right = rightChild;
        }

        rightChild.left = node;
        node.parent = rightChild;
    }

    private void rotateRight(Node node) {
        Node leftChild = node.left;

        if (leftChild == null) {
            return;
        }

        node.left = leftChild.right;

        if (leftChild.right != null) {
            leftChild.right.parent = node;
        }

        leftChild.parent = node.parent;

        if (node.parent == null) {
            root = leftChild;
        } else if (node == node.parent.left) {
            node.parent.left = leftChild;
        } else {
            node.parent.right = leftChild;
        }

        leftChild.right = node;
        node.parent = leftChild;
    }



    private void splay(Node node) {
        if (node == null) {
            return;
        }

        while (node.parent != null) {
            Node parent = node.parent;
            Node grandparent = parent.parent;

            // Zig
            if (grandparent == null) {
                if (node == parent.left) {
                    rotateRight(parent);
                } else {
                    rotateLeft(parent);
                }
            }

            // Zig-Zig
            else if (node == parent.left && parent == grandparent.left) {
                rotateRight(grandparent);
                rotateRight(parent);
            } else if (node == parent.right && parent == grandparent.right) {
                rotateLeft(grandparent);
                rotateLeft(parent);
            }

            // Zig-Zag
            else if (node == parent.right && parent == grandparent.left) {
                rotateLeft(parent);
                rotateRight(grandparent);
            } else {
                rotateRight(parent);
                rotateLeft(grandparent);
            }
        }
    }



    private Node search(Integer key) {
        Node current = root;
        Node last = null;

        while (current != null) {
            last = current;

            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                splay(current);
                return current;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        if (last != null) {
            splay(last);
        }

        return null;
    }

    private Node minimum(Node node) {
        if (node == null) {
            return null;
        }

        while (node.left != null) {
            node = node.left;
        }

        return node;
    }

    private Node maximum(Node node) {
        if (node == null) {
            return null;
        }

        while (node.right != null) {
            node = node.right;
        }

        return node;
    }

    private Node successor(Node node) {
        if (node.right != null) {
            return minimum(node.right);
        }

        Node parent = node.parent;

        while (parent != null && node == parent.right) {
            node = parent;
            parent = parent.parent;
        }

        return parent;
    }



    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException();
        }

        if (root == null) {
            root = new Node(key, value, null);
            size++;
            return null;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;

            int comparison = key.compareTo(current.key);

            if (comparison == 0) {
                String oldValue = current.value;
                current.value = value;
                splay(current);
                return oldValue;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        Node newNode = new Node(key, value, parent);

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
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = search((Integer) key);

        return node == null ? null : node.value;
    }



    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) {
            return false;
        }

        return search((Integer) key) != null;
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

        return containsValueRecursive(node.left, value)
                || containsValueRecursive(node.right, value);
    }



    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }

        Node node = search((Integer) key);

        if (node == null) {
            return null;
        }

        String oldValue = root.value;

        Node left = root.left;
        Node right = root.right;

        if (left != null) {
            left.parent = null;
        }

        if (right != null) {
            right.parent = null;
        }

        if (left == null) {
            root = right;
        } else {
            root = left;

            Node max = maximum(root);
            splay(max);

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

    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
        for (Map.Entry<? extends Integer, ? extends String> entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }


    @Override
    public Set<Integer> keySet() {
        return new AbstractSet<Integer>() {
            @Override
            public int size() {
                return MySplayMap.this.size;
            }

            @Override
            public boolean contains(Object key) {
                return MySplayMap.this.containsKey(key);
            }

            @Override
            public Iterator<Integer> iterator() {
                Iterator<Map.Entry<Integer, String>> entries =
                        MySplayMap.this.entrySet().iterator();

                return new Iterator<Integer>() {
                    private Integer lastKey;
                    private boolean canRemove;

                    @Override
                    public boolean hasNext() {
                        return entries.hasNext();
                    }

                    @Override
                    public Integer next() {
                        lastKey = entries.next().getKey();
                        canRemove = true;
                        return lastKey;
                    }

                    @Override
                    public void remove() {
                        if (!canRemove) {
                            throw new IllegalStateException();
                        }
                        MySplayMap.this.remove(lastKey);
                        canRemove = false;
                    }
                };
            }

            @Override
            public boolean remove(Object key) {
                if (!MySplayMap.this.containsKey(key)) {
                    return false;
                }
                MySplayMap.this.remove(key);
                return true;
            }

            @Override
            public void clear() {
                MySplayMap.this.clear();
            }
        };
    }


    @Override
    public Collection<String> values() {
        return new AbstractCollection<String>() {
            @Override
            public int size() {
                return MySplayMap.this.size;
            }

            @Override
            public boolean contains(Object value) {
                return MySplayMap.this.containsValue(value);
            }

            @Override
            public Iterator<String> iterator() {
                Iterator<Map.Entry<Integer, String>> entries =
                        MySplayMap.this.entrySet().iterator();

                return new Iterator<String>() {
                    private Integer lastKey;
                    private boolean canRemove;

                    @Override
                    public boolean hasNext() {
                        return entries.hasNext();
                    }

                    @Override
                    public String next() {
                        Map.Entry<Integer, String> entry = entries.next();
                        lastKey = entry.getKey();
                        canRemove = true;
                        return entry.getValue();
                    }

                    @Override
                    public void remove() {
                        if (!canRemove) {
                            throw new IllegalStateException();
                        }
                        MySplayMap.this.remove(lastKey);
                        canRemove = false;
                    }
                };
            }

            @Override
            public void clear() {
                MySplayMap.this.clear();
            }
        };
    }



    @Override
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        }
        if (!(object instanceof Map)) {
            return false;
        }

        Map<?, ?> other = (Map<?, ?>) object;
        if (other.size() != size) {
            return false;
        }

        for (Map.Entry<Integer, String> entry : entrySet()) {
            Object otherValue = other.get(entry.getKey());
            if (entry.getValue() == null) {
                if (otherValue != null || !other.containsKey(entry.getKey())) {
                    return false;
                }
            } else if (!entry.getValue().equals(otherValue)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (Map.Entry<Integer, String> entry : entrySet()) {
            hash += entry.hashCode();
        }
        return hash;
    }


    @Override
    public Integer firstKey() {
        Node node = minimum(root);

        if (node == null) {
            throw new NoSuchElementException();
        }

        return node.key;
    }

    @Override
    public Integer lastKey() {
        Node node = maximum(root);

        if (node == null) {
            throw new NoSuchElementException();
        }

        return node.key;
    }


    private Node navigate(Integer key, int mode) {
        if (key == null) {
            throw new NullPointerException();
        }

        Node current = root;
        Node candidate = null;

        while (current != null) {
            int comparison = key.compareTo(current.key);

            if (mode == 0) {
                // lowerKey: строго меньше
                if (comparison <= 0) {
                    current = current.left;
                } else {
                    candidate = current;
                    current = current.right;
                }
            } else if (mode == 1) {
                // floorKey: меньше или равно
                if (comparison < 0) {
                    current = current.left;
                } else {
                    candidate = current;
                    if (comparison == 0) {
                        break;
                    }
                    current = current.right;
                }
            } else if (mode == 2) {
                // ceilingKey: больше или равно
                if (comparison > 0) {
                    current = current.right;
                } else {
                    candidate = current;
                    if (comparison == 0) {
                        break;
                    }
                    current = current.left;
                }
            } else {
                // higherKey: строго больше
                if (comparison >= 0) {
                    current = current.right;
                } else {
                    candidate = current;
                    current = current.left;
                }
            }
        }

        return candidate;
    }

    @Override
    public Integer lowerKey(Integer key) {
        Node node = navigate(key, 0);
        return node == null ? null : node.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        Node node = navigate(key, 1);
        return node == null ? null : node.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        Node node = navigate(key, 2);
        return node == null ? null : node.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        Node node = navigate(key, 3);
        return node == null ? null : node.key;
    }



    @Override
    public Map.Entry<Integer, String> firstEntry() {
        Node node = minimum(root);

        return node == null
                ? null
                : new AbstractMap.SimpleEntry<>(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> lastEntry() {
        Node node = maximum(root);

        return node == null
                ? null
                : new AbstractMap.SimpleEntry<>(node.key, node.value);
    }

    private Map.Entry<Integer, String> entryFor(Integer key, int mode) {
        Node node = navigate(key, mode);

        return node == null
                ? null
                : new AbstractMap.SimpleEntry<>(node.key, node.value);
    }

    @Override
    public Map.Entry<Integer, String> lowerEntry(Integer key) {
        return entryFor(key, 0);
    }

    @Override
    public Map.Entry<Integer, String> floorEntry(Integer key) {
        return entryFor(key, 1);
    }

    @Override
    public Map.Entry<Integer, String> ceilingEntry(Integer key) {
        return entryFor(key, 2);
    }

    @Override
    public Map.Entry<Integer, String> higherEntry(Integer key) {
        return entryFor(key, 3);
    }

    @Override
    public Map.Entry<Integer, String> pollFirstEntry() {
        Map.Entry<Integer, String> entry = firstEntry();

        if (entry != null) {
            remove(entry.getKey());
        }

        return entry;
    }

    @Override
    public Map.Entry<Integer, String> pollLastEntry() {
        Map.Entry<Integer, String> entry = lastEntry();

        if (entry != null) {
            remove(entry.getKey());
        }

        return entry;
    }



    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(
            Integer toKey, boolean inclusive) {

        MySplayMap result = new MySplayMap();

        copyRange(root, result, null, toKey, false, inclusive);

        return result;
    }



    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(
            Integer fromKey, boolean inclusive) {

        MySplayMap result = new MySplayMap();

        copyRange(root, result, fromKey, null, inclusive, true);

        return result;
    }


    @Override
    public NavigableMap<Integer, String> subMap(
            Integer fromKey,
            boolean fromInclusive,
            Integer toKey,
            boolean toInclusive) {

        MySplayMap result = new MySplayMap();

        if (fromKey.compareTo(toKey) > 0) {
            throw new IllegalArgumentException();
        }

        copyRange(
                root,
                result,
                fromKey,
                toKey,
                fromInclusive,
                toInclusive
        );

        return result;
    }

    @Override
    public SortedMap<Integer, String> subMap(
            Integer fromKey, Integer toKey) {

        return subMap(fromKey, true, toKey, false);
    }



    private void copyRange(
            Node node,
            MySplayMap result,
            Integer fromKey,
            Integer toKey,
            boolean fromInclusive,
            boolean toInclusive) {

        if (node == null) {
            return;
        }

        copyRange(
                node.left,
                result,
                fromKey,
                toKey,
                fromInclusive,
                toInclusive
        );

        boolean greaterThanFrom = fromKey == null
                || node.key.compareTo(fromKey) > 0
                || (fromInclusive && node.key.equals(fromKey));

        boolean lessThanTo = toKey == null
                || node.key.compareTo(toKey) < 0
                || (toInclusive && node.key.equals(toKey));

        if (greaterThanFrom && lessThanTo) {
            result.put(node.key, node.value);
        }

        copyRange(
                node.right,
                result,
                fromKey,
                toKey,
                fromInclusive,
                toInclusive
        );
    }



    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }



    @Override
    public NavigableMap<Integer, String> descendingMap() {
        TreeMap<Integer, String> result =
                new TreeMap<>(Comparator.reverseOrder());

        for (Map.Entry<Integer, String> entry : entrySet()) {
            result.put(entry.getKey(), entry.getValue());
        }

        return result;
    }

    @Override
    public NavigableSet<Integer> navigableKeySet() {
        TreeSet<Integer> result = new TreeSet<>();

        for (Map.Entry<Integer, String> entry : entrySet()) {
            result.add(entry.getKey());
        }

        return result;
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        return navigableKeySet().descendingSet();
    }



    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        return new AbstractSet<Map.Entry<Integer, String>>() {

            @Override
            public int size() {
                return MySplayMap.this.size;
            }

            @Override
            public Iterator<Map.Entry<Integer, String>> iterator() {
                return new Iterator<Map.Entry<Integer, String>>() {

                    private Node current = minimum(root);

                    @Override
                    public boolean hasNext() {
                        return current != null;
                    }

                    @Override
                    public Map.Entry<Integer, String> next() {
                        if (current == null) {
                            throw new NoSuchElementException();
                        }

                        Node node = current;
                        current = successor(current);

                        return new AbstractMap.SimpleEntry<>(
                                node.key,
                                node.value
                        );
                    }
                };
            }
        };
    }


    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{");

        appendInOrder(root, result);

        if (result.length() > 1) {
            result.setLength(result.length() - 2);
        }

        result.append("}");

        return result.toString();
    }

    private void appendInOrder(Node node, StringBuilder result) {
        if (node == null) {
            return;
        }

        appendInOrder(node.left, result);

        result.append(node.key)
                .append("=")
                .append(node.value)
                .append(", ");

        appendInOrder(node.right, result);
    }
}