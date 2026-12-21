package by.bsuir.dsa.csv2026.gr551004.Зубко;

import java.io.*;
import java.util.ArrayDeque;
import java.util.StringTokenizer;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    static class Node {
        final Node parent;
        final Node[] child = new Node[26];
        final State plain = new State(this, null);
        int answer = -1;

        Node(Node parent) {
            this.parent = parent;
        }

        Node insert(String word) {
            Node v = this;
            for (int i = 0; i < word.length(); i++) {
                int c = word.charAt(i) - 'a';
                if (v.child[c] == null) v.child[c] = new Node(v);
                v = v.child[c];
            }
            return v;
        }
    }

    static class State {
        final Node screen;
        State tab;
        int distance = -1;

        State(Node screen, State tab) {
            this.screen = screen;
            this.tab = tab;
        }
    }

    static void visit(ArrayDeque<State> queue, State s, int distance) {
        if (s != null && s.distance == -1) {
            s.distance = distance;
            queue.addLast(s);
        }
    }

    static void bfs(Node root) {
        ArrayDeque<State> queue = new ArrayDeque<>();
        visit(queue, root.plain, 0);
        while (!queue.isEmpty()) {
            State s = queue.removeFirst();
            Node v = s.screen;
            int next = s.distance + 1;

            // У одинакового текста могут быть разные продолжения по Tab.
            visit(queue, s.tab, next);
            if (v.answer != -1) continue;
            v.answer = s.distance;

            // Для буквы и Backspace достаточно первого посещения.
            if (v.parent != null) visit(queue, v.parent.plain, next);
            for (Node u : v.child) {
                if (u != null) visit(queue, u.plain, next);
            }
        }
    }

    static String solve(String line) {
        StringTokenizer st = new StringTokenizer(line);
        int n = Integer.parseInt(st.nextToken());
        int q = Integer.parseInt(st.nextToken());
        Node root = new Node(null);
        Node[] history = new Node[n];
        for (int i = 0; i < n; i++) history[i] = root.insert(st.nextToken());

        // Идём с конца истории и добавляем команду в начало каждого списка.
        for (int i = n - 1; i >= 0; i--) {
            Node command = history[i];
            for (Node v = command; v != null; v = v.parent) {
                v.plain.tab = new State(command, v.plain.tab);
            }
        }

        Node[] queries = new Node[q];
        for (int i = 0; i < q; i++) queries[i] = root.insert(st.nextToken());
        bfs(root);
        StringBuilder out = new StringBuilder();
        for (Node query : queries) {
            if (out.length() > 0) out.append(' ');
            out.append(query.answer);
        }
        return out.toString();
    }

    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        System.out.print(solve(in.readLine()));
    }

    private String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes("UTF-8")));
            System.setOut(new PrintStream(out, true, "UTF-8"));
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8");
    }

    @Test(timeout = 5000)
    public void sample() throws IOException {
        assertEquals("4 2 3 3 4", run("6 5 gradlew git grep graph gradlebuild gradletest gradlebuild gradle grep gradlex gradletest"));
    }

    @Test(timeout = 5000)
    public void oneLetter() throws IOException {
        assertEquals("1", run("1 1 a a"));
    }

    @Test(timeout = 5000)
    public void repeatedQueries() throws IOException {
        assertEquals("4 2 4 1 2 1", run("1 6 notebook note notebooks book notebook no notebook"));
    }

    @Test(timeout = 5000)
    public void savedPrefix() throws IOException {
        assertEquals("1 3 3 2 2 3", run("5 6 git push pull github gitlab git github gitlab gith gitx pull"));
    }

    @Test(timeout = 5000)
    public void sharedPrefix() throws IOException {
        assertEquals("2 3 1 4 4 4", run("5 6 matrix maple map marker math ma map matrix marker math maps"));
    }

    @Test(timeout = 5000)
    public void backspace() throws IOException {
        assertEquals("1 2 3 3 2 1 2", run("4 7 aaaaaa aaaaa aaa a a aa aaa aaaa aaaaa aaaaaa aaaaaaa"));
    }

    @Test(timeout = 5000)
    public void missingMatches() throws IOException {
        assertEquals("3 3 1 2 3 4", run("3 6 send sort save zip abc s se sender saved"));
    }

    @Test(timeout = 5000)
    public void twoCycles() throws IOException {
        assertEquals("2 3 4 4 5", run("7 5 buildx help clean compile check buildtests buildtestreport build buildtests buildtest buildtestreport buildtestreports"));
    }

    @Test(timeout = 5000)
    public void historyOrder() throws IOException {
        assertEquals("3 3 2 2 1 4", run("7 6 zero zebra zen zest zoom zone zoo zoo zoom zebra ze zero zone"));
    }

    @Test(timeout = 5000)
    public void nestedCommands() throws IOException {
        assertEquals("6 5 4 3 2 1 7", run("6 7 a ab abc abcd abcde abcdef abcdef abcde abcd abc ab a abcdefg"));
    }
}