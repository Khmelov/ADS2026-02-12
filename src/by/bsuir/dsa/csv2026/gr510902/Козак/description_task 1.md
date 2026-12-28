# The Concert That Wouldn't Fit

During rehearsal, the lighting console ran out of memory before it could store the concert finale.

The editor records the state of all spotlights at regular time intervals. With a recording interval of one millisecond, even a single second of unchanged lighting produces a thousand identical records.

The director selects segments of the show for export. A larger recording interval requires less memory. However, if a flash is synchronized with a drumbeat, moving it by even one millisecond is unacceptable.

## Problem

An event is a moment when the lighting changes. Simultaneous changes have already been combined into a single event.

You are given $N$ events with integer timestamps $t_1, t_2, \ldots, t_N$ in strictly increasing order.

Each of the $Q$ queries consists of two integers $l$ and $r$ and selects all events from index $l$ through index $r$, inclusive.

Each segment has its own recording grid. The first record is made exactly at time $t_l$, and subsequent records are made at a constant interval $d$:

$$
t_l,\ t_l+d,\ t_l+2d,\ \ldots,\ t_r.
$$

Find the **largest positive integer recording interval $d$** in milliseconds such that every event in the selected segment lies on the recording grid.

The lighting state may be repeated between events. Rounding timestamps is prohibited.

## Input

- First line — $N$ and $Q$.
- Second line — $N$ timestamps.
- Next $Q$ lines — query boundaries $l,r$.

## Constraints

- $2\le N\le200000$
- $1\le Q\le1000000$
- $0\le t_1<\dots<t_N\le10^{12}$
- $1\le l<r\le N$

## Output

Print the maximum recording interval in milliseconds for each query on a separate line.

## Sample Input

```
5 4
100 140 200 240 300
1 5
2 3
2 4
4 5
```

## Sample Output

```
20
60
20
60
```

A detailed explanation of the data structure is available in the article [Sparse Table](https://ru.algorithmica.org/cs/range-queries/sparse-table/) (in Russian).