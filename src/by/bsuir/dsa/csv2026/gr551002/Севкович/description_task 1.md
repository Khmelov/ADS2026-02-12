# Task: Optimal Routing of New Year's Marketplace Orders

## Background

A large marketplace faces peak demand during the pre-New Year period (December): several million orders are processed daily. Orders are distributed among **sorting centers (SCs)** across Belarus, while deliveries are handled through **regional hubs** and **pickup points**.

The logistics department has agreed in advance with transportation partners on:
- **Capacity constraints** for each transportation route (the maximum number of parcels that can be transported per day).
- **Transportation costs** per parcel for each route (depending on distance, vehicle type, urgency, and December fuel surcharges).

The objective is to determine an optimal transportation plan that:

1. Delivers the entire planned volume of orders, or the maximum possible volume if network capacity is insufficient.
2. **Minimizes the total transportation cost.**
3. Respects the capacity constraints of every transportation route.

---

## Formal Problem Definition

Given a directed graph \(G = (V, E)\), where:

- \(V\) is the set of logistics network nodes:
  - \(s\) — **virtual source** (aggregates all orders),
  - sorting centers (SCs),
  - regional hubs,
  - pickup points / courier stations,
  - \(t\) — **virtual sink** (aggregates all successfully delivered orders).
- \(E\) is the set of transportation routes \((u,v)\), each characterized by:
  - \(c(u,v) \geq 0\) — **capacity** (parcels per day),
  - \(w(u,v) \geq 0\) — **unit transportation cost** (BYN).
- \(F\) — the required delivery volume (number of parcels to be transported from \(s\) to \(t\)).

Find an integer-valued flow \(f: E \to \mathbb{Z}_{\geq 0}\) satisfying:

**Capacity constraints:**

\[
0 \leq f(u,v) \leq c(u,v)
\qquad \forall (u,v)\in E
\]

**Flow conservation:**

\[
\sum_v f(v,u)-\sum_v f(u,v)=
\begin{cases}
-F, & u=s\\
+F, & u=t\\
0, & \text{otherwise}
\end{cases}
\]

**Objective: Minimize the total transportation cost:**

\[
\min \sum_{(u,v)\in E} w(u,v)\cdot f(u,v)
\]

If the required flow \(F\) cannot be achieved, the algorithm must return the maximum feasible flow and its minimum transportation cost.

---

## Sample Input

### Example 1

Network: 1 sorting center → 2 regional hubs → 2 pickup points.

```text
Nodes:
0 = S (source)
1 = Minsk SC
2 = Hub-1
3 = Hub-2
4 = Minsk Pickup Point
5 = Grodno Pickup Point
6 = T (sink)

Edges (u, v, capacity, cost):
0 1 1100 0
1 2  600 15
1 3  500 40
2 4  400 8
2 5  300 30
3 5  500 12
4 6  400 0
5 6  700 0

Required flow F = 1100
```

**Input format:**

```text
7 8 1100
0 1 1100 0
1 2  600 15
1 3  500 40
2 4  400 08
2 5  300 30
3 5  500 12
4 6  400 0
5 6  700 0
```

The first line contains `N M F` — the number of vertices, the number of edges, and the required flow. Each subsequent line contains `u v capacity cost`.

### Example 2 (Realistic-scale network fragment)

```text
Vertices: 214 (SCs, hubs, pickup points, source, sink)
Edges: 1873
F = 4,200,000

Example edges:
0   17  250000  0
17  88  120000 14
17  91   95000 21
88 145  180000  9
...
205 213 900000  0
```

---

## Expected Output for Example 1

**Optimal solution:**

```text
Flow on edges:
0->1 : 1100
1->2 : 600
1->3 : 500
2->4 : 400
2->5 : 200
3->5 : 500
4->6 : 400
5->6 : 700

Total flow: 1100

Total transportation cost:
  600*15 + 500*40 + 400*8 + 200*30 + 500*12
  = 9000 + 20000 + 3200 + 6000 + 6000
  = 44200
```

**Output format:**

```text
flow = 1100
cost = 44200
status = OK
```

### Example of Insufficient Network Capacity

If the required flow is 900 but the network can transport only 700 parcels:

```text
flow = 700
cost = 23400
status = INFEASIBLE
```

---

## Solution Requirements

1. Implement the **Successive Shortest Path (SSP)** algorithm using Johnson's potentials and Dijkstra's algorithm.
2. Implement the solution for graphs with **non-negative path costs**.
3. Correctly handle cases where the required flow \(F\) cannot be achieved: return the maximum feasible flow and its minimum total cost.
4. Output:
   - Total flow.
   - Total transportation cost.
   - Execution status (`OK` or `INFEASIBLE`).