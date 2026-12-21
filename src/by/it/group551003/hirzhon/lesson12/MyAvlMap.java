package by.it.group551003.hirzhon.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static final class AvlNode {
        Integer key;
        String val;
        int height;
        AvlNode left;
        AvlNode right;

        AvlNode(Integer key, String val) {
            this.key = key;
            this.val = val;
            this.height = 1;
        }
    }

    private AvlNode root;
    private int count;

    private int nodeHeight(AvlNode n) {
        return n == null ? 0 : n.height;
    }

    private void refreshHeight(AvlNode n) {
        n.height = 1 + Math.max(nodeHeight(n.left), nodeHeight(n.right));
    }

    private int balanceFactor(AvlNode n) {
        return n == null ? 0 : nodeHeight(n.left) - nodeHeight(n.right);
    }

    private AvlNode rotateRight(AvlNode pivot) {
        AvlNode newRoot = pivot.left;
        pivot.left = newRoot.right;
        newRoot.right = pivot;
        refreshHeight(pivot);
        refreshHeight(newRoot);
        return newRoot;
    }

    private AvlNode rotateLeft(AvlNode pivot) {
        AvlNode newRoot = pivot.right;
        pivot.right = newRoot.left;
        newRoot.left = pivot;
        refreshHeight(pivot);
        refreshHeight(newRoot);
        return newRoot;
    }

    private AvlNode rebalance(AvlNode n) {
        refreshHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) {
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
        return n;
    }

    private AvlNode insertNode(AvlNode cur, Integer key, String val, String[] oldHolder) {
        if (cur == null) {
            count++;
            return new AvlNode(key, val);
        }
        int cmp = key.compareTo(cur.key);
        if (cmp < 0) {
            cur.left = insertNode(cur.left, key, val, oldHolder);
        } else if (cmp > 0) {
            cur.right = insertNode(cur.right, key, val, oldHolder);
        } else {
            oldHolder[0] = cur.val;
            cur.val = val;
            return cur;
        }
        return rebalance(cur);
    }

    private AvlNode minNode(AvlNode cur) {
        while (cur.left != null) {
            cur = cur.left;
        }
        return cur;
    }

    private AvlNode detachMin(AvlNode cur) {
        if (cur.left == null) return cur.right;
        cur.left = detachMin(cur.left);
        return rebalance(cur);
    }

    private AvlNode deleteNode(AvlNode cur, Integer key, String[] removedHolder) {
        if (cur == null) return null;
        int cmp = key.compareTo(cur.key);
        if (cmp < 0) {
            cur.left = deleteNode(cur.left, key, removedHolder);
        } else if (cmp > 0) {
            cur.right = deleteNode(cur.right, key, removedHolder);
        } else {
            removedHolder[0] = cur.val;
            count--;
            if (cur.left == null) return cur.right;
            if (cur.right == null) return cur.left;
            AvlNode succ = minNode(cur.right);
            succ.right = detachMin(cur.right);
            succ.left = cur.left;
            return rebalance(succ);
        }
        return rebalance(cur);
    }

    private AvlNode findNode(Integer key) {
        AvlNode cur = root;
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                return cur;
            }
        }
        return null;
    }

    private void appendInOrder(AvlNode n, StringBuilder sb) {
        if (n == null) return;
        appendInOrder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append('=').append(n.val);
        appendInOrder(n.right, sb);
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Обязательные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public String toString() {
        if (count == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        appendInOrder(root, sb);
        return sb.append('}').toString();
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        String[] oldHolder = new String[1];
        root = insertNode(root, key, value, oldHolder);
        return oldHolder[0];
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        String[] removedHolder = new String[1];
        root = deleteNode(root, (Integer) key, removedHolder);
        return removedHolder[0];
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        AvlNode found = findNode((Integer) key);
        return found == null ? null : found.val;
    }

    @Override
    public boolean containsKey(Object key) {
        return (key instanceof Integer) && findNode((Integer) key) != null;
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public void clear() {
        root = null;
        count = 0;
    }

    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public boolean containsValue(Object value) {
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
