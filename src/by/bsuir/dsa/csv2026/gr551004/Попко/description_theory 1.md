# Sliding window on a circle

Two neighboring photos differ only at the edges. Moving one step clockwise removes the first lamp and adds the lamp just beyond the previous end. Two arithmetic operations suffice to update the sum.

Let $S_i$ be the brightness of the photo starting at lamp $i$. With one-based indexing,

$$
S_1=\sum_{j=1}^{k}a_j,\qquad
S_{i+1}=S_i-a_i+a_{1+((i+k-1)\bmod n)}.
$$

The remainder wraps the index around the track. For example, when $n=5$ and $k=3$, moving the start from $3$ to $4$ replaces lamp $3$ with lamp $1$.

Visit all $n$ starting positions in increasing order. Update the best answer only when the sum strictly increases. This retains the smallest starting number in a tie. If $k=n$, all photos have equal brightness and the best start is lamp $1$.

The algorithm takes $O(n)$ time and $O(1)$ extra space beyond the array. The sum can reach $2\cdot10^{14}$, so use a 64-bit integer.