package by.it.group510901.kushnerevich.lesson12;
import java.util.Map;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        int height;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1; // новый лист всегда высоты 1, а не 0
        }
    }

    private Node root;
    private int size;

    private int height(Node n) {
        // если узла нет, высота 0
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        // высота узла = 1 (он сам) + максимум из высот детей
        int hl = height(n.left);
        int hr = height(n.right);
        n.height = (hl > hr ? hl : hr) + 1;
    }

    private int balanceFactor(Node n) {
        // положительный = перевес влево (левое поддерево выше), отрицательный = вправо
        return height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        // правый поворот: левый ребёнок x становится корнем поддерева, y уезжает вправо
        // t2 (бывший правый ребёнок x) перевешиваем налево к y
        // ключи t2 находятся между x.key и y.key.
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        // порядок обновления высот критичен: сначала нижний y, потом верхний x
        updateHeight(y);
        updateHeight(x);
        return x; // новый корень поддерева; вызывающий код присвоит его на место старого y
    }

    private Node rotateLeft(Node x) {
        // зеркально правому: правый ребёнок y становится корнем, x уезжает влево.
        // t2 (бывший левый ребёнок y) перевешиваем направо к x.
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        // сначала нижний x, потом верхний y
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        // пересчитываем высоту
        updateHeight(n);
        int bf = balanceFactor(n);

        if (bf > 1) {
            // перевес влево. Смотрим на левого ребёнка: если он перевешен вправо (bf < 0) — это зигзаг.
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left); // сначала малый левый поворот у ребёнка
            }
            return rotateRight(n); // потом большой правый у самого узла
        }
        if (bf < -1) {
            // зеркально: перевес вправо. Если правый ребёнок перевешен влево — это зигзаг.
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right); // сначала малый правый у ребёнка
            }
            return rotateLeft(n); // потом большой левый у узла
        }
        return n;
    }

    private Node minNode(Node n) {
        // самый левый узел = минимальный ключ. Нужен при удалении узла с двумя детьми:
        // у минимума в правом поддереве точно нет левого ребёнка, поэтому его удаление сведётся к простому случаю.
        while (n.left != null) n = n.left;
        return n;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value); // дошли до пустого места

        if (key < node.key) {
            // результат рекурсии присваиваем обратно, потому что после поворотов корень поддерева мог измениться
            node.left = insert(node.left, key, value);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value);
        } else {
            // ключ уже есть — просто меняем значение и не трогаем структуру.
              node.value = value;
            return node;
        }
        return balance(node);
    }

    private Node removeNode(Node node, int key) {
        if (node == null) return null; // ключа нет — ничего не делаем

        if (key < node.key) {
            node.left = removeNode(node.left, key);
        } else if (key > node.key) {
            node.right = removeNode(node.right, key);
        } else {
            // нашли узел, который надо удалить
            if (node.left == null || node.right == null) {
                // случай 0 или 1 ребёнка: просто возвращаем существующего ребёнка (или null).
                // Узел как бы выпадает из дерева, ссылка у родителя перезапишется возвращённым значением.
                return node.left != null ? node.left : node.right;
            } else {
                // случай двух детей: нельзя просто удалить, поэтому ищем минимум в правом поддереве
                // и копируем его key/value в текущий узел (сам узел остаётся на месте, меняется только содержимое).
                Node min = minNode(node.right);
                node.key = min.key;
                node.value = min.value;
                // а теперь удаляем этот минимум из правого поддерева. У него точно нет левого ребёнка,
                // поэтому удаление сведётся к простому случаю
                node.right = removeNode(node.right, min.key);
            }
        }
        return balance(node);
    }

    private Node find(int key) {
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
        // флаг first нужен, чтобы не поставить ", " перед первым элементом
        // примитив boolean не поменять, поэтому оборачиваем в массив из одного элемента
        boolean[] first = {true};
        inOrder(root, sb, first);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb, boolean[] first) {
        // симметричный обход (лево → корень → право) даёт ключи по возрастанию
        if (node == null) return;
        inOrder(node.left, sb, first);
        if (!first[0]) sb.append(", ");
        sb.append(node.key).append('=').append(node.value);
        first[0] = false;
        inOrder(node.right, sb, first);
    }

    @Override
    public String put(Integer key, String value) {
        // сначала проверяем, есть ли уже такой ключ. Это нужно, потому что insert при совпадении ключа
        // просто перезаписывает value
        Node existing = find(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        root = insert(root, key, value);
        size++;
        return null; // ключа не было —  возвращаем null
    }

    @Override
    public String remove(Object key) {
        // проверяем тип
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node existing = find(k);
        if (existing == null) return null; // такого ключа нет — по контракту возвращаем null
        String old = existing.value; // запоминаем значение до удаления
        root = removeNode(root, k);
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null; // защита от null и чужого типа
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
        return size;
    }

    @Override
    public void clear() {
        // всю память сборщику мусора — обнуляем корень и счётчик
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    // остальные методы интерфейса не обязательны по заданию, кидаем исключение —
    // чтобы если вдруг кто-то вызовет, сразу понял, что не реализовано
    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}