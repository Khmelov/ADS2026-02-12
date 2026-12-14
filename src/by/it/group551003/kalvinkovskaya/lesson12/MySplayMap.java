package by.it.group551003.kalvinkovskaya.lesson12;

import java.util.Comparator;
import java.util.NavigableMap;
import java.util.NoSuchElementException;

@SuppressWarnings("unused")
public class MySplayMap implements NavigableMap<Integer, String> {

    private static class SimpleEntry implements java.util.Map.Entry<Integer, String> {
        private final Integer key;
        private String value;

        SimpleEntry(Integer key, String value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer getKey() {
            return key;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String setValue(String value) {
            throw new UnsupportedOperationException("Изменение значения через Entry не поддерживается");
        }
    }

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;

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

    @SuppressWarnings("SuspiciousNameCombination")
    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;

        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;

        y.right = x;
        x.parent = y;
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;

        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;

        y.left = x;
        x.parent = y;
    }

    private void splay(Node x) {
        if (x == null) return;
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;

            if (g == null) {
                // Zig: родитель является корнем
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else {
                // Zig-Zig или Zig-Zag
                if (x == p.left && p == g.left) {
                    rotateRight(g);
                    rotateRight(p);
                } else if (x == p.right && p == g.right) {
                    rotateLeft(g);
                    rotateLeft(p);
                } else if (x == p.right && p == g.left) {
                    rotateLeft(p);
                    rotateRight(g);
                } else {
                    rotateRight(p);
                    rotateLeft(g);
                }
            }
        }
        root = x;
    }

    private Node findNode(Integer key) {
        Node curr = root;
        Node lastVisited = null;
        while (curr != null) {
            lastVisited = curr;
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) return curr;
            else if (cmp < 0) curr = curr.left;
            else curr = curr.right;
        }
        if (lastVisited != null) splay(lastVisited);
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException("Ключ не может быть null");

        if (root == null) {
            root = new Node(key, value, null);
            size = 1;
            return null;
        }

        Node curr = root;
        Node parent = null;
        int cmp = 0;

        while (curr != null) {
            parent = curr;
            cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                String oldVal = curr.value;
                curr.value = value;
                splay(curr);
                return oldVal;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }

        Node newNode = new Node(key, value, parent);
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;

        size++;
        splay(newNode);
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node res = findNode((Integer) key);
        if (res != null) {
            return res.value;
        }
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node target = findNode((Integer) key);
        if (target == null) return null;

        splay(target);
        String oldValue = target.value;

