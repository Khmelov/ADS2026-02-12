package by.bsuir.dsa.csv2026.gr551001.Телипко;

import java.io.*;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
	static final int K = 5, MAX_TRACK = 100_000;
	static int n, B, stamp, size;
	static int[] time, track, dur, cnt, mark, localCnt, bestTrack, bestCnt;
	static long[] localSum, bestSum;
	static int[][] pos;
	static long[][] pre;
	static int[][][] top;

	static int lowerBound(int[] a, int len, int key) {
		int lo = 0, hi = len;
		while (lo < hi) {
			int mid = (lo + hi) >>> 1;
			if (a[mid] < key) lo = mid + 1; else hi = mid;
		}
		return lo;
	}

	static void offer(int s, int c, long t) {
		int i = size;
		for (; i > 0 && (c != bestCnt[i - 1] ? c > bestCnt[i - 1]
				: t != bestSum[i - 1] ? t > bestSum[i - 1] : s < bestTrack[i - 1]); i--) {
			bestTrack[i] = bestTrack[i - 1];
			bestCnt[i] = bestCnt[i - 1];
			bestSum[i] = bestSum[i - 1];
		}
		bestTrack[i] = s;
		bestCnt[i] = c;
		bestSum[i] = t;
		if (size < K) size++;
	}

	static void offerRange(int s, int l, int r) {
		if (mark[s] == stamp) return;
		mark[s] = stamp;
		int x = lowerBound(pos[s], cnt[s], l), y = lowerBound(pos[s], cnt[s], r + 1);
		offer(s, y - x, pre[s][y] - pre[s][x]);
	}

	static void add(int t, int s, int d) {
		int k = cnt[s]++;
		if (k == 0) {
			pos[s] = new int[4];
			pre[s] = new long[5];
		} else if (k == pos[s].length) {
			pos[s] = Arrays.copyOf(pos[s], 2 * k);
			pre[s] = Arrays.copyOf(pre[s], 2 * k + 1);
		}
		pos[s][k] = n;
		pre[s][k + 1] = pre[s][k] + d;
		time[n] = t;
		track[n] = s;
		dur[n++] = d;
		if (n % B == 0) closeBlock(n / B - 1);
	}

	static void closeBlock(int j) {
		stamp++;
		int[] tracks = new int[B];
		int m = 0;
		for (int p = j * B; p < n; p++) {
			int s = track[p];
			if (mark[s] == stamp) continue;
			mark[s] = stamp;
			localCnt[s] = 0;
			localSum[s] = 0;
			tracks[m++] = s;
		}
		top[j] = new int[top.length - j][];
		for (int i = j; i >= 0; i--) {
			for (int p = i * B; p < i * B + B; p++) {
				int s = track[p];
				if (mark[s] != stamp) continue;
				localCnt[s]++;
				localSum[s] += dur[p];
			}
			size = 0;
			for (int q = 0; q < m; q++) offer(tracks[q], localCnt[tracks[q]], localSum[tracks[q]]);
			if (i < j) {
				for (int s : top[i][j - 1 - i]) {
					if (mark[s] == stamp) continue;
					int x = lowerBound(pos[s], cnt[s], i * B);
					offer(s, cnt[s] - x, pre[s][cnt[s]] - pre[s][x]);
				}
			}
			top[i][j - i] = Arrays.copyOf(bestTrack, size);
		}
	}

	static String query(int from, int to) {
		int l = lowerBound(time, n, from), r = lowerBound(time, n, to + 1) - 1;
		if (l > r) return "-1";
		stamp++;
		size = 0;
		int a = (l + B - 1) / B, b = (r + 1) / B - 1;
		int leftEnd = r + 1, rightStart = r + 1;
		if (a <= b) {
			for (int s : top[a][b - a]) offerRange(s, l, r);
			leftEnd = a * B;
			rightStart = (b + 1) * B;
		}
		for (int i = l; i < leftEnd; i++) offerRange(track[i], l, r);
		for (int i = rightStart; i <= r; i++) offerRange(track[i], l, r);
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < size; i++) sb.append(i > 0 ? " " : "").append(bestTrack[i]);
		return sb.toString();
	}

	static StreamTokenizer in;

	static int next() throws IOException {
		in.nextToken();
		return (int) in.nval;
	}

	public static void main(String[] args) throws IOException {
		in = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
		int m = next();
		n = stamp = 0;
		B = Math.min(256, (int) Math.sqrt(m));
		time = new int[m];
		track = new int[m];
		dur = new int[m];
		cnt = new int[MAX_TRACK + 1];
		mark = new int[MAX_TRACK + 1];
		localCnt = new int[MAX_TRACK + 1];
		localSum = new long[MAX_TRACK + 1];
		pos = new int[MAX_TRACK + 1][];
		pre = new long[MAX_TRACK + 1][];
		bestTrack = new int[K + 1];
		bestCnt = new int[K + 1];
		bestSum = new long[K + 1];
		top = new int[m / B + 1][][];
		PrintWriter out = new PrintWriter(System.out);
		while (m-- > 0) {
			if (in.nextToken() == '+') add(next(), next(), next());
			else out.println(query(next(), next()));
		}
		out.flush();
	}

	@Test(timeout = 5000)
	public void test01_sample() throws Exception {
		String input = """
10
+ 1 1 200
+ 2 2 180
+ 3 1 30
+ 4 3 240
+ 5 2 180
? 1 5
? 3 4
+ 6 3 100
? 4 6
? 7 9""";
		assertEquals("""
2 1 3
3 1
3 2
-1""", run(input));
	}

	@Test(timeout = 5000)
	public void test02_noRecords() throws Exception {
		String input = """
1
? 0 0""";
		assertEquals("""
-1""", run(input));
	}

	@Test(timeout = 5000)
	public void test03_bordersAndEqualTimes() throws Exception {
		String input = """
19
? 0 1000000000
+ 0 5 3
? 0 0
+ 10 1 5
+ 20 2 7
+ 20 3 7
+ 30 1 1
? 1 9
? 10 10
? 11 19
? 20 20
? 20 30
? 30 1000000000
? 0 1000000000
? 1000000000 1000000000
+ 1000000000 100000 86400
+ 1000000000 100000 86400
? 1000000000 1000000000
? 0 1000000000""";
		assertEquals("""
-1
5
-1
1
-1
2 3
2 3 1
1
1 2 3 5
-1
100000
100000 1 2 3 5""", run(input));
	}

	@Test(timeout = 5000)
	public void test04_tieBreaks() throws Exception {
		String input = """
17
+ 1 8 100
+ 2 7 100
+ 3 6 100
+ 4 5 100
+ 5 4 100
+ 6 3 100
+ 7 2 100
+ 8 1 100
? 0 8
+ 9 100000 50
+ 10 100000 50
+ 11 99999 100
+ 12 99999 1
+ 13 7 1
? 0 13
? 9 13
? 10 11""";
		assertEquals("""
1 2 3 4 5
7 99999 100000 1 2
99999 100000 7
99999 100000""", run(input));
	}

	@Test(timeout = 5000)
	public void test05_fewTracksEqualTimes() throws Exception {
		String input = """
52
+ 0 1 340
? 0 0
+ 1 1 324
+ 1 1 22
+ 1 1 832
+ 1 1 282
? 0 1
+ 1 1 374
+ 1 2 840
+ 2 2 315
+ 3 3 749
? 0 0
+ 3 1 723
+ 3 1 288
+ 3 1 273
+ 3 1 785
? 0 0
+ 3 1 917
+ 3 1 233
+ 4 1 376
+ 5 2 763
? 5 5
+ 5 2 227
+ 5 1 697
+ 5 3 227
+ 6 1 636
? 2 3
+ 6 2 815
+ 6 1 883
+ 6 1 474
+ 7 1 542
? 0 1
+ 7 1 450
+ 7 1 283
+ 7 1 262
+ 7 3 938
? 0 5
+ 7 1 860
+ 7 2 628
+ 8 2 303
+ 8 1 193
? 1 5
+ 9 1 693
+ 9 1 430
+ 9 3 497
+ 10 1 649
? 7 9
+ 10 1 564
+ 10 1 994
+ 10 1 322
? 0 10
? 10 10""";
		assertEquals("""
1
1
1
1
2
1 3 2
1 2
1 2 3
1 2 3
1 3 2
1 2 3
1""", run(input));
	}

	@Test(timeout = 5000)
	public void test06_mergeTrap() throws Exception {
		String input = """
36
+ 1 5 2
+ 2 16 2
+ 3 9 2
+ 4 11 2
+ 5 13 2
+ 6 1 1
+ 7 14 2
+ 8 4 2
+ 9 10 2
+ 10 7 2
+ 11 15 2
+ 12 2 2
+ 13 3 2
+ 14 6 2
+ 15 8 2
+ 16 12 2
+ 17 30 2
+ 18 28 2
+ 19 29 2
+ 20 31 2
+ 21 25 2
+ 22 26 2
+ 23 18 2
+ 24 21 2
+ 25 17 2
+ 26 1 1
+ 27 22 2
+ 28 23 2
+ 29 27 2
+ 30 19 2
+ 31 20 2
+ 32 24 2
? 1 32
? 1 16
? 17 32
? 3 30""";
		assertEquals("""
1 2 3 4 5
2 3 4 5 6
17 18 19 20 21
1 2 3 4 6""", run(input));
	}

	@Test(timeout = 5000)
	public void test07_interleavedAndFuture() throws Exception {
		String input = """
44
+ 12 2 164
? 29 54
+ 37 2 608
? 0 48
+ 46 2 712
? 38 207
+ 64 5 329
? 51 277
+ 69 2 325
+ 90 5 87
? 120 336
+ 190 5 36
? 136 275
+ 196 2 137
+ 206 2 369
+ 236 7 433
? 0 1000000000
? 60 353
+ 243 5 80
+ 267 2 374
? 107 352
+ 289 2 934
? 230 458
+ 309 1 214
? 290 326
+ 334 6 543
? 50 223
+ 340 4 885
? 116 178
+ 362 2 485
+ 364 3 132
? 127 258
+ 366 3 830
+ 373 2 729
? 0 1000000000
? 208 490
+ 398 2 822
? 281 442
+ 402 5 977
+ 407 1 110
? 245 531
+ 417 6 262
? 133 369
+ 429 1 929""";
		assertEquals("""
-1
2
2
5
-1
5
2 5 7
2 5 7
2 5 7
2 7 5
1
2 5
-1
2 5 7
2 5 3 4 6
2 3 4 6 7
2 3 4 6 1
2 3 1 5 4
2 3 5 4 6""", run(input));
	}

	@Test(timeout = 5000)
	public void test08_manyDistinctTracks() throws Exception {
		String input = """
28
+ 43 28748 412
+ 77 75213 497
+ 108 95726 218
+ 148 46943 565
+ 192 88372 79
+ 234 66501 447
+ 248 6782 316
+ 305 98281 240
+ 348 13912 559
+ 406 63999 115
+ 460 85989 591
+ 510 55115 286
+ 533 37579 175
+ 552 96073 487
+ 562 19072 543
+ 616 16761 142
+ 673 62637 249
+ 706 29843 342
+ 756 67087 314
+ 808 56968 474
? 480 586
? 321 420
? 683 718
? 224 628
? 324 460
? 339 356
? 250 717
? 441 572""";
		assertEquals("""
19072 96073 55115 37579
13912 63999
29843
85989 13912 19072 96073 66501
85989 13912 63999
13912
85989 13912 19072 96073 29843
85989 19072 96073 55115 37579""", run(input));
	}

	@Test(timeout = 5000)
	public void test09_timeTieBreak() throws Exception {
		String input = """
45
+ 8 11 324
+ 22 9 268
+ 53 1 200
+ 55 7 49
+ 84 2 201
+ 120 10 322
+ 160 1 200
+ 192 15 255
+ 218 13 465
+ 251 8 501
+ 290 15 517
+ 305 2 201
+ 335 12 574
+ 356 7 104
+ 389 1 200
+ 426 2 201
+ 464 1 200
+ 502 3 105
+ 541 2 201
+ 576 3 234
+ 609 14 399
+ 610 7 280
+ 657 5 560
+ 667 10 499
+ 685 15 428
+ 717 16 457
+ 758 7 277
+ 803 7 576
+ 804 7 393
+ 822 10 465
+ 849 4 579
+ 864 1 200
+ 913 2 201
+ 926 8 63
+ 967 11 559
? 0 1000000000
? 176 722
? 205 874
? 753 853
? 0 1000000000
? 645 956
? 176 897
? 170 314
? 0 1000000000
? 153 679""";
		assertEquals("""
7 2 1 10 15
15 2 1 7 3
7 2 1 10 15
7 4 10
7 2 1 10 15
7 10 4 5 16
7 15 2 1 10
15 8 13 2
7 2 1 10 15
2 1 15 7 3""", run(input));
	}

	@Test(timeout = 5000)
	public void test10_dashboardPeriods() throws Exception {
		String input = """
35
+ 7809 1 478
? 0 1218
+ 22008 2 853
+ 79510 2 481
? 47917 48517
+ 134898 8 588
? 0 65833
+ 148318 6 280
+ 165314 3 208
+ 190694 3 380
+ 205412 3 668
+ 251894 2 619
? 0 141309
+ 285139 7 183
+ 303222 1 347
+ 344979 1 512
? 0 1000000000
+ 356947 4 471
+ 374184 6 38
+ 378500 2 383
? 0 8833
? 0 331919
+ 430847 1 600
+ 454223 2 477
+ 464970 4 697
+ 510374 1 332
? 128855 129455
? 105998 192398
+ 540231 6 727
? 0 463648
+ 586642 1 865
+ 625090 8 226
+ 650071 7 348
+ 694161 1 462
+ 747364 8 406""";
		assertEquals("""
-1
-1
2 1
2 8 1
2 1 3 8 6
1
2 3 1 8 6
-1
3 8 6
2 1 3 6 8""", run(input));
	}

	private String run(String input) throws Exception {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		InputStream oldIn = System.in;
		PrintStream oldOut = System.out;
		System.setIn(new ByteArrayInputStream(input.getBytes()));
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
