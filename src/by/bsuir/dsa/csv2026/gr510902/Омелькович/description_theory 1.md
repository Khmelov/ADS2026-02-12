## Fenwick Tree

We need to store an array $a_1, \dots, a_n$, update its elements, and quickly compute segment sums. A plain array updates an element in $O(1)$ but computes a sum in $O(n)$. A prefix-sum array does the opposite: $O(1)$ per sum, $O(n)$ per update. A Fenwick tree does both operations in $O(\log n)$ and uses $O(n)$ memory.

### Idea

The element tree[i] stores the sum over the segment $(i - \operatorname{lowbit}(i),\ i]$, where

$$\operatorname{lowbit}(i) = i \,\&\, (-i)$$

is the lowest set bit of $i$. For example, $12 = 1100_2$, $\operatorname{lowbit}(12) = 4$, so tree[12] $= a_9 + a_{10} + a_{11} + a_{12}$.

### Operations

Positions are numbered from $1$.

// add delta to the element at index
void add(int index, int delta) {
    for (int i = index; i < tree.length; i += i & -i) {
        tree[i] += delta;
    }
}

// sum of elements from 1 to index
int prefixSum(int index) {
    int s = 0;
    for (int i = index; i > 0; i -= i & -i) {
        s += tree[i];
    }
    return s;
}

// sum over the segment [left, right]
int sum(int left, int right) {
    if (left > right) return 0;
    return prefixSum(right) - prefixSum(left - 1);
}

In add, the index grows by $\operatorname{lowbit}$ and visits every block that contains the position. In prefixSum, the index decreases by $\operatorname{lowbit}$ and assembles the prefix from non-overlapping blocks. Each loop makes at most $\log_2 n$ steps.

### How It Is Used in This Task

Suppose the mark array has a one only at the last appearance of each photo in the processed part of the log. Then the sum of marks over a segment equals the number of distinct photos on it.

For view $i$ of a photo whose previous appearance was at position $p$, the answer is

$$\text{sum}(p + 1,\ i - 1) + 1.$$

The "$+1$" is the slot for the photo itself. After the answer, remove the mark at $p$ (add(p, -1)) and put one at $i$ (add(i, +1)). For the first appearance of a photo the answer is $0$, and the mark is simply placed at position $i$.

In total there are $O(N)$ tree operations of $O(\log N)$ each, i.e. $O(N \log N)$.