## Why sort the frames?

Sort the frames by timestamp. All frames captured during any time interval now appear together in the list. We need a *window* of consecutive records that covers all $k$ cameras and minimizes the time between the first and last frames.

In the example, the camera IDs in the interval $[10,18]$ are $1,2,3,1$ in that order. Can we remove the first frame? Yes, because camera $1$ still has a frame at $18$ ms. Removing the next frame as well would leave us without a frame from camera $2$ in this window.

## Sliding window

Add frames on the right. For each camera, count its frames in the window. The **invariant** is that the number of cameras represented equals the number of positive counts. A $0 \to 1$ transition increases this number, and a $1 \to 0$ transition decreases it.

While all $k$ cameras are present, compare the window with the best answer and remove the leftmost frame. We never need to revisit it. We have checked an interval with that start, and a later end cannot make it shorter. Keep the first answer on ties because the start never moves backward. If no window covers all cameras, print $-1$.

## Complexity

Each frame is added once and removed at most once. Including sorting and counter initialization, the algorithm takes $O(n\log(n+1)+k)$ time and $O(n+k)$ space. Use 64-bit integers for timestamps and their differences.