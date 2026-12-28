package by.bsuir.dsa.csv2026.gr551002.Шинкевич;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Solution {

	private static final int INF = 1_000_000_000;

	public static void main(String[] args) throws IOException {
		BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
		StringTokenizer st = nextTokenizer(reader);
		if (st == null) {
			return;
		}

		int n = Integer.parseInt(st.nextToken());
		int k = Integer.parseInt(st.nextToken());

		int[] timestamps = new int[n + 1];
		for (int i = 1; i <= n; i++) {
			while (st == null || !st.hasMoreTokens()) {
				st = nextTokenizer(reader);
				if (st == null) {
					return;
				}
			}
			timestamps[i] = Integer.parseInt(st.nextToken());
		}

		int answer = solve(n, k, timestamps);
		System.out.println(answer);
	}

	private static StringTokenizer nextTokenizer(BufferedReader reader) throws IOException {
		String line;
		while ((line = reader.readLine()) != null) {
			if (!line.isBlank()) {
				return new StringTokenizer(line);
			}
		}
		return null;
	}

	private static int solve(int n, int k, int[] a) {
		if (k >= n) {
			return 0;
		}
		int[][] inv = precomputeInversions(n, a);
		return computeMinSwaps(n, k, inv);
	}

	private static int[][] precomputeInversions(int n, int[] a) {
		int[][] inv = new int[n + 1][n + 1];
		for (int r = 1; r <= n; r++) {
			int greaterCount = 0;
			int ar = a[r];
			for (int l = r - 1; l >= 1; l--) {
				if (a[l] > ar) {
					greaterCount++;
				}
				inv[r][l] = inv[r - 1][l] + greaterCount;
			}
		}
		return inv;
	}

	private static int computeMinSwaps(int n, int k, int[][] inv) {
		int[] dp = new int[n + 1];
		int[] opt = new int[n + 2];

		for (int i = 1; i <= n; i++) {
			dp[i] = inv[i][1];
			opt[i] = 0;
		}

		int[] ndp = new int[n + 1];
		int[] nopt = new int[n + 2];

		for (int j = 2; j <= k; j++) {
			Arrays.fill(ndp, INF);
			nopt[n + 1] = n - 1;

			for (int i = n; i >= j; i--) {
				int lo = Math.max(j - 1, opt[i]);
				int hi = Math.min(i - 1, nopt[i + 1]);

				int bestVal = INF;
				int bestP = lo;
				int[] invRow = inv[i];

				for (int p = lo; p <= hi; p++) {
					int candidate = dp[p] + invRow[p + 1];
					if (candidate < bestVal) {
						bestVal = candidate;
						bestP = p;
					}
				}

				ndp[i] = bestVal;
				nopt[i] = bestP;
			}

			int[] tmpDp = dp;
			dp = ndp;
			ndp = tmpDp;

			int[] tmpOpt = opt;
			opt = nopt;
			nopt = tmpOpt;
		}

		return dp[n];
	}
}