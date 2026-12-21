Model and Invariant
The problem reduces to finding the minimum value XXX (the maximum sum per worker) such that the array can be partitioned into ≤K contiguous subarrays, where the sum of each does not exceed X.The key invariant for applying Binary Search on the Answer: if we can partition the array into ≤K parts with a maximum sum of X, we can definitely do it for any Y>X. The check function is monotonic.
Check Algorithm (Greedy Check)
For a fixed X, we greedily iterate through the array from left to right, accumulating the sum. As soon as adding the next element exceeds X, we "cut" the current segment, start a new one, and increment the worker counter. If the final number of segments is ≤K, the limit X is feasible.
