## Job graph

Draw each job as a point and each dependency `a b` as an arrow from $a$ to $b$. This gives a directed graph. If it has a cycle, the pipeline never finishes. A graph without cycles is called a DAG (directed acyclic graph).

## Step 1. An order without cycles

A topological order is a list of jobs where each job comes after all the jobs it waits for. Kahn's algorithm builds it in three moves.

1. For each job, count how many jobs it waits for.
2. Put all jobs that wait for nobody into a queue.
3. Take a job from the queue and cross out its outgoing arrows. A job that no longer waits for anybody goes into the queue.

If at the end the order does not contain all $n$ jobs, the remaining jobs wait for each other in a circle. That is a cycle, and the answer is `-1`.

A recursive depth-first search also gives a topological order, but on a chain of $2 \cdot 10^5$ jobs it can overflow the stack. Kahn's algorithm uses a queue and does not have this problem.

## Step 2. Earliest start

Go through the jobs in topological order. The earliest start $ES$ of job $b$ is the moment when the last of the jobs it waits for finishes.

$$
ES(b) = \max_{a \to b} \bigl(ES(a) + t_a\bigr), \qquad ES(b) = 0 \text{ if } b \text{ waits for nobody}.
$$

The pipeline time is $T = \max_v \bigl(ES(v) + t_v\bigr)$.

## Step 3. Latest start and slack

Go through the jobs in reverse order. The latest start $LS$ shows when job $a$ can start and still fit into $T$.

$$
LS(a) = \min\Bigl(T, \min_{a \to b} LS(b)\Bigr) - t_a .
$$

The slack of a job is $LS(v) - ES(v)$. The longest path through job $v$ takes exactly $T$ minus its slack. If the job becomes $1$ second longer, this path becomes $1$ second longer too. So $T$ grows only for jobs with zero slack. These are the critical jobs.

Here is how it looks for example 1 from the statement.

| Job | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| $t$ | 300 | 200 | 60 | 400 | 150 | 90 |
| $ES$ | 0 | 300 | 0 | 300 | 300 | 700 |
| $LS$ | 0 | 500 | 640 | 300 | 550 | 700 |
| Slack | 0 | 200 | 640 | 0 | 250 | 0 |

Jobs 1, 4 and 6 have no slack, so the answer is `790 3`.

## Common mistakes

* Finding one longest path and counting the jobs on it. There can be several longest paths, and the critical jobs lie on any of them.
* For a job that nobody waits for, taking its latest finish equal to its earliest finish instead of $T$. Then a short side job wrongly becomes critical.
* Assuming that job numbers already follow the order of dependencies.
* Storing time in a 32-bit type, although $T$ reaches $2 \cdot 10^{14}$.

## Complexity

Time $O(n + m)$, memory $O(n + m)$.