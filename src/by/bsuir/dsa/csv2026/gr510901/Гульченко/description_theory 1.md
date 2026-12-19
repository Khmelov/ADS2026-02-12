## Reference Counting

The solution uses reference counting. The main idea is to maintain the number of objects that depend on a shared resource.

Let $T_i$ denote the number of remaining tags of image $i$, and let $C_j$ denote the number of remaining images using layer $j$.

During initialization, two counter arrays and a list of layers for each image are constructed. Regardless of the number of tags, each image contributes exactly one reference to every layer it uses.

## Processing a Request

Suppose the tag being removed refers to image $i$.

1. If the tag has already been removed, return $0$.
2. Mark the tag as removed and decrement $T_i$.
3. If $T_i > 0$, the image remains available.
4. If $T_i = 0$, iterate over the layers of the image and decrement the corresponding counters $C_j$.
5. For each layer whose counter reaches zero, add its size $s_j$ to the answer for the current request.

## Proof of Correctness

After processing any number of requests, the following invariant holds: $C_j$ equals the number of existing images using layer $j$.

Initially, the invariant holds by construction. Removing a tag does not affect layer reference counts while the corresponding image still has other tags.

When the last tag is removed, the image is deleted. Consequently, each layer used by that image loses exactly one reference.

Therefore, a transition of $C_j$ from $1$ to $0$ means that the layer is no longer in use, and its size must be added to the answer exactly once.

## Complexity Analysis

Let the total number of references between images and layers be

$$
K = \sum_{i=1}^{n} k_i.
$$

Rechecking all references after each request would require $O(qK)$ operations.

With reference counting, each image is deleted at most once. Therefore, every reference between an image and a layer is processed at most once during the entire removal sequence.

- Time complexity: $O(n + m + t + K + q)$.
- Space complexity: $O(n + m + t + K)$ when requests are read sequentially.

The maximum amount of reclaimed space can reach $2 \cdot 10^{17}$ bytes. Therefore, 64-bit integers are required to store layer sizes and calculate their sum.