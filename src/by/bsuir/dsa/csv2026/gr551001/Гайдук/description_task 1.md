---

### 2. Поле «Текст задания в формате MD (английский)»

```markdown
# Bubble sort

Our first approach will be as follows: let $n$ be the length of the array, and we will traverse it from left to right $n$ times, swapping two adjacent elements if the first one is greater than the second.

On each iteration, the maximum element "bubbles up" like a bubble to the end of the array — hence the name.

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