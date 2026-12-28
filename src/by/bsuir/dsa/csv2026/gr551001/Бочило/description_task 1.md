# Reserving Space for Uploads

An upload service writes incoming files to temporary storage. Before accepting a file, the service reserves its entire declared size on one disk. Disks are listed in order of preference: the service tries lower-numbered disks first and uses the others when the preferred disks have insufficient space. Once a file is removed from temporary storage, its reservation can be reused.

With many disks and requests, scanning the disks for each upload becomes a bottleneck. Your task is to reproduce the service's decisions from a log of requests.

Disks are numbered from $1$ to $N$. Disk $i$ initially has $c_i$ bytes available. Operations are numbered from $1$ to $Q$ and processed in input order.

- `1 x` — request $x$ bytes. Choose the **lowest-numbered disk** among those with at least $x$ bytes available. If such a disk exists, subtract $x$ from its available space. The reservation ID is the number of the current operation. If no disk has enough space, the storage state does not change.
- `2 k` — release the reservation created by operation $k$. Return all reserved bytes to the same disk. Operation $k$ is guaranteed to have created a reservation that is still active.

A reservation consumes the entire requested space immediately. A file cannot be split across disks or moved to another disk. Available space changes only through the specified operations.

## Input

The first line contains the integers $N$ and $Q$. The second line contains $N$ integers $c_1,\ldots,c_N$ in disk number order. Each of the next $Q$ lines contains one operation in the format described above.

## Output

For each type $1$ operation, print the number of the chosen disk on a separate line, or $0$ if the reservation cannot be created. Print answers in operation order. Type $2$ operations produce no output. When $Q=0$, the output is empty.

## Constraints

- $1 \le N \le 2 \cdot 10^5$, $0 \le Q \le 2 \cdot 10^5$.
- $0 \le c_i \le 10^{12}$, $1 \le x \le 10^{12}$.
- For a type $2$ operation numbered $j$, $1 \le k < j$.
- Initial capacities and request sizes may repeat. Use 64-bit integers for byte counts and their updates.

## Example

Input

```text
3 8
5 7 4
1 4
1 5
1 4
1 3
2 1
1 3
2 3
1 4
```

Output

```text
1
2
3
0
1
3
```

Every disk can accommodate the first request, so disk $1$ is chosen. After three successful requests, the disks have $1$, $2$, and $0$ bytes available, respectively, so the request for $3$ bytes fails. Operation `2 1` returns $4$ bytes to disk $1$. The next request for $3$ bytes chooses disk $1$ again.