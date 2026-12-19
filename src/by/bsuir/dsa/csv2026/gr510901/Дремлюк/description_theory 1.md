# Disjoint Set Union with Potentials

Suppose the second satellite's clock is $5$ nanoseconds ahead of the first satellite's clock, while the third satellite's clock is $3$ nanoseconds ahead of the second one. The time difference between the first and third satellites is therefore $5+3=8$ nanoseconds.

However, if a new measurement indicates that this difference is $15$ nanoseconds, a contradiction occurs. How can such situations be detected efficiently when processing a large number of measurements?

Satellites can be represented as graph vertices and measurements as weighted edges. To determine the time difference between two vertices, we can find a path between them and sum the edge weights, taking the traversal direction into account.

The drawback of this approach is the need to traverse the graph repeatedly for each query.

## DSU with Potentials

To process queries efficiently, we use a modified version of the *Disjoint Set Union* (DSU) data structure.

In addition to storing the parent of each vertex, we maintain its *potential*, which represents the difference between the clock readings of the vertex and its parent.

$$
w_v = x_v - x_{p_v}
$$

Here, $x_v$ is the clock offset of satellite $v$, and $p_v$ is its parent.

The potential of each tree root is zero.

During path compression, potentials are accumulated. Consequently, after finding the root, the potential of a vertex equals its offset relative to the component root.

## Processing Measurements

Suppose a new measurement $x_b-x_a=d$ is received.

If vertices $a$ and $b$ belong to the same connected component with root $r$, then:

$$
\begin{aligned}
w_a &= x_a-x_r \\
w_b &= x_b-x_r \\
w_b-w_a &= x_b-x_a
\end{aligned}
$$

Therefore, checking whether $w_b-w_a=d$ is sufficient to verify the consistency of the new measurement.

If the vertices belong to different components, the components must be merged. Let $r_a$ and $r_b$ denote their respective roots.

When attaching $r_b$ to $r_a$, we obtain:

$$
\begin{aligned}
x_b-x_a &= d \\
(x_{r_b}+w_b)-(x_{r_a}+w_a) &= d \\
x_{r_b}-x_{r_a} &= d+w_a-w_b
\end{aligned}
$$

Thus, the potential of the attached root is:

$$
w_{r_b}=d+w_a-w_b
$$

If the attachment direction is reversed, the sign of the potential is reversed.

## Correctness

The main invariant of the data structure is that the sum of potentials along the path from a vertex to its root equals the difference between their offsets.

Path compression preserves this invariant, while merging components establishes a new relationship and preserves all previously accepted measurements.

If two vertices belong to different components, their relative offset cannot be determined because each component can be shifted independently in time.

## Complexity

Two optimizations are used to improve DSU performance:

* Path compression.
* Union by size.

The amortized complexity of a single operation is $O(\alpha(N))$, where $\alpha(N)$ is the inverse Ackermann function.

The total time complexity is:

$$
O(N+Q\cdot\alpha(N))
$$

The space complexity is $O(N)$.