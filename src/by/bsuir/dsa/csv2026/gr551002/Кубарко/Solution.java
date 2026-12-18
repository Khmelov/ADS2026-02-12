package by.bsuir.dsa.csv2026.gr551002.Кубарко;

import java.util.Arrays;
import java.util.Scanner;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
	private static final long UNREACHABLE = Long.MAX_VALUE;

	private static long[][] readPairs(Scanner in, int count) {
		long[][] pairs = new long[count][2];
		for (long[] pair : pairs) {
			pair[0] = in.nextLong();
			pair[1] = in.nextLong();
		}
		return pairs;
	}

	private static long finish(long[] job, long sameRoll, long otherRoll, long change, long[][] windows) {
		long start = sameRoll;
		if (otherRoll < sameRoll) {
			int low = 0, high = windows.length;
			while (low < high) {
				int mid = (low + high) / 2;
				if (windows[mid][1] < otherRoll) {
					low = mid + 1;
				} else {
					high = mid;
				}
			}
			if (low < windows.length) {
				start = Math.min(start, Math.max(otherRoll, windows[low][0]) + change);
			}
		}
		if (start == UNREACHABLE) {
			return UNREACHABLE;
		}
		long done = start + job[0];
		return done <= job[1] ? done : UNREACHABLE;
	}

	private static long solve(Scanner input) {
		int n = input.nextInt();
		int m = input.nextInt();
		int k = input.nextInt();
		long change = input.nextLong();
		String initialRoll = input.next();
		long[][] a = readPairs(input, n), b = readPairs(input, m);
		long[][] windows = readPairs(input, k);
		int kept = 0;
		for (long[] window : windows) {
			if (window[1] - window[0] >= change) {
				window[1] -= change; // Store the latest legal start.
				windows[kept++] = window;
			}
		}
		windows = Arrays.copyOf(windows, kept);
		long[] endA = new long[m + 1];
		long[] endB = new long[m + 1];
		Arrays.fill(endA, UNREACHABLE);
		Arrays.fill(endB, UNREACHABLE);
		if (initialRoll.equals("A")) {
			endA[0] = 0;
		} else {
			endB[0] = 0;
		}

		for (int i = 0; i <= n; i++) {
			for (int j = 0; j <= m; j++) {
				if (i == 0 && j == 0) {
					continue;
				}
				// Column j holds the previous row. Column j-1 is already updated.
				long afterA = i > 0 ? finish(a[i - 1], endA[j], endB[j], change, windows) : UNREACHABLE;
				long afterB = j > 0 ? finish(b[j - 1], endB[j - 1], endA[j - 1], change, windows) : UNREACHABLE;
				endA[j] = afterA;
				endB[j] = afterB;
			}
		}

		long answer = Math.min(endA[m], endB[m]);
		return answer == UNREACHABLE ? -1 : answer;
	}

	public static void main(String[] args) {
		System.out.println(solve(new Scanner(System.in)));
	}

	private static void check(long expected, String data) {
		assertEquals(expected, solve(new Scanner(data)));
	}

	@Test(timeout = 5000)
	public void shortCases() {
		check(11, "1 1 3 2 A\n6 11\n1 12\n0 2\n3 5\n12 14\n");
		check(0, "0 0 0 1 B\n");
		check(1, "0 1 0 1 B\n1 1\n");
		check(11, "2 1 3 2 A\n3 13\n2 11\n2 24\n0 2\n4 6\n20 22\n");
		check(6, "1 1 3 3 A\n2 2\n1 6\n0 1\n2 5\n8 10\n");
		check(9, "2 2 1 1 B\n2 4\n1 10\n1 2\n2 7\n0 20\n");
		check(-1, "2 0 1 1 A\n4 12\n1 4\n0 20\n");
		check(1000000000000000L, "1 1 2 1000000000 A\n1000000000 1000000000\n"
				+ "1000000000 1000000000000000\n1000000000 1999999999\n"
				+ "999998000000000 999999000000000\n");
	}

	@Test(timeout = 5000)
	public void largestQueues() {
		StringBuilder data = new StringBuilder("250 250 1 1 A\n");
		for (int i = 0; i < 250; i++) {
			data.append("1 ").append(4 * i + 1).append('\n');
		}
		for (int i = 0; i < 250; i++) {
			data.append("1 ").append(4 * i + 3).append('\n');
		}
		data.append("0 1000\n");
		check(999, data.toString());
	}

	@Test(timeout = 5000)
	public void mostWindows() {
		StringBuilder data = new StringBuilder("10 10 250 3 A\n");
		for (int i = 0; i < 20; i++) {
			data.append("40000000 1000000000000\n");
		}
		for (int i = 0; i < 249; i++) {
			data.append(4 * i).append(' ').append(4 * i + 3).append('\n');
		}
		data.append("30000000 1000000000000\n");
		check(800000003, data.toString());
	}
}
