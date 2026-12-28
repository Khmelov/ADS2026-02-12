# Balancing Load in a Cluster

**Difficulty Level:** Medium
**Topics:** Dynamic Programming, Arrays, Data Structures

---

## Problem Statement

A computing cluster consists of $n$ servers arranged in a row, indexed from $0$ to $n - 1$. The current load on the $i$-th server is given by an integer `load[i]`.

The administrator wants to adjust the server loads into a **non-decreasing** order (`load'[0] <= load'[1] <= ... <= load'[n - 1]`) to distribute traffic more evenly across the nodes.

In a **single operation**, you may select any server $i$ ($0 \le i < n$) and change its load by $1$:
* Increase the load by $1$ (`load[i] + 1`) — the cost of this operation is `incCost`.
* Decrease the load by $1$ (`load[i] - 1`) — the cost of this operation is `decCost`.

Server loads are allowed to become negative (for example, when redirecting traffic from an overloaded node to backup channels).

Return the **minimum total cost** of the operations required to make the array non-decreasing.