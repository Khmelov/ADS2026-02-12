# Prefix Coding Optimization

The problem is solved using dynamic programming based on Kraft's inequality.

A binary prefix code is a set of binary sequences in which no code is the beginning of another. According to Kraft's inequality, the necessary and sufficient condition for the existence of a binary prefix code with given lengths \(l_i\) is:

$$
\sum_{i=1}^{N}2^{-l_i}\leq1
$$

Given the maximum code length \(l_i\leq L\), this condition can be transformed into:

$$
\sum_{i=1}^{N}2^{L-l_i}\leq2^L
$$

Thus, the problem is reduced to assigning code lengths under a limited total capacity while minimizing the total encoding cost:

$$
S=\sum_{i=1}^{N}f_i\cdot l_i
$$

First, events are sorted in descending order of frequency. Shorter codes are assigned to more frequent events because this ordering cannot increase the total encoding cost.

## Dynamic Programming

The dynamic programming state is:

$$
dp[i][j]
$$

where:
- \(i\) is the number of processed events;
- \(j\) is the amount of used capacity.

The initial state is:

$$
dp[0][0]=0
$$

All other states are initially considered unreachable.

When assigning a code of length \(l\) to the next event, the capacity consumption is \(2^{L-l}\). The transition is:

$$
dp[i][j+2^{L-l}]
=
\min\left(
dp[i][j+2^{L-l}],
dp[i-1][j]+f_i\cdot l
\right)
$$

The transition is performed only if the resulting used capacity does not exceed \(2^L\).

After processing all events, the minimum cost among all valid final states is selected:

$$
S_{\min}=\min_{0\leq j\leq 2^L}dp[N][j]
$$

The code lengths are then reconstructed by traversing the dynamic programming table backwards.

## Code Construction

The reconstructed code lengths are used to construct actual binary sequences through canonical coding. Codes are sorted first by increasing length and then, for equal lengths, by the lexicographical order of event names.

## Algorithm Correctness

**Invariant:** after processing \(i\) events, \(dp[i][j]\) stores the minimum total cost of assigning code lengths to those events while using exactly \(j\) units of capacity.

Dynamic programming considers all valid code lengths from 1 to \(L\) for each event and selects the assignment with the minimum total cost. Sorting events in descending order of frequency does not increase the optimal cost, because assigning shorter codes to more frequent events is always at least as beneficial as the opposite assignment.

Kraft's inequality guarantees the existence of a prefix code for the resulting set of lengths. Canonical coding constructs the corresponding binary sequences while preserving the prefix property.

## Algorithm Complexity

Time complexity:

$$
O(N\cdot L\cdot 2^L)
$$

Space complexity:

$$
O(N\cdot 2^L)
$$