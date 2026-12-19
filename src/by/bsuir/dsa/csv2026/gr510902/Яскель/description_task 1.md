# Track Route with Inertia

In a paper-and-pencil-style racing game, players can create and load custom tracks. Before a race starts, the game engine validates the track and finds the shortest valid path from start to finish accounting for the car's inertia.

A track is given as an `N x M` grid where each cell is an integer:
- `0` — wall / obstacle (impassable);
- `1` — road;
- `2` — start (track entry);
- `3` — finish (track exit).

The car starts at the start cell with speed `0` in `0` turns. On each turn, the car does the following:
1. Changes speed by `-1`, `0`, or `+1` so that the new speed `v_new` is between `0` and `V_max` inclusive.
2. Chooses any of the `8` directions: horizontal, vertical, or 45-degree diagonal (a single step `(dr, dc)` where `dr` and `dc` are `-1`, `0`, or `1`, not both zero).
3. Moves `v_new` steps in the chosen direction (a displacement vector of `(v_new * dr, v_new * dc)`). If `v_new = 0`, the car stays in place and spends `1` turn.

When moving `v_new` steps, every intermediate cell from step `1` through step `v_new` inclusive is checked. Leaving the `N x M` grid or entering any cell `0` is forbidden: such a turn is invalid. The route succeeds as soon as a turn steps onto a cell `3` (stopping on it is not required).

If start or finish is missing (or not unique), or if no valid path to the finish exists, output `-1`.

## Input

The first line contains three integers: `N`, `M`, and `V_max` (`1 <= N, M <= 50`, `1 <= V_max <= 10`).

Each of the next `N` lines contains `M` integers describing the grid (each value is in `0, 1, 2, 3`).

## Output

Output a single integer: the minimum number of turns to reach cell `3` from cell `2`, or `-1` if no valid path exists.

## Examples

### Example 1

**Input**

```text
3 5 3
0 0 0 0 0
2 1 1 1 3
0 0 0 0 0
```

**Output**

```text
2
```

### Example 2

**Input**

```text
3 4 2
2 0 1 3
1 0 1 1
1 1 1 1
```

**Output**

```text
3
```

### Explanation of Examples

- **Example 1:** start is at `(1, 0)` and finish is at `(1, 4)`. On turn 1, accelerate to speed `1` right to `(1, 1)`. On turn 2, accelerate to speed `2` right through `(1, 2)` and `(1, 3)` — finish `(1, 4)` is reached in `2` turns.
- **Example 2:** going straight right is blocked by wall `0`. Going around below reaches finish `(0, 3)` in `3` turns.