        if (target.left == null) {
            root = target.right;
            if (root != null) root.parent = null;
        } else if (target.right == null) {
            root = target.left;
            root.parent = null;
        } else {
            Node leftMax = target.left;
            while (leftMax.right != null) {
                leftMax = leftMax.right;
            }

            Node rightSub = target.right;
            root = target.left;
            root.parent = null;

            splay(leftMax);
            root.right = rightSub;
            if (rightSub != null) rightSub.parent = root;
        }
        size--;
        return oldValue;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        if (value == null) return false;
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node n, Object value) {
        if (n == null) return false;
        if (value.equals(n.value)) return true;
        return containsValueRecursive(n.left, value) || containsValueRecursive(n.right, value);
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
    public String toString() {
        if (isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        buildToString(root, sb);

        if (sb.length() >= 2) {
            sb.delete(sb.length() - 2, sb.length());
        }
        sb.append("}");
        return sb.toString();
    }

    private void buildToString(Node node, StringBuilder sb) {
        if (node == null) return;
        buildToString(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        buildToString(node.right, sb);
    }

    private Node findFloor(Integer key) {
        Node curr = root;
        Node best = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                best = curr;
                break;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                best = curr;
                curr = curr.right;
            }
        }
        if (best != null) splay(best);
        return best;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findFloor(key);
        return res != null ? res.key : null;
    }

    private Node findLower(Integer key) {
        Node curr = root;
        Node best = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp <= 0) {
                curr = curr.left;
            } else {
                best = curr;
                curr = curr.right;
            }
        }
        if (best != null) splay(best);
        return best;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findLower(key);
        return res != null ? res.key : null;
    }

    private Node findCeiling(Integer key) {
        Node curr = root;
        Node best = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp == 0) {
                best = curr;
                break;
            } else if (cmp < 0) {
                best = curr;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        if (best != null) splay(best);
        return best;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findCeiling(key);
        return res != null ? res.key : null;
    }

    private Node findHigher(Integer key) {
        Node curr = root;
        Node best = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp >= 0) {
                curr = curr.right;
            } else {
                best = curr;
                curr = curr.left;
            }
        }
        if (best != null) splay(best);
        return best;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findHigher(key);
        return res != null ? res.key : null;
    }

    @Override
    public Integer firstKey() {
        if (isEmpty()) throw new NoSuchElementException("Map is empty");
        Node curr = root;
        while (curr.left != null) curr = curr.left;
        splay(curr);
        return curr.key;
    }

    @Override
    public Integer lastKey() {
        if (isEmpty()) throw new NoSuchElementException("Map is empty");
        Node curr = root;
        while (curr.right != null) curr = curr.right;
        splay(curr);
        return curr.key;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        if (toKey == null) throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        collectHeadMap(root, toKey, inclusive, result);
        return result;
    }

    private void collectHeadMap(Node node, Integer toKey, boolean inclusive, MySplayMap result) {
        if (node == null) return;
        collectHeadMap(node.left, toKey, inclusive, result);
        if (inclusive ? node.key <= toKey : node.key < toKey) {
            result.put(node.key, node.value);
            collectHeadMap(node.right, toKey, inclusive, result);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        if (fromKey == null) throw new NullPointerException();
        MySplayMap result = new MySplayMap();
        collectTailMap(root, fromKey, inclusive, result);
        return result;
    }

    private void collectTailMap(Node node, Integer fromKey, boolean inclusive, MySplayMap result) {
        if (node == null) return;
        if (inclusive ? node.key >= fromKey : node.key > fromKey) {
            collectTailMap(node.left, fromKey, inclusive, result);
            result.put(node.key, node.value);
            collectTailMap(node.right, fromKey, inclusive, result);
        } else {
            collectTailMap(node.right, fromKey, inclusive, result);
        }
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null; // Используем естественный порядок Integer
    }

    @Override
    public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException("entrySet not implemented per assignment constraints");
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException("keySet not implemented per assignment constraints");
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException("values not implemented per assignment constraints");
    }

    @Override
    public NavigableMap<Integer, String> descendingMap() {
        throw new UnsupportedOperationException("descendingMap not implemented");
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
        throw new UnsupportedOperationException("subMap with booleans not implemented");
    }

    @Override
    public java.util.Map.Entry<Integer, String> firstEntry() {
        throw new UnsupportedOperationException("firstEntry not implemented");
    }

    @Override
    public java.util.Map.Entry<Integer, String> lastEntry() {
        throw new UnsupportedOperationException("lastEntry not implemented");
    }

    @Override
    public java.util.Map.Entry<Integer, String> pollFirstEntry() {
        throw new UnsupportedOperationException("pollFirstEntry not implemented");
    }

    @Override
    public java.util.Map.Entry<Integer, String> pollLastEntry() {
        throw new UnsupportedOperationException("pollLastEntry not implemented");
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException("subMap not implemented");
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException("putAll not implemented");
    }

    @Override
    public java.util.Map.Entry<Integer, String> lowerEntry(Integer key) {
        if (key == null) {
            throw new NullPointerException("Ключ не может быть null");
        }
        Node res = findLower(key);
        if (res != null) {
            return new SimpleEntry(res.key, res.value);
        }
        return null;
    }

    @Override
    public java.util.Map.Entry<Integer, String> floorEntry(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findFloor(key);
        return res != null ? new SimpleEntry(res.key, res.value) : null;
    }

    @Override
    public java.util.Map.Entry<Integer, String> ceilingEntry(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findCeiling(key);
        return res != null ? new SimpleEntry(res.key, res.value) : null;
    }

    @Override
    public java.util.Map.Entry<Integer, String> higherEntry(Integer key) {
        if (key == null) throw new NullPointerException();
        Node res = findHigher(key);
        return res != null ? new SimpleEntry(res.key, res.value) : null;
    }

    @Override
    public java.util.NavigableSet<Integer> navigableKeySet() {
        java.util.TreeSet<Integer> keySet = new java.util.TreeSet<>();
        collectKeys(root, keySet);
        return keySet;
    }

    private void collectKeys(Node node, java.util.TreeSet<Integer> set) {
        if (node == null) return;
        collectKeys(node.left, set);
        set.add(node.key);
        collectKeys(node.right, set);
    }

    @Override
    public java.util.NavigableSet<Integer> descendingKeySet() {
        return navigableKeySet().descendingSet();
    }

}
