
# Restoring Chat History After a Connection Loss

After a connection loss, only parts of a conversation remain on the device. When the messaging app reconnects, it needs to fetch the missing messages. On a slow connection, each additional request introduces a delay, so it may be worth fetching some messages again.

Consider a snapshot of $n$ messages numbered consecutively from $1$ to $n$ by their position in the chat. The snapshot does not change during recovery.

The device stores $m$ ranges. A range $[l_i,r_i]$ means that all messages from position $l_i$ through position $r_i$, inclusive, are already on the device. No other messages are stored.

One request retrieves any range $[a,b]$ such that $1 \le a \le b \le n$ and $b-a+1 \le k$. Messages already on the device count toward the limit $k$. The app discards duplicates.

Find the minimum number of requests needed to restore all $n$ messages.

## Input

The first line contains three integers $n$, $m$, and $k$, the number of messages, the number of stored ranges, and the maximum number of messages per request.

Each of the next $m$ lines contains two integers $l_i$ and $r_i$. The ranges are given in arbitrary order and may overlap, repeat, or contain one another. If $m=0$, the input consists of the first line only.

## Output

Print one integer, the minimum number of requests. If the entire history is already stored, print $0$.

## Constraints

- $1 \le n \le 10^{12}$
- $0 \le m \le 2 \cdot 10^5$
- $1 \le k \le 10^6$
- $1 \le l_i \le r_i \le n$

## Example

**Input**

    12 4 4
    8 10
    1 2
    5 5
    7 9

**Output**

    2

Messages $3,4,6,11,12$ are missing. Request $[3,6]$ fills two gaps at once, even though message $5$ is already stored. Request $[11,12]$ completes the recovery. One request cannot suffice because five messages are missing and the limit is four.
