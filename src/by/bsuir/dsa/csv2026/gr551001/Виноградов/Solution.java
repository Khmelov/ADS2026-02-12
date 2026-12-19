package by.bsuir.dsa.csv2026.gr551001.Виноградов;

import org.junit.Test;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;
import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class Solution {
    static class SegmentTree {
        final int size;
        final long[] tree;

        SegmentTree(int n) {
            int s = 1;
            while (s < n) s <<= 1;
            size = s;
            tree = new long[2 * size];
            Arrays.fill(tree, Long.MAX_VALUE);
        }

        void set(int index, long value) {
            int p = index + size;
            tree[p] = value;
            while (p > 1) {
                p >>= 1;
                tree[p] = Math.min(tree[2 * p], tree[2 * p + 1]);
            }
        }

        // Minimum on [left, right).
        long min(int left, int right) {
            long result = Long.MAX_VALUE;
            for (left += size, right += size; left < right;
                 left >>= 1, right >>= 1) {
                if ((left & 1) != 0) result = Math.min(result, tree[left++]);
                if ((right & 1) != 0) result = Math.min(result, tree[--right]);
            }
            return result;
        }
    }

    static long solve(int[][] blocks, long limit, long a, long b) {
        int n = blocks.length;
        for (int[] block : blocks)
            if (block[1] - block[0] > limit) return -1;
        Arrays.sort(blocks, Comparator.comparingInt(block -> block[0]));
        SegmentTree tree = new SegmentTree(n);
        long dp = 0;
        int k = 0;
        for (int i = 0; i < n; i++) {
            long left = blocks[i][0], right = blocks[i][1];
            while (blocks[k][0] < right - limit) k++;
            tree.set(i, dp - b * left);
            dp = a + b * right + tree.min(k, i + 1);
        }
        return dp;
    }

    static long solve(InputStream input) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(input));
        StringTokenizer st = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(st.nextToken());
        long limit = Long.parseLong(st.nextToken());
        long a = Long.parseLong(st.nextToken());
        long b = Long.parseLong(st.nextToken());
        int[][] blocks = new int[n][2];
        for (int i = 0; i < n; i++) {
            st = new StringTokenizer(in.readLine());
            blocks[i][0] = Integer.parseInt(st.nextToken());
            blocks[i][1] = Integer.parseInt(st.nextToken());
        }
        return solve(blocks, limit, a, b);
    }

    public static void main(String[] args) throws IOException {
        System.out.println(solve(System.in));
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try (PrintStream capture = new PrintStream(out, true, StandardCharsets.UTF_8)) {
            System.setIn(in);
            System.setOut(capture);
            try {
                main(new String[0]);
            } finally {
                System.setIn(oldIn);
                System.setOut(oldOut);
            }
        }
        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test01() throws Exception {
        String input = """
                3 30 20 1
                28 38
                0 10
                16 26
                """;
        assertEquals("72", run(input));
    }

    @Test(timeout = 5000)
    public void test02() throws Exception {
        String input = """
                1 1 1 1
                0 1
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test03() throws Exception {
        String input = """
                1 10 7 3
                20 30
                """;
        assertEquals("37", run(input));
    }

    @Test(timeout = 5000)
    public void test04() throws Exception {
        String input = """
                1 9 7 3
                20 30
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test05() throws Exception {
        String input = """
                2 10 5 2
                5 10
                0 5
                """;
        assertEquals("25", run(input));
    }

    @Test(timeout = 5000)
    public void test06() throws Exception {
        String input = """
                3 100 3 2
                20 22
                0 2
                40 42
                """;
        assertEquals("21", run(input));
    }

    @Test(timeout = 5000)
    public void test07() throws Exception {
        String input = """
                2 20 6 2
                0 2
                5 7
                """;
        assertEquals("20", run(input));
    }

    @Test(timeout = 5000)
    public void test08() throws Exception {
        String input = """
                1 1000000000 1000000000 1000000000
                0 1000000000
                """;
        assertEquals("1000000001000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test09() throws Exception {
        String input = """
                81 1000000000 1000000000 1
                70 71
                76 77
                138 139
                32 33
                126 127
                18 19
                56 57
                66 67
                78 79
                22 23
                58 59
                116 117
                72 73
                2 3
                104 105
                112 113
                124 125
                44 45
                134 135
                106 107
                62 63
                60 61
                38 39
                130 131
                150 151
                80 81
                142 143
                154 155
                144 145
                122 123
                54 55
                102 103
                120 121
                90 91
                148 149
                24 25
                4 5
                132 133
                82 83
                50 51
                92 93
                152 153
                136 137
                52 53
                28 29
                146 147
                26 27
                36 37
                12 13
                158 159
                100 101
                48 49
                88 89
                98 99
                8 9
                74 75
                110 111
                64 65
                16 17
                14 15
                6 7
                30 31
                140 141
                40 41
                108 109
                114 115
                42 43
                96 97
                10 11
                84 85
                20 21
                160 161
                128 129
                86 87
                0 1
                46 47
                34 35
                68 69
                94 95
                156 157
                118 119
                """;
        assertEquals("1000000161", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                81 30 20 1
                283 286
                457 459
                229 231
                570 571
                612 614
                608 609
                292 293
                321 324
                699 703
                642 644
                528 530
                300 302
                342 343
                15 19
                55 58
                456 457
                42 44
                471 475
                243 247
                739 742
                663 666
                549 552
                669 673
                115 117
                119 122
                156 158
                186 188
                93 96
                58 62
                634 635
                380 381
                414 416
                441 445
                114 115
                406 407
                585 589
                0 1
                343 345
                628 632
                520 521
                357 361
                266 267
                129 133
                461 464
                722 723
                213 217
                397 400
                172 176
                498 500
                99 103
                270 272
                152 153
                400 404
                494 495
                169 172
                726 728
                228 229
                207 210
                347 350
                64 65
                514 518
                689 692
                5 8
                435 438
                286 290
                72 74
                384 386
                684 685
                625 628
                742 746
                178 179
                327 331
                575 578
                555 559
                233 236
                1 3
                748 749
                571 573
                511 514
                38 39
                685 687
                """;
        assertEquals("890", run(input));
    }

}
