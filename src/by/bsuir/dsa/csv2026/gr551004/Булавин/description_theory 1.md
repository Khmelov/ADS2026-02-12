## Sorting and two pointers

Sort each line's parts by descending score. Only the scores that occur on that line and the threshold `1000000001` need to be considered. For any nonempty selection of parts, the threshold can be raised to the lowest score in the selection while keeping the same parts.

As the threshold drops, add all parts tied at the next score together. For each threshold, record how many defective and non-defective parts are selected. Both counts can only increase as the threshold drops.

Try the first line's thresholds from highest to lowest. For each one, choose the lowest threshold on the second line for which the total number of selected non-defective parts stays within `B`. This gives the highest attainable fraction of detected defects on the second line for the current first threshold. As the first line uses more of the budget, the second pointer only moves toward higher thresholds.

Compare fractions exactly. Let `D1` and `D2` be the total numbers of defective parts and `A1` and `A2` the numbers detected. Rewrite `A1 / D1` and `A2 / D2` with the common denominator `D1 * D2`. Then it is enough to compare `min(A1 * D2, A2 * D1)`. Use `long` for the products.

Once the best fraction is known, choose the highest threshold on each line that reaches it. Starting with any optimal pair, raising both thresholds to these choices keeps both fractions at or above the target. Raising a threshold can only reduce the number of false alarms. This gives the highest thresholds among the optimal pairs.

Sorting takes `O(n log n)` time. The remaining passes take `O(n)` time. The solution uses `O(n)` additional space.