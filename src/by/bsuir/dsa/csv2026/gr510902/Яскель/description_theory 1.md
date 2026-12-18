---
title: Shortest Path Search in a State Space
weight: 2
authors:
- Artyom Yaskel
created: 2026
---

Standard Breadth-First Search (BFS) on a grid has one key limitation: it assumes that valid next moves depend only on the current cell `(r, c)`. Once an object has inertia and its current speed affects the length of the next move, plain BFS breaks down — entering a cell at speed `1` lets you take a sharp turn, while entering the exact same cell at speed `3` inevitably sends you crashing into a wall.

To avoid loops and missing valid trajectories, we expand the definition of a graph vertex. Instead of storing just coordinates `(r, c)`, we represent a state as a triple `(r, c, v)`, where `v` is the car's current speed.

## State and Transition Model

*Rule of thumb:* whenever an object's future moves depend not only on its position but also on extra parameters (speed, direction, energy), include those parameters directly in the state representation.

In our problem, a state is defined by three integers `(r, c, v)`:
- `r`, `c` — current coordinates on an `N x M` grid;
- `v` — current speed from `0` to `V_max` (initially `v = 0` at the start cell).

On each turn, the car spends `1` turn and performs three actions:
1. Chooses a new speed `v_new` from three options: `max(0, v - 1)`, `v`, or `min(V_max, v + 1)`.
2. Chooses any of the `8` directions (horizontal, vertical, or `45`-degree diagonal).
3. Moves `v_new` consecutive steps in the chosen direction.

Since movement follows grid steps, the entire segment is checked in a simple loop from `1` to `v_new`. If any intermediate cell goes out of bounds or hits a wall `0`, the move is discarded. As soon as any step lands on a finish cell `3`, the search terminates immediately.

## Why BFS Works Correctly

> Breadth-First Search always finds the shortest path in a graph where all edges have equal weight.

In our model, every turn costs exactly `1` turn, regardless of whether the car accelerates to `3` cells per turn or slows down to `0`. Therefore, the BFS queue naturally processes states in non-decreasing order of turns taken: first all states reachable in `0` turns, then `1`, then `2`, and so on.

**Visited state invariant.** To prevent infinite loops, we maintain a 3D boolean table `visited[r][c][v]`. The first time we reach cell `(r, c)` with speed `v` in `t` turns, we mark it as visited. Any later path reaching the exact same triple `(r, c, v)` will take at least `t` turns and unlock the exact same future transitions, so exploring it again is redundant.

**Complexity analysis:**
- There are at most `N * M * (V_max + 1)` distinct states.
- From each state, we check up to `3` speeds and up to `8` directions, with segment validation taking up to `V_max` steps.
- Worst-case time complexity is `O(N * M * V_max^2)`, and space complexity is `O(N * M * V_max)`.

### Bonus: The Acceleration Trap

Imagine a straight corridor of length `10` ending in a dead-end wall with a sharp upward turn on the second-to-last cell, and `V_max = 5`. If you ignore inertia and only mark `(r, c)` as visited, the search might rush into the turn cell at speed `4`, only to realize it cannot slow down to `1` in a single turn — the lowest possible speed on the next turn is `3`, crashing straight into the wall. Expanding the state to `(r, c, v)` naturally forces the algorithm to brake ahead of time.