# Brief theory

## Event model

Convert each job $i$ into two events: $(s_i,+m_i)$ for reserving memory and $(e_i,-m_i)$ for releasing it. Sort the $2N$ events by time and process them in groups with equal timestamps. Let $u_1<u_2<\ldots<u_h$ be the distinct event timestamps.

For each timestamp $u$, sum all its changes into $\Delta(u)$, then add this value to the current reservation $r$. Only after processing the entire group, compare $r$ with the best value $P$. On a strict improvement, set $P=r$ and $T=u$. On equality, leave the answer unchanged.

## Invariant and correctness

Before the first event, $r=0$, since no job has started. After processing all events through timestamp $u_j$, the invariant is

$$r=\sum_{i:\,s_i\le u_j}m_i-\sum_{i:\,e_i\le u_j}m_i=R(u_j).$$

Moving to the next timestamp adds the reservations of all jobs starting at that time and subtracts the reservations of all jobs ending at that time. Thus, the invariant is preserved. Grouping equal timestamps ensures that comparisons never use an intermediate sum that could count both a job that has already ended and a job that has just started.

Between consecutive timestamps $u_j$ and $u_{j+1}$, the reservation does not change: $R(t)=R(u_j)$ for $u_j\le t<u_{j+1}$. Before the first event and after the last event, the reservation is zero. Since at least one job has a positive reservation and duration, the global maximum is positive and is first reached at an event timestamp.

The algorithm examines every such timestamp in increasing order. After each group, $P$ equals the maximum reservation among the timestamps processed so far, and $T$ is the earliest timestamp of that maximum. The strict comparison preserves the earliest answer on equality. Therefore, after the last group, the required $P$ and $T$ have been found.

## Complexity

Creating events takes $O(N)$ time, sorting takes $O(N\log(N+1))$, and scanning the events takes $O(N)$. The total time complexity is $O(N\log(N+1))$ (commonly written as $O(N\log N)$). The event array requires $O(N)$ space; the scan itself uses $O(1)$ auxiliary space, and the sorting stack in a typical `std::sort` implementation uses $O(\log(N+1))$. A naive algorithm checking all jobs at each of at most $2N$ distinct timestamps would take $O(N^2)$ time.

Use 64-bit integers: timestamps reach $10^{18}$, and the sum of reservations reaches $2\cdot10^{17}$ bytes. Neither a group's total change nor the current reservation exceeds the signed 64-bit integer range.
