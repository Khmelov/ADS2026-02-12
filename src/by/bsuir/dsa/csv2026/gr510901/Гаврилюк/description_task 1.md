## Model and Invariant

The problem reduces to finding the **minimum value `X`** (the maximum sum per worker) such that the array can be partitioned into **`≤ K`** contiguous subarrays, where the sum of each does not exceed `X`.

### Key Invariant
The key invariant for applying **Binary Search on the Answer**:
> If we can partition the array into `≤ K` parts with a maximum sum of `X`, we can definitely do it for any `Y > X`. 

The check function is **monotonic**.

---

## Check Algorithm (Greedy Check)

For a fixed `X`, we greedily iterate through the array from left to right, accumulating the sum.

1. As soon as adding the next element exceeds `X`, we **"cut"** the current segment.
2. Start a new segment and increment the worker counter.
3. If the final number of segments is `≤ K`, the limit `X` is **feasible**.
