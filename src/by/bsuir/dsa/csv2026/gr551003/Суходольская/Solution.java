package by.bsuir.dsa.csv2026.gr551003.Суходольская;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.*;
import java.util.*;

public class Solution {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String s = reader.readLine();
        
        Deque<Character> stack = new ArrayDeque<>();
        Map<Character, Character> pairs = Map.of(
            ')', '(', 
            ']', '[', 
            '}', '{'
        );
        
        boolean valid = true;
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (stack.isEmpty() || stack.pop() != pairs.get(c)) {
                    valid = false;
                    break;
                }
            }
        }
        
        if (!stack.isEmpty()) {
            valid = false;
        }
        
        System.out.println(valid ? "YES" : "NO");
    }

    @Test(timeout = 5000)
    public void testValidNested() throws Exception {
        assertEquals("YES", run("{[()]}"));
    }

    @Test(timeout = 5000)
    public void testCrossedBrackets() throws Exception {
        assertEquals("NO", run("{[(])}"));
    }

    @Test(timeout = 5000)
    public void testConcatenation() throws Exception {
        assertEquals("YES", run("([]){}"));
    }

    @Test(timeout = 5000)
    public void testUnclosedOpening() throws Exception {
        assertEquals("NO", run("(("));
    }

    @Test(timeout = 5000)
    public void testClosingWithoutOpening() throws Exception {
        assertEquals("NO", run("))"));
    }

    @Test(timeout = 5000)
    public void testStartsWithClosing() throws Exception {
        assertEquals("NO", run(")()("));
    }

    @Test(timeout = 5000)
    public void testEmptyString() throws Exception {
        assertEquals("YES", run(""));
    }

    @Test(timeout = 5000)
    public void testSingleChar() throws Exception {
        assertEquals("NO", run("["));
    }

    @Test(timeout = 5000)
    public void testWrongPairType() throws Exception {
        assertEquals("NO", run("(]"));
    }

    @Test(timeout = 5000)
    public void testDeepNesting() throws Exception {
        assertEquals("YES", run("({[()]})"));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }
}