# Printer Changeovers Between Shipments

Two packing stations share one printer. Station $A$ uses one label format and station $B$ uses another. Each station prints its batches in the order in which the boxes arrive. A warehouse worker changes rolls between inbound deliveries. If a print job occupies the printer throughout a changeover window, the other station's labels may miss a shipment.

Both queues are known at time $0$. Each job gives the batch's print duration $p$ and deadline $d$. The printer performs one operation at a time. Printing and changing rolls run without interruption, start at integer times, and may run back to back. Printing requires the correct roll. The order within each queue is fixed, and the two queues may be interleaved.

A roll change takes $S$ minutes. It can start at time $t$ if a window $[L_j,R_j]$ satisfies $L_j\le t$ and $t+S\le R_j$. A free printer can wait or change rolls in advance. Both rolls are available and neither needs replacement because of material consumption. Either roll may remain loaded after the final print job.

Find the earliest finish time for both queues, with every job finishing at or before its deadline. The number of interleavings grows rapidly with queue length, and the schedule must be ready before work starts.

## Input

- The first line contains integers $N$, $M$, $K$, and $S$, followed by a character $X$. These are the sizes of queues $A$ and $B$, the number of windows, the changeover duration, and the initial roll (`A` or `B`).
- The next $N$ lines list station $A$ jobs in print order, followed by $M$ lines for station $B$. Each line contains two integers $p$ and $d$. Deadlines may repeat and may appear in any order.
- The final $K$ lines contain integers $L_j$ and $R_j$. Windows are sorted by start time and separated by positive gaps. Durations are in minutes, and times are measured from $0$.

## Constraints

- $0\le N,M,K\le 250$.
- $1\le S,p\le 10^9$, $0\le d\le 10^{15}$.
- $0\le L_j<R_j\le 10^{15}$ for $1\le j\le K$.
- $R_j<L_{j+1}$ for $1\le j<K$.

## Output

Print one integer, the minimum finish time. If meeting every deadline is impossible, print `-1`. If both queues are empty, print `0`. The answer can exceed the range of a 32-bit integer.

## Example

**Input**

```text
1 1 3 2 A
6 11
1 12
0 2
3 5
12 14
```

**Output**

```text
11
```

Printing job $A$ first leaves minutes $12$ through $14$ for the next possible change. Job $B$ finishes at minute $15$, past its deadline of $12$. To start with $B$, change rolls from $0$ to $2$, print $B$ by $3$, reload roll $A$ by $5$, and finish at minute $11$. This is the earliest finish for that order because it needs both print jobs and two roll changes.
