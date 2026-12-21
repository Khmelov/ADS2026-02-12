# Freight Route and Mandatory Driver Break Schedule Optimization

A logistics company must deliver cargo from origin hub $S$ to destination hub $T$ along a linehaul corridor, minimizing total delivery time while complying with Hours-of-Service (HoS) rules: continuous driving cannot exceed $D$ seconds, and breaks are allowed only at designated rest areas.

The network is a directed acyclic graph (DAG) with $V$ vertices and $E$ edges. Vertices are junctions/hubs; edge $(u, v)$ has a positive integer weight $w$ — segment travel time in seconds. Each vertex $i$ has an integer $b_i \ge 0$:

- $b_i = 0$: no rest area (breaks forbidden).
- $b_i > 0$: a rest area where a break takes exactly $b_i$ seconds (including entering, parking, and exiting overhead).

Before traversing segment $(u, v)$ with accumulated continuous driving time $t$:

1. If $t + w \le D$, the driver may traverse it without a break, and $t$ becomes $t + w$.
2. If $b_u > 0$, the driver may take a $b_u$-second break before the segment (forced when $t + w > D$ or early when $t + w \le D$). After the break, $t$ resets to $0$, $b_u$ is added to the total time, and the segment can be traversed if $w \le D$.
3. If $b_u = 0$ and $t + w > D$, traversing $(u, v)$ is forbidden.

**Additional conditions:**

- Vertex numbering is arbitrary (an edge may go from a larger to a smaller number).
- $S \ne T$; the driver starts at $S$ with $t = 0$ and takes no break at $S$ even if $b_S > 0$.
- No break is required at $T$ even if $b_T > 0$.
- Every segment is traversed completely; stopping mid-segment is forbidden.
- Edges with $w > D$ may appear in the input but cannot be used in a valid route. Parallel edges are allowed; self-loops are forbidden.

Find a valid route from $S$ to $T$ with minimum total time (travel + breaks). If no valid route exists, output `-1`.

## Input Format

First line: five integers $V\ E\ S\ T\ D$ — number of vertices, number of edges, origin, destination, and maximum continuous driving time in seconds.

Second line: $V$ integers $b_1\ b_2\ \dots\ b_V$ — break durations ($0$ if there is no rest area).

Next $E$ lines: three integers $u\ v\ w$ — segment start, end, and travel time.

## Output Format

If no valid route exists, print `-1`.

Otherwise print three lines:

1. The minimum total delivery time in seconds.
2. $K$ — the number of route vertices, followed by $K$ space-separated vertex numbers $v_1=S, \dots, v_K=T$.
3. $M$ — the number of breaks, followed by $M$ space-separated vertex numbers where breaks are taken, in route order. Print `0` if there are none.

If several optimal routes exist, print any of them.

## Constraints

$2 \le V \le 1000$, $0 \le E \le 20000$, $1 \le S, T \le V$ ($S \ne T$), $1 \le D \le 10^9$, $0 \le b_i \le 10^9$, $1 \le w \le 10^9$, $1 \le u, v \le V$ ($u \ne v$). The graph is a DAG; parallel edges are allowed.

**Limits:** 2 seconds, 256 MB.