package by.bsuir.dsa.csv2026.gr510902.Слесарь;

import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.assertEquals;

public class Solution {
    static final class Order {
        final int id, price, seq;
        long rem;
        Order(int id, int price, int seq, long rem) {
            this.id = id; this.price = price; this.seq = seq; this.rem = rem;
        }
    }

    static final class OrderBook {
        final PriorityQueue<Order> buy = new PriorityQueue<>((a, b) ->
                a.price != b.price ? Integer.compare(b.price, a.price) : Integer.compare(a.seq, b.seq));
        final PriorityQueue<Order> sell = new PriorityQueue<>((a, b) ->
                a.price != b.price ? Integer.compare(a.price, b.price) : Integer.compare(a.seq, b.seq));
        final Map<Integer, Order> active;
        long units = 0, turnover = 0;

        OrderBook(int cap) { active = new HashMap<>(cap); }

        static Order top(PriorityQueue<Order> h) {
            while (!h.isEmpty() && h.peek().rem == 0) h.poll();
            return h.peek();
        }

        void add(boolean isBuy, int id, int price, int seq, long qty) {
            PriorityQueue<Order> opp = isBuy ? sell : buy, own = isBuy ? buy : sell;
            while (qty > 0) {
                Order best = top(opp);
                if (best == null || (isBuy ? best.price > price : best.price < price)) break;
                long tr = Math.min(qty, best.rem);
                units += tr; turnover += tr * best.price;
                qty -= tr; best.rem -= tr;
                if (best.rem == 0) { active.remove(best.id); opp.poll(); }
            }
            if (qty > 0) {
                Order o = new Order(id, price, seq, qty);
                active.put(id, o); own.add(o);
            }
        }

        void cancel(int id) {
            Order o = active.remove(id);
            if (o != null) o.rem = 0;
        }

        int bestBid() { Order o = top(buy); return o != null ? o.price : -1; }
        int bestAsk() { Order o = top(sell); return o != null ? o.price : -1; }
    }

    public static String solve(InputStream in) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String first = br.readLine();
        while (first != null && first.trim().isEmpty()) first = br.readLine();
        if (first == null) return "";
        int n = Integer.parseInt(first.trim());
        OrderBook book = new OrderBook(Math.max(16, n * 2));
        for (int seq = 1; seq <= n; seq++) {
            String line = br.readLine();
            while (line != null && line.trim().isEmpty()) line = br.readLine();
            if (line == null) break;
            StringTokenizer st = new StringTokenizer(line);
            String type = st.nextToken();
            if (type.equals("CANCEL")) {
                book.cancel(Integer.parseInt(st.nextToken()));
            } else {
                book.add(type.equals("BUY"), Integer.parseInt(st.nextToken()),
                        Integer.parseInt(st.nextToken()), seq, Long.parseLong(st.nextToken()));
            }
        }
        return book.units + " " + book.turnover + " " + book.bestBid() + " " + book.bestAsk();
    }

    public static void main(String[] args) throws IOException {
        String ans = solve(System.in);
        if (!ans.isEmpty()) System.out.println(ans);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in; PrintStream oldOut = System.out;
        System.setIn(in); System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8.name()));
        try { main(new String[0]); } finally { System.setIn(oldIn); System.setOut(oldOut); }
        return out.toString(StandardCharsets.UTF_8.name()).replace("\r\n", "\n").trim();
    }

    @Test public void test01_example() throws Exception {
        assertEquals("6 585 99 105", run("""
7
SELL 10 100 5
SELL 11 95 3
BUY 12 100 6
SELL 13 105 4
BUY 14 98 5
CANCEL 10
BUY 15 99 2
"""));
    }

    @Test public void test02_minSingle() throws Exception {
        assertEquals("0 0 1 -1", run("""
1
BUY 1 1 1
"""));
    }

    @Test public void test03_cancelsEmpty() throws Exception {
        assertEquals("10 5000 -1 -1", run("""
7
CANCEL 1
BUY 10 500 10
CANCEL 10
CANCEL 10
SELL 20 500 10
BUY 30 500 10
CANCEL 20
"""));
    }

    @Test public void test04_fifoTie() throws Exception {
        assertEquals("16 1570 90 100", run("""
12
SELL 1 100 5
SELL 2 100 5
SELL 3 100 5
BUY 4 100 7
CANCEL 1
CANCEL 2
SELL 5 100 4
BUY 6 120 6
BUY 7 90 4
BUY 8 90 4
CANCEL 7
SELL 9 90 3
"""));
    }

    @Test public void test05_multiLevel() throws Exception {
        assertEquals("33 931 34 35", run("""
11
SELL 101 10 4
SELL 102 20 6
SELL 103 30 8
SELL 104 40 10
BUY 105 35 25
BUY 106 38 5
BUY 107 32 6
SELL 108 30 15
SELL 109 35 3
BUY 110 34 5
CANCEL 108
"""));
    }

    @Test public void test06_maxBounds() throws Exception {
        assertEquals("1 1000000 450 1000000", run("""
8
BUY 1000000000 1000000 10000000
BUY 999999999 450 8
SELL 888888888 1000000 1
CANCEL 1000000000
SELL 777777777 1000000 5
SELL 777777776 550000 5
CANCEL 777777776
CANCEL 888888888
"""));
    }

    @Test public void test07_tightSpread() throws Exception {
        assertEquals("0 0 499999 1000000", run("""
6
BUY 1 500000 100
BUY 2 499999 100
SELL 3 500001 100
SELL 4 1000000 100
CANCEL 1
CANCEL 3
"""));
    }

    @Test public void test08_overflow64() throws Exception {
        assertEquals("2500000000 2500000000000000 -1 -1", run("""
10
SELL 1 1000000 500000000
SELL 2 1000000 500000000
SELL 3 1000000 500000000
SELL 4 1000000 500000000
SELL 5 1000000 500000000
BUY 6 1000000 500000000
BUY 7 1000000 500000000
BUY 8 1000000 500000000
BUY 9 1000000 500000000
BUY 10 1000000 500000000
"""));
    }

    @Test public void test09_lazyDelete() throws Exception {
        assertEquals("7 70 -1 10", run("""
20
SELL 1 1 10
SELL 2 2 10
SELL 3 3 10
SELL 4 4 10
SELL 5 5 10
SELL 6 6 10
SELL 7 7 10
SELL 8 8 10
SELL 9 9 10
SELL 10 10 10
CANCEL 1
CANCEL 2
CANCEL 3
CANCEL 4
CANCEL 5
CANCEL 6
CANCEL 7
CANCEL 8
CANCEL 9
BUY 11 20 7
"""));
    }

    @Test public void test10_mixedStream() throws Exception {
        assertEquals("1980554 990295573600 500002 500028", run("""
15
BUY 1 499997 975481
SELL 2 499990 246328
BUY 3 499999 890499
CANCEL 3
CANCEL 3
CANCEL 2
SELL 4 500028 748876
CANCEL 2
BUY 5 500021 843093
SELL 6 499951 878020
BUY 7 500002 989375
SELL 8 499999 430070
BUY 9 499999 575833
SELL 10 499963 426136
BUY 11 499972 84259
"""));
    }
}
