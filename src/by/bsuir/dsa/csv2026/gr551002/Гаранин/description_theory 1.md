## Where do we cut the circle?

Start at booth 1 in the example and try length 4. We get (1, 3), (9, 12) and a lonely 19. Now start at 19 instead.

    19 — 21 — 23     29 — 32
    19    1    3      9   12  (on the circle)

Crossing the bridge adds 20 to each remaining position. Sort the positions and append a copy with $L$ added to each element. One lap from index $s$ now consists of $N$ consecutive entries.

## Checking a length

Fix a length $d$. On a line, start each string at the first unlit booth. Starting earlier would shorten its reach, and starting later would miss that booth.

Why does some cut work? Take a valid arrangement and order its starting points clockwise. Each booth is covered by the most recent start at or before it, since every string has the same length. Cut at any of these starts. Each string only needs to cover the booths up to the next start, so none needs to cross the cut.

For each $i$, find the first index $j$ with $x_j > x_i + d$. Equality still counts as lit! As $i$ increases, $j$ never moves backwards. Store these jumps in an array called next. If at most $K$ jumps from some $s$ take us to index $s+N$ or beyond, the length works.

## Binary search

Longer strings can always cover the same booths. Search for the first feasible integer from $0$ to $L$. Each check takes $O(NK)$ time. The total running time is $O(N \log N + NK \log(L+1))$ with $O(N)$ extra space.