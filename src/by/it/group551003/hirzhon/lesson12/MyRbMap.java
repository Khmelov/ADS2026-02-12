package by.it.group551003.hirzhon.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private static final class RbNode {
        Integer key;
        String val;
        RbNode left;
        RbNode right;
        RbNode parent;
        boolean color;

        RbNode(Integer key, String val, RbNode parent) {
            this.key = key;
            this.val = val;
            this.parent = parent;
            this.color = RED;
        }
    }

    private RbNode root;
    private int count;

    private static boolean colorOf(RbNode n) {
        return n != null && n.color;
    }

    private static void setColor(RbNode n, boolean c) {
        if (n != null) n.color = c;
    }

    private void rotateLeft(RbNode x) {
        if (x == null || x.right == null) return;
        RbNode y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(RbNode y) {
        if (y == null || y.left == null) return;
        RbNode x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void fixInsert(RbNode z) {
        while (z != root && colorOf(z.parent) == RED) {
            RbNode p = z.parent;
            RbNode gp = p.parent;
            if (p == gp.left) {
                RbNode uncle = gp.right;
                if (colorOf(uncle) == RED) {
                    setColor(p, BLACK);
                    setColor(uncle, BLACK);
                    setColor(gp, RED);
                    z = gp;
                } else {
                    if (z == p.right) {
                        z = p;
                        rotateLeft(z);
                        p = z.parent;
                        gp = p.parent;
                    }
                    setColor(p, BLACK);
                    setColor(gp, RED);
                    rotateRight(gp);
                }
            } else {
                RbNode uncle = gp.left;
                if (colorOf(uncle) == RED) {
                    setColor(p, BLACK);
                    setColor(uncle, BLACK);
                    setColor(gp, RED);
                    z = gp;
                } else {
                    if (z == p.left) {
                        z = p;
                        rotateRight(z);
                        p = z.parent;
                        gp = p.parent;
                    }
                    setColor(p, BLACK);
                    setColor(gp, RED);
                    rotateLeft(gp);
                }
            }
        }
        setColor(root, BLACK);
    }

    private void fixDelete(RbNode x, RbNode parent) {
        while (x != root && colorOf(x) == BLACK) {
            if (x == parent.left) {
                RbNode sib = parent.right;
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parent, RED);
                    rotateLeft(parent);
                    sib = parent.right;
                }
                if (sib == null) {
                    x = parent;
                    parent = x.parent;
                } else if (colorOf(sib.left) == BLACK && colorOf(sib.right) == BLACK) {
                    setColor(sib, RED);
                    x = parent;
                    parent = x.parent;
                } else {
                    if (colorOf(sib.right) == BLACK) {
                        setColor(sib.left, BLACK);
                        setColor(sib, RED);
                        rotateRight(sib);
                        sib = parent.right;
                    }
                    setColor(sib, colorOf(parent));
                    setColor(parent, BLACK);
                    setColor(sib.right, BLACK);
                    rotateLeft(parent);
                    x = root;
                }
            } else {
                RbNode sib = parent.left;
                if (colorOf(sib) == RED) {
                    setColor(sib, BLACK);
                    setColor(parent, RED);
                    rotateRight(parent);
                    sib = parent.left;
                }
                if (sib == null) {
                    x = parent;
                    parent = x.parent;
                } else if (colorOf(sib.left) == BLACK && colorOf(sib.right) == BLACK) {
                    setColor(sib, RED);
                    x = parent;
                    parent = x.parent;
                } else {
                    if (colorOf(sib.left) == BLACK) {
                        setColor(sib.right, BLACK);
                        setColor(sib, RED);
                        rotateLeft(sib);
                        sib = parent.left;
                    }
                    setColor(sib, colorOf(parent));
                    setColor(parent, BLACK);
                    setColor(sib.left, BLACK);
                    rotateRight(parent);
                    x = root;
                }
            }
        }
        setColor(x, BLACK);
    }

    private RbNode findNode(Integer key) {
        RbNode cur = root;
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

    private RbNode leftmost(RbNode n) {
        while (n != null && n.left != null) {
            n = n.left;
        }
        return n;
    }

    private RbNode rightmost(RbNode n) {
        while (n != null && n.right != null) {
            n = n.right;
        }
        return n;
    }

    private void appendInOrder(RbNode n, StringBuilder sb) {
        if (n == null) return;
        appendInOrder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append('=').append(n.val);
        appendInOrder(n.right, sb);
    }

    private boolean hasValue(RbNode n, Object target) {
        if (n == null) return false;
        if (Objects.equals(n.val, target)) return true;
        return hasValue(n.left, target) || hasValue(n.right, target);
    }

    private void collectHead(RbNode n, Integer limit, MyRbMap out) {
        if (n == null) return;
        if (n.key.compareTo(limit) < 0) {
            collectHead(n.left, limit, out);
            out.put(n.key, n.val);
            collectHead(n.right, limit, out);
        } else {
            collectHead(n.left, limit, out);
        }
    }

    private void collectTail(RbNode n, Integer bound, MyRbMap out) {
        if (n == null) return;
        if (n.key.compareTo(bound) >= 0) {
            collectTail(n.left, bound, out);
            out.put(n.key, n.val);
            collectTail(n.right, bound, out);
        } else {
            collectTail(n.right, bound, out);
        }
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
        if (root == null) {
            root = new RbNode(key, value, null);
            root.color = BLACK;
            count = 1;
            return null;
        }
        RbNode cur = root;
        RbNode parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                String old = cur.val;
                cur.val = value;
                return old;
            }
        }
        RbNode added = new RbNode(key, value, parent);
        if (cmp < 0) {
            parent.left = added;
        } else {
            parent.right = added;
        }
        count++;
        fixInsert(added);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        RbNode target = findNode((Integer) key);
        if (target == null) return null;
        String removedVal = target.val;
        count--;

        if (target.left != null && target.right != null) {
            RbNode succ = leftmost(target.right);
            target.key = succ.key;
            target.val = succ.val;
            target = succ;
        }

        RbNode child = (target.left != null) ? target.left : target.right;
        RbNode parent = target.parent;
        boolean removedColor = target.color;

        if (child != null) child.parent = parent;
        if (parent == null) {
            root = child;
        } else if (target == parent.left) {
            parent.left = child;
        } else {
            parent.right = child;
        }

        if (removedColor == BLACK) {
            if (child != null) {
                fixDelete(child, child.parent);
            } else if (parent != null) {
                fixDelete(null, parent);
            }
        }
        return removedVal;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        RbNode found = findNode((Integer) key);
        return found == null ? null : found.val;
    }

    @Override
    public boolean containsKey(Object key) {
        return (key instanceof Integer) && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return hasValue(root, value);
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

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectHead(root, toKey, result);
        return result;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectTail(root, fromKey, result);
        return result;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        return leftmost(root).key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        return rightmost(root).key;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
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
