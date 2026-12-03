package by.it.group510902.gordeev.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = false;
    private static final boolean BLACK = true;

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean color = RED;   // новый узел всегда красный

        Node(int key, String value, Node parent) {
            this.key = key;
            this.value = value;
            this.parent = parent;
        }
    }

    private Node root;
    private int size;

    //вспомогательные методы

    private static boolean colorOf(Node p) {
        return p == null ? BLACK : p.color;
    }

    private static Node parentOf(Node p) {
        return p == null ? null : p.parent;
    }

    private static Node leftOf(Node p) {
        return p == null ? null : p.left;
    }

    private static Node rightOf(Node p) {
        return p == null ? null : p.right;
    }

    private static void setColor(Node p, boolean c) {
        if (p != null) {
            p.color = c;
        }
    }

    private void rotateLeft(Node p) {
        if (p == null) {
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
        } else if (p.parent.left == p) {
            p.parent.left = r;
        } else {
            p.parent.right = r;
        }
        r.left = p;
        p.parent = r;
    }

    private void rotateRight(Node p) {
        if (p == null) {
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
        } else if (p.parent.right == p) {
            p.parent.right = l;
        } else {
            p.parent.left = l;
        }
        l.right = p;
        p.parent = l;
    }

    private Node find(int key) {
        Node n = root;
        while (n != null) {
            if (key < n.key) {
                n = n.left;
            } else if (key > n.key) {
                n = n.right;
            } else {
                return n;
            }
        }
        return null;
    }

    private Node first() {
        Node n = root;
        if (n != null) {
            while (n.left != null) {
                n = n.left;
            }
        }
        return n;
    }

    private Node last() {
        Node n = root;
        if (n != null) {
            while (n.right != null) {
                n = n.right;
            }
        }
        return n;
    }

    /** Следующий по возрастанию ключа узел */
    private static Node successor(Node t) {
        if (t == null) {
            return null;
        }
        if (t.right != null) {
            Node p = t.right;
            while (p.left != null) {
                p = p.left;
            }
            return p;
        }
        Node p = t.parent;
        Node ch = t;
        while (p != null && ch == p.right) {
            ch = p;
            p = p.parent;
        }
        return p;
    }

    /** Узел с наименьшим ключом, который >= key (или null) */
    private Node ceilingNode(int key) {
        Node n = root;
        Node best = null;
        while (n != null) {
            if (key <= n.key) {
                best = n;
                n = n.left;
            } else {
                n = n.right;
            }
        }
        return best;
    }

    //вставка

    private void fixAfterInsertion(Node x) {
        x.color = RED;
        while (x != null && x != root && x.parent.color == RED) {
            if (parentOf(x) == leftOf(parentOf(parentOf(x)))) {
                Node y = rightOf(parentOf(parentOf(x)));          // дядя
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } else {
                    if (x == rightOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateLeft(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateRight(parentOf(parentOf(x)));
                }
            } else {
                Node y = leftOf(parentOf(parentOf(x)));
                if (colorOf(y) == RED) {
                    setColor(parentOf(x), BLACK);
                    setColor(y, BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    x = parentOf(parentOf(x));
                } else {
                    if (x == leftOf(parentOf(x))) {
                        x = parentOf(x);
                        rotateRight(x);
                    }
                    setColor(parentOf(x), BLACK);
                    setColor(parentOf(parentOf(x)), RED);
                    rotateLeft(parentOf(parentOf(x)));
                }
            }
        }
        root.color = BLACK;
    }

    //удаление

    private void deleteNode(Node p) {
        size--;
        if (p.left != null && p.right != null) {
            Node s = successor(p);       // копируем данные преемника, физически удаляем его узел
            p.key = s.key;
            p.value = s.value;
            p = s;
        }
        Node replacement = p.left != null ? p.left : p.right;
        if (replacement != null) {
            replacement.parent = p.parent;
            if (p.parent == null) {
                root = replacement;
            } else if (p == p.parent.left) {
                p.parent.left = replacement;
            } else {
                p.parent.right = replacement;
            }
            p.left = null;
            p.right = null;
            p.parent = null;
            if (p.color == BLACK) {
                fixAfterDeletion(replacement);
            }
        } else if (p.parent == null) {
            root = null;
        } else {
            if (p.color == BLACK) {
                fixAfterDeletion(p);     // p работает как «фантомный» лист
            }
            if (p.parent != null) {
                if (p == p.parent.left) {
                    p.parent.left = null;
                } else if (p == p.parent.right) {
                    p.parent.right = null;
                }
                p.parent = null;
            }
        }
    }

    private void fixAfterDeletion(Node x) {
        while (x != root && colorOf(x) == BLACK) {
            if (x == leftOf(parentOf(x))) {
                Node sib = rightOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateLeft(parentOf(x));
                    sib = rightOf(parentOf(x));
                }
                if (colorOf(leftOf(sib)) == BLACK && colorOf(rightOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                } else {
                    if (colorOf(rightOf(sib)) == BLACK) {
                        setColor(leftOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateRight(sib);
                        sib = rightOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(rightOf(sib), BLACK);
                    rotateLeft(parentOf(x));
                    x = root;
                }
            } else {
                Node sib = leftOf(parentOf(x));
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parentOf(x), RED);
                    rotateRight(parentOf(x));
                    sib = leftOf(parentOf(x));
                }
                if (colorOf(rightOf(sib)) == BLACK && colorOf(leftOf(sib)) == BLACK) {
                    setColor(sib, RED);
                    x = parentOf(x);
                } else {
                    if (colorOf(leftOf(sib)) == BLACK) {
                        setColor(rightOf(sib), BLACK);
                        setColor(sib, RED);
                        rotateLeft(sib);
                        sib = leftOf(parentOf(x));
                    }
                    setColor(sib, colorOf(parentOf(x)));
                    setColor(parentOf(x), BLACK);
                    setColor(leftOf(sib), BLACK);
                    rotateRight(parentOf(x));
                    x = root;
                }
            }
        }
        setColor(x, BLACK);
    }

    //обязательные методы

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
        return find((Integer) key) != null;       // null -> NPE, чужой тип -> ClassCastException
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node n = first(); n != null; n = successor(n)) {
            if (n.value == value || (value != null && value.equals(n.value))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public String put(Integer key, String value) {
        int k = key;                              // null -> NPE, как в TreeMap
        if (root == null) {
            root = new Node(k, value, null);
            root.color = BLACK;
            size = 1;
            return null;
        }
        Node t = root;
        Node parent;
        do {
            parent = t;
            if (k < t.key) {
                t = t.left;
            } else if (k > t.key) {
                t = t.right;
            } else {
                String old = t.value;
                t.value = value;                  // ключ уже есть: дерево не меняется
                return old;
            }
        } while (t != null);
        Node e = new Node(k, value, parent);
        if (k < parent.key) {
            parent.left = e;
        } else {
            parent.right = e;
        }
        fixAfterInsertion(e);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) {
            return null;
        }
        String old = n.value;
        deleteNode(n);
        return old;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        return first().key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        return last().key;
    }

    /** Ключи строго меньше toKey. Возвращается независимая копия, не «окно» на исходную карту. */
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        int to = toKey;
        MyRbMap result = new MyRbMap();
        for (Node n = first(); n != null && n.key < to; n = successor(n)) {
            result.put(n.key, n.value);
        }
        return result;
    }

    /** Ключи больше или равные fromKey. Возвращается независимая копия. */
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        for (Node n = ceilingNode(fromKey); n != null; n = successor(n)) {
            result.put(n.key, n.value);
        }
        return result;
    }

    //toString: по возрастанию ключей, формат {k=v, k=v}

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        String result = "{";
        boolean firstItem = true;
        for (Node n = first(); n != null; n = successor(n)) {
            if (!firstItem) {
                result += ", ";
            }
            result += n.key + "=" + n.value;
            firstItem = false;
        }
        return result + "}";
    }

    //остальные методы SortedMap / Map

    /** Диапазон [fromKey, toKey): независимая копия */
    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        int from = fromKey;
        int to = toKey;
        if (from > to) {
            throw new IllegalArgumentException("fromKey > toKey");
        }
        MyRbMap result = new MyRbMap();
        for (Node n = ceilingNode(from); n != null && n.key < to; n = successor(n)) {
            result.put(n.key, n.value);
        }
        return result;
    }

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null;                              // естественный порядок
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

}