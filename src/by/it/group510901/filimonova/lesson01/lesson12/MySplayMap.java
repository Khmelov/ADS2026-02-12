package by.it.group510901.filimonova.lesson01.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

// Навигационный словарь на основе splay-дерева ("расширяющегося" дерева).
// Главная операция - splay(key): поворотами поднять узел с ключом key
// (или последний узел на пути поиска, если key нет) в корень.
// Часто используемые ключи оказываются у корня, и в среднем
// каждая операция работает за O(log n) (амортизированно).
public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    /////////////////////////////////////////////////////////////////////////
    //////                Вспомогательные методы splay-дерева          ///////
    /////////////////////////////////////////////////////////////////////////

    // правый поворот: левый ребёнок поднимается на место h
    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        return x;
    }

    // левый поворот: правый ребёнок поднимается на место h
    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        return x;
    }

    // Splay: поднять узел с ключом key (или ближайший к нему на пути поиска)
    // в корень поддерева h. Возвращает новый корень поддерева.
    // За один шаг смотрим на ДВА уровня вниз (ребёнок и внук):
    //  zig-zig - внук с той же стороны, что и ребёнок -> два поворота в одну сторону;
    //  zig-zag - внук с другой стороны -> поворот у ребёнка, потом у h;
    //  zig     - остался один уровень -> один поворот.
    private Node splay(Node h, Integer key) {
        if (h == null) {
            return null;
        }
        int cmp1 = key.compareTo(h.key);
        if (cmp1 < 0) {
            if (h.left == null) {
                return h; // ключа нет, ближе подойти нельзя
            }
            int cmp2 = key.compareTo(h.left.key);
            if (cmp2 < 0) {
                // zig-zig (лево-лево): сначала поднимаем внука, потом поворачиваем h
                h.left.left = splay(h.left.left, key);
                h = rotateRight(h);
            } else if (cmp2 > 0) {
                // zig-zag (лево-право)
                h.left.right = splay(h.left.right, key);
                if (h.left.right != null) {
                    h.left = rotateLeft(h.left);
                }
            }
            // последний поворот (zig), поднимающий нужный узел в корень
            if (h.left == null) {
                return h;
            }
            return rotateRight(h);
        } else if (cmp1 > 0) {
            // всё зеркально: ключ справа
            if (h.right == null) {
                return h;
            }
            int cmp2 = key.compareTo(h.right.key);
            if (cmp2 > 0) {
                // zig-zig (право-право)
                h.right.right = splay(h.right.right, key);
                h = rotateLeft(h);
            } else if (cmp2 < 0) {
                // zig-zag (право-лево)
                h.right.left = splay(h.right.left, key);
                if (h.right.left != null) {
                    h.right = rotateRight(h.right);
                }
            }
            if (h.right == null) {
                return h;
            }
            return rotateLeft(h);
        } else {
            return h; // ключ уже в корне поддерева
        }
    }

    // Обход в порядке возрастания для toString
    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(node.key).append('=').append(node.value);
        inOrder(node.right, sb);
    }

    // Есть ли значение в поддереве (обходим все узлы)
    private boolean containsValue(Node node, Object value) {
        if (node == null) {
            return false;
        }
        if (value == null) {
            if (node.value == null) {
                return true;
            }
        } else if (value.equals(node.value)) {
            return true;
        }
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    // Скопировать в result пары с ключом < toKey (или <= toKey, если inclusive)
    private void fillHead(Node node, Integer toKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(toKey);
        fillHead(node.left, toKey, inclusive, result); // слева ключи меньше - смотрим всегда
        if (cmp < 0 || (inclusive && cmp == 0)) {
            result.put(node.key, node.value);
            fillHead(node.right, toKey, inclusive, result);
        }
    }

    // Скопировать в result пары с ключом >= fromKey (или > fromKey, если !inclusive)
    private void fillTail(Node node, Integer fromKey, boolean inclusive, MySplayMap result) {
        if (node == null) {
            return;
        }
        int cmp = node.key.compareTo(fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            fillTail(node.left, fromKey, inclusive, result);
            result.put(node.key, node.value);
        }
        fillTail(node.right, fromKey, inclusive, result); // справа ключи больше - смотрим всегда
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }
        root = splay(root, key); // поднимаем ключ (или соседа) в корень
        int cmp = key.compareTo(root.key);
        if (cmp == 0) {
            String old = root.value; // ключ уже был - меняем значение
            root.value = value;
            return old;
        }
        // Ключа нет. Новый узел становится корнем,
        // а старый корень с одной из своих половин - его ребёнком.
        Node node = new Node(key, value);
        if (cmp < 0) {
            node.left = root.left;   // всё, что меньше старого корня и меньше key
            node.right = root;       // старый корень и его правая часть больше key
            root.left = null;
        } else {
            node.right = root.right;
            node.left = root;
            root.right = null;
        }
        root = node;
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (root == null) {
            return null;
        }
        Integer k = (Integer) key;
        root = splay(root, k);
        if (k.compareTo(root.key) != 0) {
            return null; // ключа нет
        }
        String old = root.value;
        // Удаляемый узел в корне. Склеиваем (join) его левое и правое поддеревья.
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightPart = root.right;
            // Splay по k в левом поддереве поднимает его МАКСИМУМ в корень
            // (все ключи там меньше k), а у максимума нет правого ребёнка
            root = splay(root.left, k);
            root.right = rightPart; // подвешиваем правую часть
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (root == null) {
            return null;
        }
        Integer k = (Integer) key;
        root = splay(root, k); // даже поиск перестраивает дерево
        if (k.compareTo(root.key) == 0) {
            return root.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        if (root == null) {
            return false;
        }
        Integer k = (Integer) key;
        root = splay(root, k);
        return k.compareTo(root.key) == 0;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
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

    // Ключи строго меньше toKey
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        return headMap(toKey, false);
    }

    // Ключи больше или равные fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        fillHead(root, toKey, inclusive, result);
        return result;
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        MySplayMap result = new MySplayMap();
        fillTail(root, fromKey, inclusive, result);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException(); // как в TreeMap
        }
        Node current = root;
        while (current.left != null) { // самый левый узел - минимум
            current = current.left;
        }
        return current.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node current = root;
        while (current.right != null) { // самый правый узел - максимум
            current = current.right;
        }
        return current.key;
    }

    // Наибольший ключ, строго меньший key (или null)
    @Override
    public Integer lowerKey(Integer key) {
        Integer best = null;
        Node current = root;
        while (current != null) {
            if (current.key.compareTo(key) < 0) {
                best = current.key;      // подходит; ищем ещё ближе к key - справа
                current = current.right;
            } else {
                current = current.left;  // слишком большой - идём влево
            }
        }
        return best;
    }

    // Наибольший ключ, меньший или равный key (или null)
    @Override
    public Integer floorKey(Integer key) {
        Integer best = null;
        Node current = root;
        while (current != null) {
            int cmp = current.key.compareTo(key);
            if (cmp == 0) {
                return current.key;      // точное совпадение - лучше не бывает
            }
            if (cmp < 0) {
                best = current.key;
                current = current.right;
            } else {
                current = current.left;
            }
        }
        return best;
    }

    // Наименьший ключ, больший или равный key (или null)
    @Override
    public Integer ceilingKey(Integer key) {
        Integer best = null;
        Node current = root;
        while (current != null) {
            int cmp = current.key.compareTo(key);
            if (cmp == 0) {
                return current.key;
            }
            if (cmp > 0) {
                best = current.key;      // подходит; ищем ещё ближе к key - слева
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return best;
    }

    // Наименьший ключ, строго больший key (или null)
    @Override
    public Integer higherKey(Integer key) {
        Integer best = null;
        Node current = root;
        while (current != null) {
            if (current.key.compareTo(key) > 0) {
                best = current.key;
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return best;
    }

    // null означает "естественный порядок ключей"
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Остальные методы интерфейса NavigableMap (не требуются по заданию) //
    /////////////////////////////////////////////////////////////////////////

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
    public NavigableSet<Integer> navigableKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableSet<Integer> descendingKeySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive,
                                                Integer toKey, boolean toInclusive) {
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
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}
