package by.bsuir.dsa.csv2026.gr551002.Ляшкевич;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.Arrays;
import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in), 1 << 16);
        int k = Integer.parseInt(br.readLine().trim());
        String[] patterns = new String[k];
        for (int i = 0; i < k; i++) {
            patterns[i] = br.readLine().trim();
        }
        String text = br.readLine().trim();

        int[] result = new AhoCorasick(patterns).scan(text);

        System.out.println(result[0]);
        System.out.println(result[1]);
    }

    private static final class AhoCorasick {
        private static final int SIGMA = 26;

        private final int[] next;
        private final int[] link;
        private final int[] longest;
        private final int[] order;
        private final boolean[] terminal;
        private int states = 1;

        AhoCorasick(String[] patterns) {
            int maxStates = 1;
            for (String p : patterns) {
                maxStates += p.length();
            }
            next = new int[maxStates * SIGMA];
            link = new int[maxStates];
            longest = new int[maxStates];
            order = new int[maxStates];
            terminal = new boolean[maxStates];

            int[] depth = new int[maxStates];
            for (String p : patterns) {
                add(p, depth);
            }
            build(depth);
        }

        private void add(String p, int[] depth) {
            int v = 0;
            for (int i = 0; i < p.length(); i++) {
                int c = p.charAt(i) - 'a';
                if (next[v * SIGMA + c] == 0) {
                    next[v * SIGMA + c] = states;
                    depth[states] = depth[v] + 1;
                    states++;
                }
                v = next[v * SIGMA + c];
            }
            terminal[v] = true;
        }

        private void build(int[] depth) {
            int head = 0;
            int tail = 1;
            while (head < tail) {
                int v = order[head++];
                if (v != 0) {
                    longest[v] = terminal[v] ? depth[v] : longest[link[v]];
                }
                for (int c = 0; c < SIGMA; c++) {
                    int u = next[v * SIGMA + c];
                    int fallback = (v == 0) ? 0 : next[link[v] * SIGMA + c];
                    if (u != 0) {
                        link[u] = fallback;
                        order[tail++] = u;
                    } else {
                        next[v * SIGMA + c] = fallback;
                    }
                }
            }
        }

        int[] scan(String text) {
            int n = text.length();
            boolean[] visited = new boolean[states];
            int[] minStart = new int[n + 1];
            Arrays.fill(minStart, Integer.MAX_VALUE);
            int v = 0;
            for (int i = 1; i <= n; i++) {
                v = next[v * SIGMA + (text.charAt(i - 1) - 'a')];
                visited[v] = true;
                if (longest[v] > 0) {
                    minStart[i] = i - longest[v] + 1;
                }
            }
            return new int[]{countMasked(minStart), countTriggered(visited)};
        }

        private int countMasked(int[] minStart) {
            int masked = 0;
            int best = Integer.MAX_VALUE;
            for (int p = minStart.length - 1; p >= 1; p--) {
                best = Math.min(best, minStart[p]);
                if (best <= p) {
                    masked++;
                }
            }
            return masked;
        }

        private int countTriggered(boolean[] visited) {
            int triggered = 0;
            for (int i = states - 1; i >= 1; i--) {
                int u = order[i];
                if (visited[u]) {
                    visited[link[u]] = true;
                    if (terminal[u]) {
                        triggered++;
                    }
                }
            }
            return triggered;
        }
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
            6
            apikey
            key
            tokenok
            enok
            okq
            zzz
            xapikeyqtokenokq
            """;

        assertEquals("""
            14
            5""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
            1
            a
            a
            """;

        assertEquals("""
            1
            1""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
            3
            token
            apikey
            passw
            requestprocessedsuccessfully
            """;

        assertEquals("""
            0
            0""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
            3
            abcde
            bcdf
            cdz
            xabcdfabcde
            """;

        assertEquals("""
            9
            2""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
            3
            ab
            yz
            ddddyzkk
            xabdddddyzkk
            """;

        assertEquals("""
            10
            3""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
            3
            aba
            bab
            bb
            abababa
            """;

        assertEquals("""
            7
            2""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
            3
            aaaaaaaaaaaab
            ba
            aab
            aaaaaaaaaaaaaaaaaaaabaaaaaaaaaaaaaaaaaaaa
            """;

        assertEquals("""
            14
            3""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
            25
            a
            aa
            aaa
            aaaa
            aaaaa
            aaaaaa
            aaaaaaa
            aaaaaaaa
            aaaaaaaaa
            aaaaaaaaaa
            aaaaaaaaaaa
            aaaaaaaaaaaa
            aaaaaaaaaaaaa
            aaaaaaaaaaaaaa
            aaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaaaaaa
            aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
            """;

        assertEquals("""
            400
            25""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
            29
            bipkthub
            zhagfposrrmc
            liefvak
            deqscy
            rrmcrcuas
            haiyq
            vwiydbiqe
            azljepriec
            czkaoose
            bgwanb
            vqssywcldslo
            ouqgl
            ddwpvta
            xsbdwmhf
            jcxhxeddwp
            ryzmszfvwiy
            dqzblwyhsx
            hbttctbvn
            kzbgwanb
            aoitad
            tliefvakq
            qlrlwiab
            ymqlrl
            aqccmguyc
            akqrtwbx
            cjujdqzb
            ceraqc
            slomzt
            bvngbt
            fwoxnffhtliefvakqrtwbxxdjgvhxzncyigmdeqscypeahnxdtadysggkkzbgwanbseftxbbirvtexceraqccmguycxlxsbdwmhfandghoivqssywcldslomztnuhcjujdqzblwyhsxfifdteabbogzmjymqlrlwiabwdcnoeazljeprieczucfryzmszfvwiydbiqenrjqqruzcuszhagfposrrmcrcuashohlxstjcxhxeddwpvtafccaltprrpawychbttctbvngbtedlvhoyegczkaoosehddbdcucld
            """;

        assertEquals("""
            163
            25""", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
            90
            abaaabbba
            abbbbbbaabbb
            abbaaabb
            aababaabbaa
            aaaaabababa
            abbabaabbaba
            aaabbbbbaa
            bbaaaaaabab
            bbbaaabab
            baaaaaa
            abaaababb
            abbbbbaaba
            ababbaabab
            babbbbbbabb
            abbbbbb
            abbbaaab
            aababaaba
            aaaabbaabbb
            baaabaaa
            abbaabbbabba
            ababbabbab
            ababbab
            aaabbabbb
            bbbbbabbababb
            abaababaaabba
            aabbbbaaab
            abbaaaababab
            babaaab
            bbaabbbbaaab
            bbababaa
            babbababbaaa
            bbbbbba
            babbbaba
            bababbbbaabb
            baabaaa
            abbaababa
            babbbbab
            abaabaa
            bbbabbaab
            aabbbaabb
            babbabbbabbbbb
            abaaaaabba
            abbbbbaaabaa
            babaaaaab
            aabaabbb
            abbbbabbbb
            bbbbbbabbbbaba
            babaabaaaaaaba
            aaaaaabba
            aabbaaaabaaaba
            aababbabab
            baaaabaabbaab
            aabaabbbabaab
            aaaabbbaabbb
            abbbbbbbbb
            abbbbbabaaaba
            ababbbbab
            bbbbabaaaab
            bbabaabbbab
            aabbbbabab
            babababaaabba
            abbaabbab
            aabbbaa
            aaaaaabbbabbaa
            babbaaba
            bbaaaba
            baaaaaabbaaa
            bbbbbabbbaaaa
            bbaaabbbaab
            bbbaaaabb
            aaabababa
            abbbbba
            bbbaaaba
            baaaaaaab
            baababaa
            babbaaabba
            aaaabbabb
            aabbaaba
            bbaabababbbbbb
            bbbbabababbbba
            abbaabbaaaa
            aabbabbbaabbab
            abbabbaabbbbaa
            babaaaaaabaabb
            aabaabaaa
            bbbbbabaaabab
            abababbbb
            bbbbbaaabbb
            abbaaaaabaabb
            aaaaabbaaab
            abbaabbbaabbaabababbbbbbabbababbaaaaabbabbbbabaabaaabbaaabbaaabaabbbbabaaabbbaaabbbbaaabbaabbbabbabbbaabbbabbbbababaabaabaaabbabbbbbbbbaabaabaabbabaaabababbabaaabaabbbbabbaaabbbaabaabbbbbabbbbbbbbbbbbbbabbabababbabbbaaabaaaabababababaaabbbaaabaababbbaabbbbabbbbbaabaaaabbbaaabaaaabababbababaabbbaaabababaaabbbabbabaabaabababbaaaabaabbaabbbaaaabaaabbaaaaaaaabaababaaabbbbaabbbbaabbaabaababaaabbabbaaaaaaaabbaababbbbaaabababbaabbabbabbbabbaabababaaaaabbabaaabbbbaabaaababbaaaaabbaaabaabbaabbbaabbbbabbabbbaabbaabaabaabbababbababbbbbabaabbbbbbabbbaaabaaaaabbaaaabbaaaaabbbabbbaabaaaabbbbbbbbaabbbbbbaaabbaabaaabbbabaaababbaaaaabbababbaabbaaaaaabaabbbababbbabaaaaababbbbabaaababaaababbaaabbaabaaabbbbbabbbabbbabbbbbbabaaaabbbbabaaaaaaabbbbbbaabaaababbabbbabbbbbbabbbaabbbbabaaabbaaaababaaababbababaabaaabbbabaababbbaaabbabbababaaaaaabaabbabbaaaabababbaabababbbabbabaabbaaaaaabaababbbbbbbaabaabbbaabbbbaabbabababababaaabababbbbbaababbbbabaabbbabaaabaaaabbaaaaabaabbbaaaaabbababaababbbabababbababbabbabaabaaabaaaabbaaabbaabbbbbaaaaaaabbbbaaabbbbbbbbbabbaabbaabaabaaaaaabaabaabaabaaaaaaabaaaaaabbaaaaababbaababbbbababbabbbbababaaabbaaabbbbabbbaababaaaaaaabbbababbabbbbabbaabababababaabbbaabbbababaabbbbaaabbbbaabbabbbbababaaaaaabbbbbabaaababbbababbbbaabbbbbabaaabaaaabbbabbaabbaabbaaabbbbaaaaaaaabbbbbaabbbbbbbabbaaaabaaaaababaabaaaaabbabaabbbbbbbbbbaaabaabbababbabbaaaaabbbbabbbbababaaabbaababababbababbbbbaaabaabbabbbbbbababbabbabaabaababababaabbbabababaaabbaaabbaaaaabbbabbbaaaaaababbbababbaaabbabaabbababbabbbbabbbbbbbaabaababbbbbabababababaaabaabbbbbaabbbbbbbabbbaabbbabbababbbbbaabbbaaaababbabaaababbbaaabbbbabbaabbbabaababaabbabbabbbabaaababbaabbbbaabbabbaabbbbbabbbbabbaaaabbbbbaaabaaaabbbbbabababbbbbaabaaabbbabbbbbbabaaaaaabaabbbaaaaaaabbaabaabaabbaaabbaabbbabbbaabaaaabbbaabaabbababbaabababbbabbabaaabababaababaaabbaabaaabaabaabbaaaaaababbbbabbbaaaaaabbbbaababaaabaabbaaaaaabbbaaaaaabbbbbaaaabbabbbbaaaaabbbaabbbbaaabbbabbaabbaaaababababbbaabbbabbbbbabbaaaaaaaaabbbbbbbabaabbbbbabaaababaaabaababa
            """;

        assertEquals("""
            1682
            75""", run(input));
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