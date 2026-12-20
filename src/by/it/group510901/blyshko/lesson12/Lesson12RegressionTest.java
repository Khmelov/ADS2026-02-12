package by.it.group510901.blyshko.lesson12;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Random;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class Lesson12RegressionTest {
    @Test
    public void randomOperationsPreserveTreeInvariants() throws Exception {
        checkRandom(new MyAvlMap());
        checkRandom(new MyRbMap());
        checkRandom(new MySplayMap());
    }

    private void checkRandom(Map<Integer, String> actual) throws Exception {
        TreeMap<Integer, String> expected = new TreeMap<>();
        Random random = new Random(51214);
        for (int i = 0; i < 6000; i++) {
            int key = random.nextInt(301) - 150;
            String value = random.nextInt(5) == 0 ? null : "v" + random.nextInt(20);
            switch (random.nextInt(6)) {
                case 0, 1 -> assertEquals(expected.put(key, value), actual.put(key, value));
                case 2 -> assertEquals(expected.remove(key), actual.remove(key));
                case 3 -> assertEquals(expected.get(key), actual.get(key));
                case 4 -> assertEquals(expected.containsKey(key), actual.containsKey(key));
                case 5 -> assertEquals(expected.containsValue(value), actual.containsValue(value));
            }
            if (actual instanceof NavigableMap<Integer, String> navigable) {
                assertEquals(expected.lowerKey(key), navigable.lowerKey(key));
                assertEquals(expected.floorKey(key), navigable.floorKey(key));
                assertEquals(expected.ceilingKey(key), navigable.ceilingKey(key));
                assertEquals(expected.higherKey(key), navigable.higherKey(key));
            }
            if (i % 31 == 0) {
                assertEquals(expected.size(), actual.size());
                assertEquals(expected.toString(), actual.toString());
                assertEquals(expected.hashCode(), actual.hashCode());
                assertTrue(actual.equals(expected));
                checkStructure(actual);
                if (actual instanceof SortedMap<Integer, String> sorted) {
                    assertEquals(expected.headMap(key).toString(), sorted.headMap(key).toString());
                    assertEquals(expected.tailMap(key).toString(), sorted.tailMap(key).toString());
                    if (!expected.isEmpty()) {
                        assertEquals(expected.firstKey(), sorted.firstKey());
                        assertEquals(expected.lastKey(), sorted.lastKey());
                    }
                }
            }
        }
        // Remove every remaining node, including roots and nodes with two children.
        while (!expected.isEmpty()) {
            int key = random.nextBoolean() ? expected.firstKey() : expected.lastKey();
            assertEquals(expected.remove(key), actual.remove(key));
            assertEquals(expected.toString(), actual.toString());
            checkStructure(actual);
        }
        actual.put(Integer.MIN_VALUE, null);
        actual.put(Integer.MAX_VALUE, "last");
        assertTrue(actual.containsKey(Integer.MIN_VALUE));
        assertEquals("{-2147483648=null, 2147483647=last}", actual.toString());
        actual.clear();
        assertTrue(actual.isEmpty());
        checkStructure(actual);
    }

    private Object field(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private void checkStructure(Map<Integer, String> map) throws Exception {
        Object root = field(map, "root");
        boolean avl = map instanceof MyAvlMap;
        boolean rb = map instanceof MyRbMap;
        if (rb && root != null) assertEquals(false, field(root, "red"));
        int[] count = {0};
        checkNode(root, null, Long.MIN_VALUE, Long.MAX_VALUE, avl, rb, count);
        assertEquals(map.size(), count[0]);
    }

    // Returns height for AVL/splay and black height for the red-black tree.
    private int checkNode(Object node, Object parent, long lower, long upper,
                          boolean avl, boolean rb, int[] count) throws Exception {
        if (node == null) return 0;
        count[0]++;
        int key = (Integer) field(node, "key");
        assertTrue(lower < key && key < upper);
        Object left = field(node, "left");
        Object right = field(node, "right");
        if (!avl && !rb) assertSame(parent, field(node, "parent"));
        int leftHeight = checkNode(left, node, lower, key, avl, rb, count);
        int rightHeight = checkNode(right, node, key, upper, avl, rb, count);
        if (avl) {
            assertTrue(Math.abs(leftHeight - rightHeight) <= 1);
            assertEquals(1 + Math.max(leftHeight, rightHeight), field(node, "height"));
        }
        if (rb) {
            assertEquals(leftHeight, rightHeight);
            boolean red = (Boolean) field(node, "red");
            if (red) {
                if (left != null) assertEquals(false, field(left, "red"));
                if (right != null) assertEquals(false, field(right, "red"));
            }
            return leftHeight + (red ? 0 : 1);
        }
        return 1 + Math.max(leftHeight, rightHeight);
    }

    @Test
    public void splayTraversesLongChainsWithoutStackOverflow() {
        MySplayMap map = new MySplayMap();
        int count = 20_000;
        for (int i = 0; i < count; i++) map.put(i, "v");
        assertEquals(count, map.size());
        assertTrue(map.toString().startsWith("{0=v, 1=v"));
        assertFalse(map.containsValue("missing"));
        assertEquals(count, map.tailMap(0).size());
        assertEquals(10_000, map.headMap(10_000).size());
        assertEquals("v", map.get(0));
        assertEquals("v", map.remove(count - 1));
        assertEquals(Integer.valueOf(count - 2), map.lastKey());
    }
}
