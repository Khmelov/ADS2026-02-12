# CI pipeline time and critical jobs

When a programmer pushes code, the build server (CI) runs a pipeline. It builds the project, runs the tests, checks the code style, builds an image and deploys it to a test server. A pipeline consists of jobs, and some jobs wait for others. For example, tests cannot start until the project is built.

There are always enough free machines, so independent jobs run at the same time. The team wants to know how long the whole pipeline takes and which of its jobs are critical. If a critical job takes even one second longer, the whole pipeline takes longer too. So these are the jobs worth speeding up.

The problem comes from CI practice. In GitLab CI, dependencies are set with the `needs` keyword, and such pipelines have hundreds or thousands of jobs. In project management the same calculation is called the critical path method.

## Rules

1. There are $n$ jobs numbered from $1$ to $n$. Job $i$ takes $t_i$ seconds.
2. There are $m$ dependencies. A dependency `a b` means that job $b$ can start only after job $a$ has finished.
3. A job starts as soon as all the jobs it waits for have finished. A job with no dependencies starts at time $0$.
4. There are infinitely many machines, and jobs do not get in each other's way.
5. The pipeline time $T$ is the moment when the last job finishes.
6. A job is critical if making it $1$ second longer makes $T$ larger.

The dependencies may form a cycle, for example job $2$ waits for $3$ and $3$ waits for $2$. Then the pipeline never finishes. A line `a a` is also a cycle, because the job waits for itself.

## What to output

* If the dependencies contain a cycle, output `-1`.
* Otherwise output the pipeline time $T$ and the number of critical jobs $c$, separated by a space.

## Input format

The first line contains two integers $n$ and $m$.

The second line contains $n$ integers $t_1, t_2, \ldots, t_n$.

Then $m$ lines follow, each with two numbers $a$ and $b$. This means that job $b$ waits for job $a$.

Job numbers do not have to follow the order of dependencies. The same dependency may appear more than once.

## Output format

One line with `-1` or with two integers separated by a space.

## Constraints

* $1 \le n \le 2 \cdot 10^5$, $0 \le m \le 2 \cdot 10^5$;
* $1 \le t_i \le 10^9$;
* $1 \le a, b \le n$;
* $T$ reaches $2 \cdot 10^{14}$, so a 64-bit type is needed (`long` in Java, `long long` in C++);
* time limit 2 seconds, memory limit 256 MB.

## Examples

### Example 1

#### Input
```
6 7
300 200 60 400 150 90
1 2
1 4
1 5
2 6
3 6
4 6
5 6
```

#### Output
```
790 3
```

Job 1 builds the project in 300 seconds, 2 runs unit tests for 200 seconds, 3 checks the style for 60 seconds, 4 runs integration tests for 400 seconds, 5 builds the image in 150 seconds, and 6 deploys it to the test server in 90 seconds. The tests and the image wait for the build, and the deploy waits for everything else.

The build runs from $0$ to $300$. Then the unit tests (until $500$), the integration tests (until $700$) and the image build (until $450$) run at the same time. The style check runs from $0$ to $60$. The deploy waits for the latest of them and runs from $700$ to $790$, so $T = 790$.

Here the critical jobs are 1, 4 and 6. If the unit tests take one second longer, they finish at $501$, the deploy still starts at $700$, and $T$ does not change.

### Example 2

#### Input
```
4 4
60 120 90 30
1 2
2 3
3 4
4 2
```

#### Output
```
-1
```

Job 2 waits for 4, job 4 waits for 3, and job 3 waits for 2. None of them can start first.