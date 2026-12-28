# Optimal Courier Route

The logistics division of an express delivery service is developing a routing engine that selects the fastest and least congested route through the city for a courier driving a car. The city's road network is represented as a directed graph with `N` intersections (vertices numbered from `1` to `N`) and `M` one-way road segments (edges).

For each road segment, two characteristics are known:
- `l` — the length of the segment in meters;
- `c` — the current congestion level of the road, ranging from `0` (clear) to `10` (heavy traffic jam).

To balance distance and traffic congestion, the cost (effective travel time) of each road segment is calculated using the formula:

`w = l * (10 + c)`

The courier's car starts from the warehouse at vertex `S` and must deliver the order to the customer at vertex `T`. The cost of a path is equal to the sum of the costs `w` of all road segments traversed along the route. If `S = T`, the route cost is `0`, and the route itself consists of a single vertex `S`.

Your task is to determine the minimum total cost of a route from `S` to `T` and reconstruct the optimal route itself. If it is impossible to reach the customer from the warehouse using the roads, output `-1`.

## Input

The first line contains four integers: `N`, `M`, `S`, and `T` (`1 <= N <= 10^5`, `0 <= M <= 2 * 10^5`, `1 <= S <= N`, `1 <= T <= N`) — the number of intersections, the number of one-way roads, the vertex number of the warehouse, and the vertex number of the customer.

The next `M` lines describe the roads — each containing four integers `u`, `v`, `l`, and `c` (`1 <= u, v <= N`, `1 <= l <= 10^6`, `0 <= c <= 10`), representing a one-way road segment from intersection `u` to intersection `v` of length `l` and congestion level `c`. Multiple different roads may exist between the same pair of intersections in the same direction, and roads leading from an intersection to itself are also possible.

## Output

If it is impossible to reach the customer from the warehouse, output a single integer `-1`.

Otherwise, output two lines:
- on the first line — a single integer representing the minimum total cost of a route from `S` to `T`;
- on the second line — a space-separated sequence of intersection numbers from `S` to `T` forming the optimal route (if there are multiple optimal routes, output any of them).

## Examples

### Example 1

**Input**

```text
4 5 1 4
1 2 100 0
2 4 100 0
1 3 80 5
3 4 80 5
1 4 150 8
```

**Output**

```text
2000
1 2 4
```

### Example 2

**Input**

```text
3 2 1 3
1 2 50 2
3 2 40 0
```

**Output**

```text
-1
```

### Explanation of Examples

- **Example 1:** there are three ways to get from `1` to `4`:
  - via intersection `2`: `100 * (10 + 0) + 100 * (10 + 0) = 1000 + 1000 = 2000`;
  - via intersection `3`: `80 * (10 + 5) + 80 * (10 + 5) = 1200 + 1200 = 2400`;
  - directly via edge `(1, 4)`: `150 * (10 + 8) = 2700`.
  The optimal path is `1 -> 2 -> 4` with a total cost of `2000`.
- **Example 2:** all roads lead into intersection `2`, so it is impossible to drive from `1` to `3` along the one-way streets.
