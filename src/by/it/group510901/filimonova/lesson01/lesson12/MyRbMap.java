package by.it.group510901.filimonova.lesson01.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

// Сортированный словарь на основе красно-чёрного дерева.
// Используется вариант "левостороннее красно-чёрное дерево" (LLRB, Седжвик):
//  1) каждый узел красный или чёрный, корень чёрный;
//  2) красной может быть только ЛЕВАЯ связь (красный узел - всегда левый ребёнок);
//  3) у узла не бывает двух красных связей подряд;
//  4) на любом пути от корня до null одинаковое число чёрных узлов.
public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    // Узел дерева
    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        boolean color; // цвет связи от родителя к этому узлу

        Node(Integer key, String value, boolean color) {
            this.key = key;
            this.value = value;
            this.color = color;
        }
    }

    private Node root;
    private int size;

    /////////////////////////////////////////////////////////////////////////
    //////           Вспомогательные методы красно-чёрного дерева      ///////
    /////////////////////////////////////////////////////////////////////////

    // null считается чёрным узлом
    private boolean isRed(Node node) {
        if (node == null) {
            return false;
        }
        return node.color == RED;
    }

    // Левый поворот: правая красная связь становится левой
    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = h.color; // x занимает место h и получает его цвет
        h.color = RED;     // h теперь висит на красной связи слева от x
        return x;
    }

    // Правый поворот: левая красная связь становится правой
    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = h.color;
        h.color = RED;
        return x;
    }

    // Перекраска: узел и оба его ребёнка меняют цвет на противоположный.
    // При вставке: два красных ребёнка -> они чёрные, а узел красный
    // (это как "разделение" узла 2-3-дерева и подъём ключа наверх).
    private void flipColors(Node h) {
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }

    // Исправление нарушений правил на обратном пути рекурсии
    private Node fixUp(Node h) {
        if (isRed(h.right) && !isRed(h.left)) {
            h = rotateLeft(h);   // красная связь справа - переносим влево
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            h = rotateRight(h);  // две красные связи подряд слева - поворот вправо
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);       // оба ребёнка красные - перекрашиваем
        }
        return h;
    }

    // Подготовка к спуску влево при удалении делаем h.left или h.left.left красным,
    // чтобы удаление не выдернуло чёрный узел и не нарушило правило 4
    private Node moveRedLeft(Node h) {
        flipColors(h);                 // берем красный у родителя
        if (isRed(h.right.left)) {     // у правого брата есть красный ребёнок -
            h.right = rotateRight(h.right); // берём узел у брата
            h = rotateLeft(h);
            flipColors(h);
        }
        return h;
    }

    // Подготовка к спуску вправо при удалении (зеркально moveRedLeft)
    private Node moveRedRight(Node h) {
        flipColors(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flipColors(h);
        }
        return h;
    }

    // Поиск узла обычным спуском по дереву
    private Node findNode(Integer key) {
        Node current = root;
        while (current != null) {
            int cmp = key.compareTo(current.key);
            if (cmp == 0) {
                return current;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    // Рекурсивная вставка НОВОГО ключа
    private Node insert(Node h, Integer key, String value) {
        if (h == null) {
            return new Node(key, value, RED); // новый узел всегда красный
        }
        if (key.compareTo(h.key) < 0) {
            h.left = insert(h.left, key, value);
        } else {
            h.right = insert(h.right, key, value);
        }
        return fixUp(h); // чиним правила снизу вверх
    }

    // Удалить минимальный узел поддерева
    private Node deleteMin(Node h) {
        if (h.left == null) {
            return null; // h - минимальный; в LLRB у него нет и правого ребёнка
        }
        if (!isRed(h.left) && !isRed(h.left.left)) {
            h = moveRedLeft(h);
        }
        h.left = deleteMin(h.left);
        return fixUp(h);
    }

    // Узел с минимальным ключом в поддереве
    private Node minNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    // Рекурсивное удаление ключа (что ключ есть, проверено заранее).
    // Идея: при спуске следим, чтобы текущий узел был красным или имел красного
    // ребёнка - тогда удалённый внизу узел не нарушит правило 4.
    private Node delete(Node h, Integer key) {
        if (key.compareTo(h.key) < 0) {
            if (!isRed(h.left) && !isRed(h.left.left)) {
                h = moveRedLeft(h);
            }
            h.left = delete(h.left, key);
        } else {
            if (isRed(h.left)) {
                h = rotateRight(h); // переносим красноту вправо, куда, возможно, пойдём
            }
            if (key.compareTo(h.key) == 0 && h.right == null) {
                return null;        // удаляемый узел - лист (без правого ребёнка)
            }
            if (!isRed(h.right) && !isRed(h.right.left)) {
                h = moveRedRight(h);
            }
            if (key.compareTo(h.key) == 0) {
                // Узел с двумя детьми: заменяем его минимальным из правого поддерева
                Node min = minNode(h.right);
                h.key = min.key;
                h.value = min.value;
                h.right = deleteMin(h.right);
            } else {
                h.right = delete(h.right, key);
            }
        }
        return fixUp(h);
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

    // Скопировать в result все пары с ключом < toKey
    private void fillHead(Node node, Integer toKey, MyRbMap result) {
        if (node == null) {
            return;
        }
        fillHead(node.left, toKey, result);       // слева ключи ещё меньше - смотрим всегда
        if (node.key.compareTo(toKey) < 0) {
            result.put(node.key, node.value);
            fillHead(node.right, toKey, result);  // справа может быть что-то < toKey
        }
        // если node.key >= toKey, то всё правое поддерево тоже >= toKey - пропускаем
    }

    // Скопировать в result все пары с ключом >= fromKey
    private void fillTail(Node node, Integer fromKey, MyRbMap result) {
        if (node == null) {
            return;
        }
        if (node.key.compareTo(fromKey) >= 0) {
            fillTail(node.left, fromKey, result); // слева могут быть ключи >= fromKey
            result.put(node.key, node.value);
        }
        fillTail(node.right, fromKey, result);    // справа ключи больше - смотрим всегда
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
        Node found = findNode(key);
        if (found != null) {
            String old = found.value;
            found.value = value;
            return old;
        }
        root = insert(root, key, value);
        root.color = BLACK; // корень всегда чёрный
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node found = findNode((Integer) key);
        if (found == null) {
            return null;
        }
        String old = found.value;
        // Если оба ребёнка корня чёрные, временно красим корень в красный,
        // чтобы при спуске было откуда "одалживать" красноту
        if (!isRed(root.left) && !isRed(root.right)) {
            root.color = RED;
        }
        root = delete(root, (Integer) key);
        if (root != null) {
            root.color = BLACK;
        }
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node found = findNode((Integer) key);
        if (found == null) {
            return null;
        }
        return found.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode((Integer) key) != null;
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

    // Новый словарь с ключами строго меньше toKey (копия, а не "окно" как в TreeMap)
    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        fillHead(root, toKey, result);
        return result;
    }

    // Новый словарь с ключами больше или равными fromKey
    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        fillTail(root, fromKey, result);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException(); // как в TreeMap
        }
        return minNode(root).key; // самый левый узел
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node current = root;
        while (current.right != null) { // самый правый узел
            current = current.right;
        }
        return current.key;
    }

    // null означает "естественный порядок ключей" (Integer.compareTo)
    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////  Остальные методы интерфейса SortedMap (не требуются по заданию) //////
    /////////////////////////////////////////////////////////////////////////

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
