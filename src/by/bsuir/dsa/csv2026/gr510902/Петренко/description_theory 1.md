## Solution Idea
The problem reduces to finding "gaps" between merged intervals.
If we compared every interval with every other, the complexity would be $O(N^2)$, which would exceed the time limit for $N = 10^5$.

## Algorithm
1. **Sorting:** Sort all intervals by their start time in ascending order. This allows us to process them sequentially. Sorting complexity is $O(N \log N)$.
2. **Merging:** Use variables to store the current merged interval `current_L` and `current_R`. Iterate through the sorted array:
    - If the start of the next interval is less than or equal to `current_R`, they overlap. We simply extend the current interval: `current_R = max(current_R, next_R)`.
    - If the start of the next interval is strictly greater than `current_R`, there is a "gap". We calculate its length (`next_L - current_R`), update the maximum length, and start a new merged interval with the current one.
3. **Result:** After the iteration, output the maximum found gap length.

## Complexity
- **Time:** $O(N \log N)$ due to sorting, the array traversal takes $O(N)$. Total complexity is $O(N \log N)$.
- **Memory:** $O(N)$ to store the array of intervals.