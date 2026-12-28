# Guaranteed Cluster Recovery

An orchestrator watches a cluster that can be in one of $n$ states: a replica is lost, the service is degraded, a cache is out of sync, and so on. Some of the states are considered **healthy**.

To repair the cluster, the orchestrator runs actions from a runbook: restart a node, switch the leader, rebuild a replica. The maximum duration of every action is known, but its result is not: a restart may help, change nothing, or make things worse.

The SLA requires a guarantee, not luck. Find the **minimum time within which the cluster can be brought to a healthy state for certain**, even with the most unfavorable outcomes, and the first action to take.

## Model

This is a two-player game on the set of states.

* While the current state $u$ is not healthy, the **orchestrator** chooses one of the actions available in $u$.
* The action takes $w$ units of time.
* Then the **environment** chooses the new state from the list of outcomes of this action. The environment plays in the worst way for the orchestrator and knows its strategy.
* There is no fairness or randomness: the same outcome may occur any number of times in a row.
* The game ends as soon as a healthy state is reached.

The orchestrator sees the current state and may take the whole previous history into account. A time $T$ is guaranteed if there is a strategy under which any behavior of the environment leads to a healthy state within a total time of at most $T$.

## Input

The first line contains four integers $n$, $m$, $g$, $s$: the number of states, the number of actions, the number of healthy states, and the initial state.

The second line contains $g$ distinct numbers of healthy states (the line is empty if $g = 0$).

The next $m$ lines describe the actions. Action number $j$ (numbered from $1$) is given by $u_j$, $w_j$, $k_j$ followed by $k_j$ state numbers: the state in which the action is available, its duration, and its possible outcomes.

States are numbered from $1$. Outcomes within a list may repeat and may be equal to $u_j$. Actions described for healthy states are never used.

## Output

Print two integers separated by a space: the minimum guaranteed time $T$ and the number of the action to start with. If several first actions are suitable, print the smallest number.

* If state $s$ is already healthy, print `0 0`.
* If recovery cannot be guaranteed, print the single number `-1`.

## Constraints

* $1 \le n \le 10^5$
* $0 \le m \le 2 \cdot 10^5$
* $0 \le g \le n$
* $1 \le s \le n$
* $1 \le w_j \le 10^9$
* $k_j \ge 1$, $\sum k_j \le 4 \cdot 10^5$

Time limit: $2$ seconds. Memory limit: $256$ MB.

## Example

Input:

```
3 4 1 1
3
1 1 2 3 2
1 10 1 3
2 3 2 3 1
2 5 1 3
```

Output:

```
6 1
```

## Explanation

State $3$ is healthy. From state $1$, a quick restart (action $1$, time $1$) leads in the worst case to state $2$. There, action $4$ (time $5$) must be chosen: action $3$ is faster, but the environment may return the cluster to state $1$. The total is $1 + 5 = 6$, which is better than a full redeploy taking $10$ (action $2$).
