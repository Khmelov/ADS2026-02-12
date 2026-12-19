# Contact Window for a Rescue Drone

**Difficulty:** Medium

Before a search flight, a rescue team checks how its drone hands off contact between two ground relays. The test needs at least two consecutive time slots. Under this test protocol, contact must use a different relay in each successive slot.

The forecast for `n` slots is given as a string. A character `A` or `B` shows which relay will be available, and `X` marks a slot with no contact. As better information arrives, the dispatcher revises the forecast one character at a time.

After each update, find the longest **contact window**. A contact window is a contiguous segment of at least two slots that contains no `X` and has different characters in every adjacent pair. If several windows share the maximum length, choose the one that starts earliest.

## Input

- The first line contains two integers `n` and `q`, the number of slots and the number of updates.
- The second line contains a string of length `n` consisting of `A`, `B`, and `X`.
- Each of the next `q` lines contains a position `p` and a character `c`. Replace the character at position `p` with `c`. Positions are numbered from `1`. Each update applies to the current forecast and may write the same character again.

## Output

Print `q` lines, one after each update. On each line, print `l r`, the first and last positions of the chosen window, inclusive, separated by a space. If there is no window of at least two slots, print `0 0`.

## Example 1

**Input**

```text
8 5
ABXABBAA
3 A
3 B
6 A
4 X
7 B
```

**Output**

```text
1 3
3 5
3 6
1 2
5 8
```

**Explanation.** The first three updates select `ABA` at positions 1–3, `BAB` at positions 3–5, and `BABA` at positions 3–6. The update `4 X` breaks the window at 3–6. The windows at 1–2 and 5–6 now tie for the maximum length, so choose 1–2. The final update creates the window `BABA` at positions 5–8.

## Example 2

**Input**

```text
2 5
AX
2 A
2 B
1 X
1 B
2 A
```

**Output**

```text
0 0
1 2
0 0
0 0
1 2
```

**Explanation.** The forecasts after the updates are `AA`, `AB`, `XB`, `BB`, and `BA`, in that order. Only `AB` and `BA` contain a contact window.

## Constraints

- `1 ≤ n, q ≤ 200,000`.
- `1 ≤ p ≤ n`.
- Both `c` and every character of the initial string belong to `{A, B, X}`.

## Brief theory

Use a segment tree. Each node stores the lengths of its longest alternating prefix and suffix without `X`, along with the length and start of its best alternating segment. A leaf containing `A` or `B` has length one for all three values. A leaf containing `X` has zero for all three lengths.

When merging two nodes, the best segment lies entirely in one child or crosses the boundary between them. Crossing is possible when both characters at the boundary are available and differ. In that case, the longest crossing segment joins the entire alternating suffix of the left child to the entire alternating prefix of the right child. Choose the longest candidate and break ties by its earlier start.

The parent's prefix can extend into the right child when the prefix covers the whole left child and the boundary can be crossed. Its suffix extends to the left under the symmetric condition. After each update, recompute the path from the changed leaf to the root. The root describes the whole forecast. Print `0 0` if its best length is less than two.

Building the tree takes $O(n)$ time. Each update takes $O(\log n)$, and reading the answer from the root takes $O(1)$. The tree uses $O(n)$ additional space.
