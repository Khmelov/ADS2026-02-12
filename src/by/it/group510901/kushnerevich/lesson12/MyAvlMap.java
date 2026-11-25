package by.it.group510901.kushnerevich.lesson12;
import java.util.Map;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        int height; // храним высоту поддерева прямо в узле, чтобы не пересчитывать каждый раз рекурсивно (иначе было бы о(n) на каждый вызов и всё превратилось бы в тыкву)
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // новый лист всегда высоты 1, а не 0, так удобнее считать (пустое дерево = 0)
        }
    }

    private Node root;
    private int size; // отдельно держим размер, чтобы size() был за о(1), а не обходить всё дерево

    private int height(Node n) {
        // нулл = высота 0, это важно чтобы формулы поворотов не падали на пустых поддеревьях
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        // пересчитываем высоту как 1 + максимум из высот детей, без Math.max чтобы не тащить лишнее (ну и в задании нельзя)
        int hl = height(n.left);
        int hr = height(n.right);
        n.height = (hl > hr ? hl : hr) + 1;
    }

    private int balanceFactor(Node n) {
        // положительный = перевес влево, отрицательный = вправо, |bf| > 1 значит пора крутить
        return height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        // классический правый поворот: x становится корнем, y уезжает вправо, а правое поддерево x (t2) перевешиваем налево к y
        // тут легко накосячить с порядком присваиваний, поэтому сначала сохраняем t2, потом двигаем
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y); // сначала y, потом x — потому что x теперь родитель и его высота зависит от уже обновлённого y
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        // зеркально правому, тут y из правого ребёнка становится корнем
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x); // снова сначала нижний узел, потом верхний
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        // главный метод, который вызывается после вставки/удаления на пути назад по рекурсии
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {
            // перевес влево, но надо ещё посмотреть на внука — если левое поддерево само перевешено вправо, это LR случай
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left); // сначала маленький левый поворот у ребёнка
            }
            return rotateRight(n); // потом большой правый у самого узла
        }
        if (bf < -1) {
            // зеркально: перевес вправо, и если правый ребёнок перевешен влево — это RL случай
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n; // всё ок, дерево сбалансировано, возвращаем как есть
    }

    private Node minNode(Node n) {
        // самый левый узел = минимальный ключ, нужен при удалении узла с двумя детьми
        while (n.left != null) n = n.left;
        return n;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value); // дошли до пустого места — вот тут и создаём узел

        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value);
        } else {
            // ключ уже есть — просто меняем значение и не трогаем структуру (иначе size поедет)
            node.value = value;
            return node;
        }
        // на обратном пути из рекурсии перебалансируем каждый узел, через который прошли
        return balance(node);
    }

    private Node removeNode(Node node, int key) {
        if (node == null) return null; // ключа нет, ничего не делаем

        if (key < node.key) {
            node.left = removeNode(node.left, key);
        } else if (key > node.key) {
            node.right = removeNode(node.right, key);
        } else {
            // нашли узел, который надо удалить
            if (node.left == null || node.right == null) {
                // случай 0 или 1 ребёнка — просто возвращаем существующего ребёнка (или null), узел как бы выпадает из дерева
                return node.left != null ? node.left : node.right;
            } else {
                // случай двух детей: нельзя просто так удалить, поэтому ищем минимум в правом поддереве
                // и копируем его key/value в текущий узел (сам узел остаётся на месте, меняется только содержимое)
                Node min = minNode(node.right);
                node.key = min.key;
                node.value = min.value;
                // а теперь удаляем этот минимум из правого поддерева — у него точно нет левого ребёнка, так что удаление сведётся к простому случаю
                node.right = removeNode(node.right, min.key);
            }
        }
        // снова балансируем на пути вверх, как и при вставке
        return balance(node);
    }

    private Node find(int key) {
        // обычный итеративный поиск по бст, без рекурсии — так чуть быстрее и не боится глубоких деревьев
        Node cur = root;
        while (cur != null) {
            if (key < cur.key) cur = cur.left;
            else if (key > cur.key) cur = cur.right;
            else return cur;
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        // флаг first нужен чтобы не поставить ", " перед первым элементом, но из лямбды его не поменять,
        // поэтому оборачиваем в массив из одного элемента — классический костыль на собеседованиях :)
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

    @Override
    public String put(Integer key, String value) {
        // сначала проверяем есть ли уже такой ключ — если да, надо вернуть СТАРОЕ значение,
        // а insert этого не умеет (он value перезапишет молча), поэтому ловим это тут
        Node existing = find(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        root = insert(root, key, value);
        size++;
        return null; // если ключа не было — по контракту Map возвращаем null
    }

    @Override
    public String remove(Object key) {
        // в интерфейсе key приходит как Object, поэтому аккуратно проверяем тип, иначе ClassCastException
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node existing = find(k);
        if (existing == null) return null; // такого ключа нет — по контракту возвращаем null
        String old = existing.value; // запоминаем значение ДО удаления, потому что removeNode его затрёт
        root = removeNode(root, k);
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null; // чтобы не упасть на null или чужом типе
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return find((Integer) key) != null;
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

    // остальные методы интерфейса не обязательны по заданию, кидаем исключение — чтобы если вдруг кто-то вызовет, сразу понял что не реализовано
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}