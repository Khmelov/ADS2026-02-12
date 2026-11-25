package by.it.group510901.kushnerevich.lesson12;
import java.util.SortedMap;
import java.util.Comparator;
import java.util.Map; // <<< вот этого не хватало, из-за этого putAll и entrySet не компилировались

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        Node parent; // родитель нужен чтобы при балансировке подниматься вверх и не тащить стек рекурсии
        boolean color; // true = красный, false = чёрный

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.color = RED; // новый узел всегда красный — это свойство кч-дерева
        }
    }

    private Node root;
    private int size; // отдельно держим размер, чтобы size() был за о(1)

    private boolean isRed(Node n) {
        // null считаем чёрным (правило кч-дерева: листья чёрные)
        return n != null && n.color == RED;
    }

    private Node grandparent(Node n) {
        return n.parent == null ? null : n.parent.parent;
    }

    // метод uncle() удалил, потому что он нигде не вызывался — я в insertFixup обращаюсь к дяде напрямую через g.right/g.left

    private void rotateLeft(Node x) {
        // зеркало правому повороту, тут y из правого ребёнка становится над x
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x; // не забыть перевесить родителя у среднего поддерева, иначе указатели развалятся
        y.parent = x.parent;
        if (x.parent == null) root = y; // если x был корнем, то новый корень — y
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        // классический правый поворот, x из левого ребёнка поднимается наверх
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y; // снова не забыть родителя у среднего поддерева
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y;
        y.parent = x;
    }

    private void insertFixup(Node z) {
        // тут вся магия кч-дерева: пока наш родитель красный (значит дед точно есть и он чёрный) — чиним
        while (z.parent != null && isRed(z.parent)) {
            Node g = grandparent(z);
            if (z.parent == g.left) {
                // родитель — левый ребёнок деда, значит смотрим на правого дядю
                Node u = g.right;
                if (isRed(u)) {
                    // случай 1: дядя красный — перекрашиваем отца, дядю и деда, поднимаемся к деду
                    z.parent.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == z.parent.right) {
                        // случай 2: дядя чёрный, но мы правый ребёнок — сначала левый поворот у родителя, чтобы свести к случаю 3
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // случай 3: дядя чёрный, мы левый ребёнок — перекрашиваем родителя и деда, крутим деда вправо
                    z.parent.color = BLACK;
                    g.color = RED;
                    rotateRight(g);
                }
            } else {
                // зеркально: родитель — правый ребёнок, смотрим на левого дядю
                Node u = g.left;
                if (isRed(u)) {
                    z.parent.color = BLACK;
                    u.color = BLACK;
                    g.color = RED;
                    z = g;
                } else {
                    if (z == z.parent.left) {
                        // случай 2 зеркально: мы левый ребёнок — сначала правый поворот у родителя
                        z = z.parent;
                        rotateRight(z);
                    }
                    // случай 3 зеркально: перекрашиваем и крутим деда влево
                    z.parent.color = BLACK;
                    g.color = RED;
                    rotateLeft(g);
                }
            }
        }
        root.color = BLACK; // корень всегда чёрный, иначе свойство нарушится
    }

    private void transplant(Node u, Node v) {
        // заменяет поддерево u на v у родителя u — вспомогательная штука для удаления
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent; // не забываем перевесить родителя у v, иначе удаление развалится
    }

    private Node minNode(Node n) {
        // самый левый узел = минимальный ключ
        while (n.left != null) n = n.left;
        return n;
    }

    private void removeFixup(Node x, Node parent) {
        // тут уже сложнее чем при вставке: parent приходится тащить отдельно, потому что x может быть null (когда удалили лист)
        while (x != root && !isRed(x)) {
            if (x == parent.left) {
                Node w = parent.right; // брат
                if (isRed(w)) {
                    // случай 1: брат красный — перекрашиваем его и родителя, крутим родителя влево, обновляем брата
                    w.color = BLACK;
                    parent.color = RED;
                    rotateLeft(parent);
                    w = parent.right;
                }
                if (!isRed(w.left) && !isRed(w.right)) {
                    // случай 2: оба ребёнка брата чёрные — красим брата в красный и поднимаемся к родителю
                    w.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(w.right)) {
                        // случай 3: правый ребёнок брата чёрный — перекрашиваем брата и его левого ребёнка, крутим брата вправо
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = parent.right;
                    }
                    // случай 4: правый ребёнок брата красный — финальный перекрас и поворот родителя
                    w.color = parent.color;
                    parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(parent);
                    x = root; // всё, дальше цикл не пойдёт
                }
            } else {
                // зеркально для правого ребёнка
                Node w = parent.left;
                if (isRed(w)) {
                    w.color = BLACK;
                    parent.color = RED;
                    rotateRight(parent);
                    w = parent.left;
                }
                if (!isRed(w.left) && !isRed(w.right)) {
                    w.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(w.left)) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = parent.left;
                    }
                    w.color = parent.color;
                    parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(parent);
                    x = root;
                }
            }
        }
        if (x != null) x.color = BLACK; // корень и поднятые узлы всегда чёрные в конце
    }

    private Node findNode(int key) {
        // обычный итеративный поиск по бст
        Node cur = root;
        while (cur != null) {
            if (key < cur.key) cur = cur.left;
            else if (key > cur.key) cur = cur.right;
            else return cur;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        // сначала обычная вставка как в бст, потом фиксим цвета
        Node existing = findNode(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        Node z = new Node(key, value);
        Node y = null; // будущий родитель
        Node x = root;
        while (x != null) {
            y = x;
            if (key < x.key) x = x.left;
            else x = x.right;
        }
        z.parent = y;
        if (y == null) root = z; // дерево было пустое
        else if (key < y.key) y.left = z;
        else y.right = z;
        size++;
        insertFixup(z); // вот тут начинается красно-чёрная магия
        return null; // ключа не было — по контракту возвращаем null
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null; // чтобы не упасть на чужом типе
        int k = (Integer) key;
        Node z = findNode(k);
        if (z == null) return null;
        String old = z.value; // запоминаем значение ДО удаления

        Node y = z; // y — узел, который реально уйдёт из дерева
        boolean yOriginalColor = y.color;
        Node x; // узел, который встанет на место y
        Node xParent; // родитель x, нужен если x окажется null

        if (z.left == null) {
            // нет левого ребёнка — просто переносим правого наверх
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            // нет правого — переносим левого
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            // два ребёнка — ищем минимум в правом поддереве, он встанет на место z
            y = minNode(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                // если минимум — прямой ребёнок z, то его родитель после переноса останется z
                xParent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color; // цвет y становится цветом z, иначе свойства кч поедут
        }
        size--;
        if (yOriginalColor == BLACK) {
            // если удалили чёрный узел — свойство нарушено, надо чинить
            removeFixup(x, xParent);
        }
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null; // защита от чужого типа
        Node n = findNode((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        // просто обходим всё дерево и сравниваем, ничего умнее тут не придумать
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        // сравниваем через equals аккуратно: value может быть null
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    @Override
    public int size() {
        return size; // отдельное поле, не считаем обходом
    }

    @Override
    public void clear() {
        // всю память сборщику мусора, он сам разберётся — просто обнуляем корень и счётчик
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Integer firstKey() {
        // в отсортированной мапе минимальный ключ — это самый левый узел
        if (root == null) throw new java.util.NoSuchElementException();
        return minNode(root).key;
    }

    @Override
    public Integer lastKey() {
        // аналогично, максимальный — самый правый узел
        if (root == null) throw new java.util.NoSuchElementException();
        Node cur = root;
        while (cur.right != null) cur = cur.right;
        return cur.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        // возвращаем новую мапу со всеми элементами строго меньше toKey
        MyRbMap result = new MyRbMap();
        headHelper(root, toKey, result);
        return result;
    }

    private void headHelper(Node n, int toKey, MyRbMap result) {
        // обычный обход с отсечением: если ключ меньше toKey — идём и влево и вправо, иначе только влево
        if (n == null) return;
        if (n.key < toKey) {
            headHelper(n.left, toKey, result);
            result.put(n.key, n.value);
            headHelper(n.right, toKey, result);
        } else {
            headHelper(n.left, toKey, result); // правые точно больше, туда не ходим
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        // аналогично headMap, но ключи больше или равны fromKey
        MyRbMap result = new MyRbMap();
        tailHelper(root, fromKey, result);
        return result;
    }

    private void tailHelper(Node n, int fromKey, MyRbMap result) {
        if (n == null) return;
        if (n.key >= fromKey) {
            tailHelper(n.left, fromKey, result); // левые тоже могут подойти
            result.put(n.key, n.value);
            tailHelper(n.right, fromKey, result);
        } else {
            tailHelper(n.right, fromKey, result); // левые точно меньше, туда не ходим
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        // флаг first нужен чтобы не поставить ", " перед первым элементом, но из лямбды его не поменять,
        // поэтому оборачиваем в массив из одного элемента — классический костыль :)
        boolean[] first = {true};
        inOrder(root, sb, first);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb, boolean[] first) {
        // симметричный обход даёт ключи по возрастанию — то что просят в задании
        if (node == null) return;
        inOrder(node.left, sb, first);
        if (!first[0]) sb.append(", ");
        sb.append(node.key).append('=').append(node.value);
        first[0] = false;
        inOrder(node.right, sb, first);
    }

    // ====== остальные методы SortedMap — не обязательны, кидаем исключение ======

    @Override
    public Comparator<? super Integer> comparator() {
        return null; // наша мапа использует natural ordering, так что компаратора нет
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
}