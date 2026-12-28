# 360 Freeze Frame

A skateboarder's jump is filmed by $k$ cameras placed around a ramp. Editing software shows one frame from each camera in turn, giving viewers the impression that they are circling the skateboarder frozen in midair. The larger the gap between capture times, the more the skateboarder appears to shift as the viewpoint changes.

There are $n$ usable frames of a single jump. All timestamps are in milliseconds on a shared clock. Trying every combination of frames would take too long.

Find the shortest time interval $[L,R]$ that contains at least one frame from each camera. Both endpoints are included. Minimize $R-L$. If several intervals have the same minimum length, choose the one with the smallest $L$.

## Input

The first line contains two integers $n$ and $k$, the number of frames and the number of cameras.

Each of the next $n$ lines contains two integers $t$ and $c$, the timestamp and the camera number. The records are given in arbitrary order. Different cameras may have the same timestamp. Duplicate records are allowed.

## Output

Print two integers $L$ and $R$ separated by a space. If any camera has no usable frames, print $-1$. If all cameras captured a frame at the same time, then $L=R$.

## Constraints

- $0 \le n \le 200\,000$
- $2 \le k \le 120$
- $0 \le t \le 10^{13}$
- $1 \le c \le k$

## Example

Input

```text
7 3
20 2
10 1
18 1
21 3
12 2
17 3
30 1
```

Output

```text
17 20
```

Camera $3$ captured a frame at $17$ ms, camera $1$ at $18$ ms, and camera $2$ at $20$ ms. The time span is $3$ ms. The interval $[18,21]$ also works but starts later. No shorter interval covers all three cameras.