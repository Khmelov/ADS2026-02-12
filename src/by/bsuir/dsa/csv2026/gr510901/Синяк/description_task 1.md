# Installation of Packages with Dependencies

When deploying a software environment, a specific set of packages must be installed. Some packages rely on functionality provided by other components, so all required dependencies must be installed before the package itself can be installed.
The system receives a list of available packages and information about their dependencies. Your task is to prepare an installation plan for package $1$, including all components required for its correct operation.
The plan must respect all dependency requirements, provide a valid installation order, and determine the minimum time needed to complete the entire process when parallel installation is allowed.
To ensure reproducibility, the system must generate a unique plan according to a fixed package selection rule.

---

### Assumptions

1. Installing each package takes exactly $1$ unit of time.
2. Any number of packages can be installed simultaneously, provided that their dependency requirements are satisfied.
3. A package can only start installing after all its direct dependencies have been fully installed.
4. Only packages required for package $1$ must be installed, including all direct and indirect dependencies. All other packages must be excluded from the installation plan.
5. If a package required for installing package $1$ has a self-dependency, the system must report an error. Self-dependencies of packages that are not required must be ignored.
6. The system must produce the unique lexicographically smallest valid installation order.

---

### Input Format

The first line contains two integers separated by a space:

- $N$ ($1 \le N \le 2 \cdot 10^5$) — the total number of available packages.
- $M$ ($0 \le M \le 4 \cdot 10^5$) — the number of dependency rules.

Each of the next $M$ lines contains two integers:

- $a_i$ and $b_i$ ($1 \le a_i, b_i \le N$) — a rule stating that package $a_i$ requires package $b_i$ to be installed first.

The list of dependency rules may contain duplicates and self-dependencies ($a_i = b_i$).

---

### Output Format

If package $1$ and all its required dependencies cannot be installed due to cyclic dependencies, output a single number:

`-1`

Otherwise, output two lines:

1. The first line must contain two integers $K$ and $T$, separated by a space:
    - $K$ — the total number of packages to be installed, including package $1$.
    - $T$ — the minimum time required to complete the entire installation process with maximum possible parallelism.

2. The second line must contain exactly $K$ integers separated by spaces, representing the lexicographically smallest valid sequential installation order.

The second line must end with exactly one newline character, with no additional blank lines.

---

### Constraints

- Time limit: $2.0$ seconds.
- Memory limit: $256$ MB.

---

### Examples

#### Example 1

**Input:**
```text
6 7
1 2
1 3
2 4
3 4
4 5
6 1
3 5
```

**Output:**
```text
5 4
5 4 2 3 1
```

**Explanation:**

Package $6$ depends on package $1$. However, package $6$ is not required to install package $1$. Therefore, package $6$ must not be installed and does not affect the result.

The installation proceeds as follows:

- At time $1$, package $5$ is installed (it has no dependencies).
- At time $2$, package $4$ is installed (it depends on package $5$).
- At time $3$, packages $2$ and $3$ become available for installation simultaneously (both depend on package $4$). In the sequential installation order, package $2$ must be selected first because it has the smaller number, followed by package $3$.
- At time $4$, the target package $1$ is installed (it depends on packages $2$ and $3$).

Thus, the minimum parallel installation time is $T = 4$. The unique lexicographically smallest installation order is `5 4 2 3 1`.

#### Example 2

**Input:**
```text
3 3
1 2
2 3
3 2
```

**Output:**
```text
-1
```

**Explanation:**

Package $1$ depends on package $2$. Package $2$ depends on package $3$, while package $3$ also depends on package $2$.

This creates a cyclic dependency between packages $2$ and $3$, both of which are required to install package $1$.

Therefore, installation is impossible, and the output is `-1`.