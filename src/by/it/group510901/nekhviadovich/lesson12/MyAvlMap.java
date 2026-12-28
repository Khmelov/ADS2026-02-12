package by.it.group510901.nekhviadovich.lesson12;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private int size = 0;
    private Node root;

    private static class Node {
        int key;
        String value;
        Node left;
        Node right;
        int height;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    // --- Вспомогательные методы для балансировки АВЛ-дерева ---

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(Node node) {
        if (node != null) {
            int leftH = height(node.left);
            int rightH = height(node.right);
            node.height = (leftH > rightH ? leftH : rightH) + 1;
        }
    }

    private int getBalance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    // Правый поворот (малое правое вращение)
    private Node rotateRight(Node y) {
        Node x = y.left; // x ребенок
        Node T2 = x.right;

        x.right = y;
        y.left = T2;

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    // Левый поворот (малое левое вращение)
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        y.left = x;
        x.right = T2;

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    // Балансировка узла после вставки или удаления
    private Node balance(Node node) {
        if (node == null) {
            return null;
        }

        updateHeight(node);
        int balanceFactor = getBalance(node);

        // Левое поддерево перевешивает
        if (balanceFactor > 1) {
            // Случай Left-Right (большой правый поворот)
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            // Случай Left-Left (малый правый поворот)
            return rotateRight(node);
        }

        // Правое поддерево перевешивает
        if (balanceFactor < -1) {
            // Случай Right-Left (большой левый поворот)
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            // Случай Right-Right (малый левый поворот)
            return rotateLeft(node);
        }

        return node;
    }



    @Override
    public String toString() {
        if (isEmpty()) {
            return "{}";
        }
        String content = inOrderToString(root);

        return "{" + content.substring(0, content.length() - 2) + "}";
    }

    // Симметричный обход (In-Order): Лево -> Корень -> Право (дает сортировку по возрастанию)
    private String inOrderToString(Node node) {
        if (node == null) {
            return "";
        }
        String result = "";
        result += inOrderToString(node.left);
        result += node.key + "=" + node.value + ", ";
        result += inOrderToString(node.right);
        return result;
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
        if (!(key instanceof Integer)) {
            return false;
        }
        return findNode(root, (Integer) key) != null;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode(root, (Integer) key);
        return node == null ? null : node.value;
    }

    private Node findNode(Node node, int key) {
        while (node != null) {
            if (key < node.key) {
                node = node.left;
            } else if (key > node.key) {
                node = node.right;
            } else {
                return node;
            }
        }
        return null;
    }

    // переменная для сохранения старого значения при put/remove
    private String oldValueTemp;

    @Override
    public String put(Integer key, String value) {
        if (key == null) {
            throw new NullPointerException("Null keys are not supported");
        }
        oldValueTemp = null;
        root = insertNode(root, key, value);
        return oldValueTemp;
    }

    private Node insertNode(Node node, int key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }

        if (key < node.key) {
            node.left = insertNode(node.left, key, value);
        } else if (key > node.key) {
            node.right = insertNode(node.right, key, value);
        } else {
            // Ключ уже существует — обновляем значение, size не меняем
            oldValueTemp = node.value;
            node.value = value;
            return node;
        }

        return balance(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        oldValueTemp = null;
        root = deleteNode(root, (Integer) key);
        return oldValueTemp;
    }

    private Node deleteNode(Node node, int key) {
        if (node == null) {
            return null;
        }

        if (key < node.key) {
            node.left = deleteNode(node.left, key);
        } else if (key > node.key) {
            node.right = deleteNode(node.right, key);
        } else {
            // узел найден
            oldValueTemp = node.value;
            size--;

            // у узла 0 или 1 потомок
            if (node.left == null || node.right == null) {
                return (node.left != null) ? node.left : node.right;
            }

            // у узла 2 потомка
            // ищем минимальный узел в правом поддереве
            Node minRight = findMin(node.right);
            node.key = minRight.key;
            node.value = minRight.value;

            // Удаляем дубликат из правого поддерева (временно компенсируем size)
            size++;
            String savedOldValue = oldValueTemp;
            node.right = deleteNode(node.right, minRight.key);
            oldValueTemp = savedOldValue;
        }

        return balance(node);
    }

    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    // --- Необязательные методы (заглушки по условию) ---

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
    }

    @Override
    public boolean containsValue(Object value) {
        return false;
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
}
