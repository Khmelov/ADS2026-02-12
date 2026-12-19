# Balancing Neural Network Layers Across GPUs

A team trains a large neural network using **pipeline parallelism**. The model consists of $N$ layers that are executed strictly one after another. The cluster has $K$ identical GPUs. The layers must be cut into **at most $K$ consecutive groups** (stages), and each group is placed entirely on its own GPU.

For each layer $i$ the following is known:

- $t_i$ — time of one forward + backward pass, in microseconds;
- $m_i$ — GPU memory the layer occupies (weights, gradients, optimizer state, activations), in megabytes.

Each GPU has $M$ megabytes of memory.

A **stage** is a contiguous segment of layers $[l, r]$. The time of a stage is $\sum_{i=l}^{r} t_i$, and its memory usage is $\sum_{i=l}^{r} m_i$, which must not exceed $M$.

The training speed is determined by the slowest stage: all other GPUs have to wait for it. So you need to choose a partition in which the **maximum stage time is as small as possible**.

**Assumptions** (we assume that):

- the order of layers cannot be changed, and a single layer cannot be split between several GPUs;
- activation transfer time between GPUs and pipeline "bubbles" are ignored, there are enough microbatches to keep the pipeline full, so the step time equals the time of the slowest stage;
- the memory of a stage is the sum of the memory of its layers;
- fewer than $K$ GPUs may be used, but every used GPU gets at least one layer.

## Input Format

The first line contains three integers $N$, $K$ and $M$ — the number of layers, the number of GPUs, and the memory of one GPU.

The second line contains $N$ integers $t_1, t_2, \ldots, t_N$ — the layer times.

The third line contains $N$ integers $m_1, m_2, \ldots, m_N$ — the layer memory sizes.

## Output Format

Print a single integer — the minimum possible time of the slowest stage. If no partition satisfies the memory limit and the limit on the number of GPUs, print `-1`.

The partition itself does not need to be printed.

## Constraints

- $1 \le N \le 2 \cdot 10^5$
- $1 \le K \le N$
- $1 \le t_i \le 10^9$
- $1 \le m_i \le 10^9$
- $1 \le M \le 10^{15}$

Sums of times and memory may not fit into a 32-bit type.

## Examples

### Example 1

**Input**

```
6 3 6
4 2 7 3 5 1
3 2 4 2 3 1
```

**Output**

```
9
```

### Example 2

**Input**

```
4 3 10
2 3 4 5
4 11 3 2
```

**Output**

```
-1
```

## Notes on the Examples

**Example 1.** The partition `[4 2] | [7] | [3 5 1]` gives stage times $6, 7, 9$ and memory $5, 4, 6$ — all within $M = 6$. The maximum is $9$. The partition `[4 2 7] | [3 5] | [1]` is worse: the first stage takes $13$, and its memory is $9 > 6$. A value below $9$ is impossible: the layer with time $7$ gives at least $9$ in any stage with a neighbour, so it must stand alone, and the remaining layers $3, 5, 1$ on the right give $9$ as one stage, while splitting them into two stages would require a fourth GPU.

**Example 2.** The second layer needs $11$ MB, but a GPU has only $10$ MB, so it cannot fit under any partition. The answer is `-1`.