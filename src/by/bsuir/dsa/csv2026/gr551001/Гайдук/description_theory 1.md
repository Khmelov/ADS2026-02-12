Bubble Sort

Our first approach will be as follows: let $n$ be the length of the array, and we will traverse it from left to right $n$ times, swapping two adjacent elements if the first is greater than the second.

On each iteration, the maximum element “bubbles up” to the end of the array — hence the name.

```cpp
void bubble_sort(int *a, int n) {
    for (int k = 0; k < n; k++)
        for (int i = 0; i < n - 1; i++)
            // compare the element with the next one
            if (a[i] > a[i + 1])
                // swap them if the next one is smaller
                swap(a[i], a[i + 1]);
}

int a[5] = {5, 2, 1, 3, 1};

bubble_sort(a, 5);

for (int i = 0; i < 5; i++)
    cout << a[i] << " ";
```

### Correctness

By induction, one can show that after $k$ steps of the bubble sort algorithm, the last $k$ numbers are always sorted; therefore, the algorithm is correct.

### Complexity

Since we have two nested loops, each performing at most $O(n)$ iterations, and inside each iteration a comparison and a swap take $O(1)$ time, the total running time is at most $O(n^2)$.

### Exercise

The algorithm can be slightly (non-asymptotically) optimized. How should the bounds in the two `for` loops be changed to avoid unnecessary actions?