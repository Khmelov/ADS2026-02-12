# Replaying the queue

Each assignment changes just one runner’s finish time. The next assignment needs the minimum across all runners. Store pairs $(f_j,j)$ in a binary min-heap, comparing finish times first and runner IDs second.

Use $f_j$ itself as the first key. Replacing it with $\max(a_i,f_j)$ before selecting a runner would give all idle runners the same time key. For example, with $f_1=5$, $f_2=2$ and $a_i=10$, either runner could start immediately, but the scheduler must choose runner $2$.

## Invariant and correctness

Before each submission, the heap contains exactly one pair per runner with the correct finish time of its most recently assigned build. The initial pairs are $(0,j)$.

By the invariant, the root identifies exactly the runner the scheduler would choose. Compute $s_i=\max(a_i,f_j)$ and replace the root with $(s_i+d_i,j)$. All other finish times stay unchanged. Restoring heap order therefore preserves the invariant. By induction, every assignment and wait is correct.

Initialize the maximum to $0$ and the answer to `-1 -1 0`. Update the answer only when the maximum strictly increases. This retains the earliest build with the longest positive wait. If no build waits, we print the initial answer.

## Complexity

Heap construction takes $O(K)$ time and root replacement takes $O(\log(K+1))$ time. Total time is $O(K+N\log(K+1))$ and extra space is $O(K)$. We can discard each log entry once we process it. Even running all builds sequentially after the last submission would finish by $10^{12}+2\cdot10^5\cdot10^9=201\,000\,000\,000\,000$ ms.