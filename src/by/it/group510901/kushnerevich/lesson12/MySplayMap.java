package by.it.group510901.kushnerevich.lesson12;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.Comparator;
import java.util.Map;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size; // отдельно держим размер, чтобы size() был за о(1) а не обходить всё дерево

    // правый поворот: левый ребёнок x поднимается наверх, x уезжает вправо
    private Node rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        y.right = x;
        return y;
    }

    // левый поворот: правый ребёнок x поднимается наверх, x уезжает влево
    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        return y;
    }

    // вот тут вся суть сплей-дерева: каждый раз когда мы что-то искали или добавляли,
    // этот узел надо поднять в самый корень чтобы следующие запросы к нему были за о(1)
    private Node splay(Node h, int key) {
        if (h == null) return null;

        // если ключ меньше, значит цель в левом поддереве, надо там посплейить а потом поднять
        if (key < h.key) {
            if (h.left == null) return h; // ключа нет, но текущий всё равно можно поднять (хотя в стандартной реализации тут просто выходим)

            // zig-zig случай (левый-левый): сначала крутим деда, потом родителя
            if (key < h.left.key) {
                h.left.left = splay(h.left.left, key);
                h = rotateRight(h);
            }
            // zig-zag случай (левый-правый): сначала крутим родителя влево, потом деда вправо
            else if (key > h.left.key) {
                h.left.right = splay(h.left.right, key);
                if (h.left.right != null) h.left = rotateLeft(h.left);
            }

            // после того как разобрались с левым поддеревом, если там что-то есть, крутим сам h
            return h.left == null ? h : rotateRight(h);

        } else if (key > h.key) {
            if (h.right == null) return h;

            // zig-zig (правый-правый)
            if (key > h.right.key) {
                h.right.right = splay(h.right.right, key);
                h = rotateLeft(h);
            }
            // zig-zag (правый-левый)
            else if (key < h.right.key) {
                h.right.left = splay(h.right.left, key);
                if (h.right.left != null) h.right = rotateRight(h.right);
            }

            return h.right == null ? h : rotateLeft(h);
        } else {
            // нашли нужный ключ — он уже корень этого поддерева, возвращаем как есть
            return h;
        }
    }

    @Override
    public String put(Integer key, String value) {
        if (root == null) {
            root = new Node(key, value);
            size++;
            return null;
        }

        // сначала сплейим по ключу, чтобы близкий узел оказался в корне
        root = splay(root, key);

        if (key == root.key) {
            // ключ уже есть, просто меняем значение и возвращаем старое
            String old = root.value;
            root.value = value;
            return old;
        }

        // ключа нет, создаём новый узел и делаем его корнем (стандартная вставка в сплей-дерево)
        Node n = new Node(key, value);
        if (key < root.key) {
            n.left = root.left;
            n.right = root;
            root.left = null;
        } else {
            n.right = root.right;
            n.left = root;
            root.right = null;
        }
        root = n;
        size++;
        return null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null; // защита от чужого типа, чтобы не упасть
        int k = (Integer) key;
        if (root == null) return null;

        root = splay(root, k); // поднимаем найденный (или ближайший) узел в корень
        return root.key == k ? root.value : null; // если корень не тот — значит ключа нет
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        if (root == null) return null;

        root = splay(root, k);
        if (root.key != k) return null; // ключа нет, дерево уже посплейено, ничего не удаляем

        String old = root.value;
        // классическое удаление корня в сплей-дереве: склеиваем левое и правое поддеревья
        if (root.left == null) {
            root = root.right;
        } else {
            Node rightTree = root.right;
            Node leftTree = root.left;
            // левое поддерево делаем корнем и сплейим самый большой элемент (правый), чтобы к нему прицепить правое поддерево
            root = splay(leftTree, k);
            root.right = rightTree;
        }
        size--;
        return old;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        int k = (Integer) key;
        if (root == null) return false;
        root = splay(root, k); // заодно и сплейим, чтобы следующие обращения были быстрее
        return root.key == k;
    }

    @Override
    public boolean containsValue(Object value) {
        // тут ничего умного не придумать, просто рекурсивно обходим всё дерево
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        // аккуратно сравниваем через equals, потому что value может быть null
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        // всю память сборщику мусора, просто обнуляем корень и счётчик
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // ================== Навигационные методы ==================

    @Override
    public Integer firstKey() {
        // минимальный ключ — самый левый узел
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.left != null) cur = cur.left;
        root = splay(root, cur.key); // сплейим его в корень
        return cur.key;
    }

    @Override
    public Integer lastKey() {
        // максимальный ключ — самый правый узел
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        root = splay(root, cur.key);
        return cur.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        // строго меньше — ищем кандидата, который меньше key, но максимален из таких
        Node cur = root;
        Node best = null;
        while (cur != null) {
            if (cur.key < key) {
                best = cur;
                cur = cur.right; // может есть ещё ближе к key справа
            } else {
                cur = cur.left;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer floorKey(Integer key) {
        // меньше либо равно
        Node cur = root;
        Node best = null;
        while (cur != null) {
            if (cur.key <= key) {
                best = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        // больше либо равно
        Node cur = root;
        Node best = null;
        while (cur != null) {
            if (cur.key >= key) {
                best = cur;
                cur = cur.left; // ищем ещё ближе к key слева
            } else {
                cur = cur.right;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public Integer higherKey(Integer key) {
        // строго больше
        Node cur = root;
        Node best = null;
        while (cur != null) {
            if (cur.key > key) {
                best = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        return best == null ? null : best.key;
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey) {
        // возвращаем новую мапу со всеми элементами строго меньше toKey
        MySplayMap result = new MySplayMap();
        headHelper(root, toKey, result);
        return result;
    }

    private void headHelper(Node n, int toKey, MySplayMap result) {
        if (n == null) return;
        if (n.key < toKey) {
            // подходит, идём и влево и вправо
            headHelper(n.left, toKey, result);
            result.put(n.key, n.value);
            headHelper(n.right, toKey, result);
        } else {
            // сам не подходит, значит правые точно больше — туда не ходим
            headHelper(n.left, toKey, result);
        }
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey) {
        // аналогично, но элементы больше либо равны fromKey
        MySplayMap result = new MySplayMap();
        tailHelper(root, fromKey, result);
        return result;
    }

    private void tailHelper(Node n, int fromKey, MySplayMap result) {
        if (n == null) return;
        if (n.key >= fromKey) {
            tailHelper(n.left, fromKey, result);
            result.put(n.key, n.value);
            tailHelper(n.right, fromKey, result);
        } else {
            // сам меньше fromKey, значит левые точно не подойдут — туда не ходим
            tailHelper(n.right, fromKey, result);
        }
    }

    // ================== toString и вспомогательные ==================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        // костыль с массивом из-за того что нельзя менять локальную переменную в лямбде (или в нашем случае просто удобно пробросить флаг в рекурсию)
        boolean[] first = {true};
        inOrder(root, sb, first);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb, boolean[] first) {
        // симметричный обход даёт ключи по возрастанию
        if (node == null) return;
        inOrder(node.left, sb, first);
        if (!first[0]) sb.append(", ");
        sb.append(node.key).append('=').append(node.value);
        first[0] = false;
        inOrder(node.right, sb, first);
    }

    // ================== методы которые требуются интерфейсом но не заданием ==================

    @Override
    public Comparator<? super Integer> comparator() {
        return null; // natural ordering, компаратора нет
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Entry<Integer, String> lowerEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> floorEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> ceilingEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> higherEntry(Integer key) { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> firstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> lastEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> pollFirstEntry() { throw new UnsupportedOperationException(); }
    @Override
    public Entry<Integer, String> pollLastEntry() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override
    public java.util.NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override
    public java.util.NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }
    @Override
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) { throw new UnsupportedOperationException(); }
    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) { throw new UnsupportedOperationException(); }
    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) { throw new UnsupportedOperationException(); }
}