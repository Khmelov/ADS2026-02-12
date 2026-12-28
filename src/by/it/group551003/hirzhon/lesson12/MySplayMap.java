package by.it.group551003.hirzhon.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static final class SplayNode {
        Integer key;
        String val;
        SplayNode left;
        SplayNode right;
        SplayNode parent;

        SplayNode(Integer key, String val, SplayNode parent) {
            this.key = key;
            this.val = val;
            this.parent = parent;
        }
    }

    private SplayNode root;
    private int count;

    private void rotateLeft(SplayNode x) {
        SplayNode y = x.right;
        if (y == null) return;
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

    private void rotateRight(SplayNode y) {
        SplayNode x = y.left;
        if (x == null) return;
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

    private void splay(SplayNode x) {
        if (x == null) return;
        while (x.parent != null) {
            SplayNode p = x.parent;
            SplayNode g = p.parent;
            if (g == null) {
                if (x == p.left) {
                    rotateRight(p);
                } else {
                    rotateLeft(p);
                }
            } else if (x == p.left && p == g.left) {
                rotateRight(g);
                rotateRight(p);
            } else if (x == p.right && p == g.right) {
                rotateLeft(g);
                rotateLeft(p);
            } else if (x == p.right && p == g.left) {
                rotateLeft(p);
                rotateRight(g);
            } else {
                rotateRight(p);
                rotateLeft(g);
            }
        }
        root = x;
    }

    private SplayNode searchAndSplay(Integer key) {
        SplayNode cur = root;
        SplayNode last = null;
        while (cur != null) {
            last = cur;
            int cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                splay(cur);
                return cur;
            }
        }
        if (last != null) splay(last);
        return null;
    }

    private SplayNode leftmost(SplayNode n) {
        while (n != null && n.left != null) {
            n = n.left;
        }
        return n;
    }

    private SplayNode rightmost(SplayNode n) {
        while (n != null && n.right != null) {
            n = n.right;
        }
        return n;
    }

    private void appendInOrder(SplayNode n, StringBuilder sb) {
        if (n == null) return;
        appendInOrder(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append('=').append(n.val);
        appendInOrder(n.right, sb);
    }

    private boolean findVal(SplayNode n, Object value) {
        if (n == null) return false;
        if (Objects.equals(n.val, value)) return true;
        return findVal(n.left, value) || findVal(n.right, value);
    }

    private void fillHead(SplayNode n, Integer toKey, boolean inclusive, MySplayMap dst) {
        if (n == null) return;
        int cmp = n.key.compareTo(toKey);
        if (cmp < 0 || (inclusive && cmp == 0)) {
            fillHead(n.left, toKey, inclusive, dst);
            dst.put(n.key, n.val);
            fillHead(n.right, toKey, inclusive, dst);
        } else {
            fillHead(n.left, toKey, inclusive, dst);
        }
    }

    private void fillTail(SplayNode n, Integer fromKey, boolean inclusive, MySplayMap dst) {
        if (n == null) return;
        int cmp = n.key.compareTo(fromKey);
        if (cmp > 0 || (inclusive && cmp == 0)) {
            fillTail(n.left, fromKey, inclusive, dst);
            dst.put(n.key, n.val);
            fillTail(n.right, fromKey, inclusive, dst);
        } else {
            fillTail(n.right, fromKey, inclusive, dst);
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
            root = new SplayNode(key, value, null);
            count = 1;
            return null;
        }
        SplayNode cur = root;
        SplayNode parent = null;
        int cmp = 0;
        while (cur != null) {
            parent = cur;
            cmp = key.compareTo(cur.key);
            if (cmp < 0) {
                cur = cur.left;
            } else if (cmp > 0) {
                cur = cur.right;
            } else {
                String prev = cur.val;
                cur.val = value;
                splay(cur);
                return prev;
            }
        }
        SplayNode added = new SplayNode(key, value, parent);
        if (cmp < 0) {
            parent.left = added;
        } else {
            parent.right = added;
        }
        count++;
        splay(added);
        return null;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        SplayNode target = searchAndSplay((Integer) key);
        if (target == null) return null;
        String removed = target.val;
        SplayNode leftSub = target.left;
        SplayNode rightSub = target.right;
        if (leftSub != null) leftSub.parent = null;
        if (rightSub != null) rightSub.parent = null;
        if (leftSub == null) {
            root = rightSub;
        } else {
            root = leftSub;
            SplayNode maxLeft = rightmost(leftSub);
            splay(maxLeft);
            root.right = rightSub;
            if (rightSub != null) rightSub.parent = root;
        }
        count--;
        return removed;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        SplayNode found = searchAndSplay((Integer) key);
        return found == null ? null : found.val;
    }

    @Override
    public boolean containsKey(Object key) {
        return (key instanceof Integer) && searchAndSplay((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        return findVal(root, value);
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
        return headMap(toKey, false);
    }

    @Override
    public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
        if (toKey == null) throw new NullPointerException();
        MySplayMap out = new MySplayMap();
        fillHead(root, toKey, inclusive, out);
        return out;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return tailMap(fromKey, true);
    }

    @Override
    public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
        if (fromKey == null) throw new NullPointerException();
        MySplayMap out = new MySplayMap();
        fillTail(root, fromKey, inclusive, out);
        return out;
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        SplayNode min = leftmost(root);
        splay(min);
        return min.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        SplayNode max = rightmost(root);
        splay(max);
        return max.key;
    }

    @Override
    public Integer lowerKey(Integer key) {
        if (key == null) throw new NullPointerException();
        SplayNode cur = root;
        SplayNode best = null;
        while (cur != null) {
            if (cur.key.compareTo(key) < 0) {
                best = cur;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        if (best != null) {
            splay(best);
            return best.key;
        }
        return null;
    }

    @Override
    public Integer floorKey(Integer key) {
        if (key == null) throw new NullPointerException();
        SplayNode cur = root;
        SplayNode best = null;
        while (cur != null) {
            int cmp = cur.key.compareTo(key);
            if (cmp <= 0) {
                best = cur;
                if (cmp == 0) break;
                cur = cur.right;
            } else {
                cur = cur.left;
            }
        }
        if (best != null) {
            splay(best);
            return best.key;
        }
        return null;
    }

    @Override
    public Integer ceilingKey(Integer key) {
        if (key == null) throw new NullPointerException();
        SplayNode cur = root;
        SplayNode best = null;
        while (cur != null) {
            int cmp = cur.key.compareTo(key);
            if (cmp >= 0) {
                best = cur;
                if (cmp == 0) break;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        if (best != null) {
            splay(best);
            return best.key;
        }
        return null;
    }

    @Override
    public Integer higherKey(Integer key) {
        if (key == null) throw new NullPointerException();
        SplayNode cur = root;
        SplayNode best = null;
        while (cur != null) {
            if (cur.key.compareTo(key) > 0) {
                best = cur;
                cur = cur.left;
            } else {
                cur = cur.right;
            }
        }
        if (best != null) {
            splay(best);
            return best.key;
        }
        return null;
    }

    /////////////////////////////////////////////////////////////////////////
    //////               Опциональные к реализации методы             ///////
    /////////////////////////////////////////////////////////////////////////

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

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
    public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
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
