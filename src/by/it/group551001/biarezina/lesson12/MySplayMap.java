package by.it.group551001.biarezina.lesson12;
//    Задание на уровень C
//
//    Создайте class MySplayMap, который реализует интерфейс NavigableMap<Integer, String>
//    и работает на основе splay-дерева
//    БЕЗ использования других классов СТАНДАРТНОЙ БИБЛИОТЕКИ
//
//    Метод toString() должен выводить элементы в порядке возрастания ключей
//    Формат вывода: скобки (фигурные) и разделители
//    (знак равенства и запятая с пробелом) должны
//    быть такими же как в методе toString() обычной коллекции
//
//    /////////////////////////////////////////////////////////////////////////
//    //////               Обязательные к реализации методы             ///////
//    /////////////////////////////////////////////////////////////////////////
//
//                toString()
//                -put(Integer,String)
//                -remove(Integer)
//                -get(Integer)
//                -containsKey(Integer)
//                -containsValue(String)
//
//                -size()
//                -clear()
//                -isEmpty()
//
//                headMap(Integer)
//                tailMap(Integer)
//                -firstKey()
//                -lastKey()
//
//                -lowerKey(Integer)
//                -floorKey(Integer)
//                -ceilingKey(Integer)
//                -higherKey(Integer)


import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {
    private class Node {
        Integer key;
        String value;
        Node left, right, parent;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root = null;
    private Integer size = 0;

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) return null;
        Node curr = root;
        Integer result = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp > 0) {
                result = curr.key;
                curr = curr.right;
            } else {
                curr = curr.left;
            }
        }
        return result;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) return null;
        Node curr = root;
        Integer result = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp >= 0) {
                result = curr.key;
                curr = curr.right;
            } else {
                curr = curr.left;
            }
        }
        return result;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) return null;
        Node curr = root;
        Integer result = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp <= 0) {
                result = curr.key;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return result;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null) return null;
        Node curr = root;
        Integer result = null;
        while (curr != null) {
            int cmp = key.compareTo(curr.key);
            if (cmp < 0) {
                result = curr.key;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return result;
    }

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


    public Comparator<? super Integer> comparator() {
        return null;
    }


    private void splay(Node x) {
        if (x == null) return;
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                // Zig
                if (x == p.left) rotateRight(p);
                else rotateLeft(p);
            } else if (x == p.left && p == g.left) {
                // Zig-Zig (left-left)
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                // Zig-Zig (right-right)
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                // Zig-Zag (left-right)
                rotateLeft(p);
                rotateRight(g);
            } else {
                // Zig-Zag (right-left)
                rotateRight(p);
                rotateLeft(g);
            }
        }
    }

    private void rotateLeft(Node h) {
        Node x = h.right;
        if (x != null) {
            h.right = x.left;
            if (x.left != null) x.left.parent = h;
            x.parent = h.parent;
        }
        if (h.parent == null) root = x;
        else if (h == h.parent.left) h.parent.left = x;
        else h.parent.right = x;
        if (x != null) {
            x.left = h;
        }
        h.parent = x;
    }

    private void rotateRight(Node h) {
        Node x = h.left;
        if (x != null) {
            h.left = x.right;
            if (x.right != null) x.right.parent = h;
            x.parent = h.parent;
        }
        if (h.parent == null) root = x;
        else if (h == h.parent.left) h.parent.left = x;
        else h.parent.right = x;
        if (x != null) {
            x.right = h;
        }
        h.parent = x;
    }

    @Override
    public Integer firstKey() {
        if (root == null) return null;
        Node curr = root;
        while(curr.left != null) curr = curr.left;
        return curr.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) return null;
        Node curr = root;
        while(curr.right != null) curr = curr.right;
        return curr.key;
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
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueRecursive(root, value);
    }

    private boolean containsValueRecursive(Node node, Object value) {
        if (node == null) return false;
        if (Objects.equals(value, node.value)) return true;
        return containsValueRecursive(node.left, value) || containsValueRecursive(node.right, value);
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MySplayMap subMap = new MySplayMap();
        addHeadMap(root, toKey, subMap);
        return subMap;
    }

    private void addHeadMap(Node node, Integer toKey, MySplayMap subMap) {
        if (node == null) return;
        int cmp = node.key.compareTo(toKey);
        if (cmp < 0) {
            subMap.put(node.key, node.value);
            addHeadMap(node.left, toKey, subMap);
            addHeadMap(node.right, toKey, subMap);
        } else {
            addHeadMap(node.left, toKey, subMap);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MySplayMap subMap = new MySplayMap();
        addTailMap(root, fromKey, subMap);
        return subMap;
    }

    private void addTailMap(Node node, Integer fromKey, MySplayMap subMap) {
        if (node == null) return;
        int cmp = node.key.compareTo(fromKey);
        if (cmp >= 0) {
            subMap.put(node.key, node.value);
            addTailMap(node.left, fromKey, subMap);
            addTailMap(node.right, fromKey, subMap);
        } else {
            addTailMap(node.right, fromKey, subMap);
        }
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        SortedMap<Integer, String> map = tailMap(fromKey);
        return ((MySplayMap) map).headMap(toKey);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node curr = root;
        Node last = null;
        while (curr != null) {
            last = curr;
            int cmp = k.compareTo(curr.key);
            if (cmp < 0) curr = curr.left;
            else if (cmp > 0) curr = curr.right;
            else {
                splay(curr);
                return curr.value;
            }
        }
        if (last != null) splay(last);
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new IllegalArgumentException();
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        Node curr = root;
        Node parent = null;
        int cmp = 0;
        while (curr != null) {
            parent = curr;
            cmp = key.compareTo(curr.key);
            if (cmp < 0) curr = curr.left;
            else if (cmp > 0) curr = curr.right;
            else {
                String old = curr.value;
                curr.value = value;
                splay(curr);
                return old;
            }
        }
        Node newNode = new Node(key, value);
        newNode.parent = parent;
        if (cmp < 0) parent.left = newNode;
        else parent.right = newNode;
        splay(newNode);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        String val = get(key); // Подтягиваем узел наверх, если он есть
        if (val == null) return null;

        Node leftSub = root.left;
        Node rightSub = root.right;

        if (leftSub != null) leftSub.parent = null;
        if (rightSub != null) rightSub.parent = null;

        if (leftSub == null) {
            root = rightSub;
        } else {
            root = leftSub;
            // максимум в левом поддереве и splay
            Node max = leftSub;
            while (max.right != null) max = max.right;
            splay(max);
            max.right = rightSub;
            if (rightSub != null) rightSub.parent = max;
        }
        size--;
        return val;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {

    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public Set<Integer> keySet() {
        return Set.of();
    }

    @Override
    public Collection<String> values() {
        return List.of();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        return Set.of();
    }

    @Override
    public String toString() {
        if (isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node != null) {
            inOrder(node.left, sb);
            if (sb.length() > 1) sb.append(", ");
            sb.append(node.key).append("=").append(node.value);
            inOrder(node.right, sb);
        }
    }
}