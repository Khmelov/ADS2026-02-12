# Garland Brightness Control

## Problem Description

Large Christmas light installations use addressable LED garlands that allow the brightness of individual lighting modules and entire groups of modules to be controlled.

In such systems, the wiring may have a branching structure: several lines extend from the main controller, and each line can split into additional branches. This structure can naturally be represented as a rooted tree.

Each tree node corresponds to an individual lighting module. The main controller is the root of the tree, and every other module is connected to exactly one parent module.

Each lighting module has its own brightness value ranging from 0 to 255.

During the operation of a large garland, it is often necessary to change the brightness of entire branches and retrieve information about their current state. If every command requires traversing all modules in the selected branch, processing a large number of requests becomes too slow.

Your task is to develop an algorithm that efficiently manages the brightness of the garland.

## Problem Statement

The garland is represented as a rooted tree consisting of $N$ nodes numbered from $1$ to $N$. Node $1$ is the root of the tree and represents the main controller.

Each node $i$ has an initial brightness value $a_i$, where $0 \leq a_i \leq 255$.

The subtree of a node $v$ includes node $v$ itself, all its children, and all nodes at subsequent levels.

You must process $Q$ commands of two types:

- `1 v x` — set the brightness of every lighting module in the subtree of node $v$ to $x$.
- `2 v` — calculate the sum of the current brightness values of all lighting modules in the subtree of node $v$.

For each command of the second type, output the calculated sum.

When processing a command of the first type, all previous brightness values in the selected subtree are completely replaced with the new value $x$. All subsequent queries must take these updates into account.

## Input Format

The first line contains two integers $N$ and $Q$ — the number of lighting modules and the number of commands, respectively.

The second line contains $N$ integers $a_1, a_2, \ldots, a_N$ — the initial brightness values of the modules.

The next $N-1$ lines describe the connections between the modules. Each line contains two integers $u$ and $v$, meaning that node $u$ is the direct parent of node $v$.

The following $Q$ lines contain commands of one of the two types:

- `1 v x`, where $v$ is the node number and $x$ is the new brightness value;
- `2 v`, where $v$ is the node whose subtree brightness sum must be calculated.

## Output Format

For each command of type `2 v`, output a separate line containing one integer — the sum of the current brightness values of all nodes in the subtree of $v$.

If there are no commands of the second type, the output must be empty.

## Constraints

- $1 \leq N \leq 2 \cdot 10^5$;
- $1 \leq Q \leq 2 \cdot 10^5$;
- $0 \leq a_i \leq 255$;
- $0 \leq x \leq 255$;
- $1 \leq u,v \leq N$;
- $u \neq v$;
- the given connections form one valid rooted tree with root $1$;
- every node except the root has exactly one parent;
- all commands contain valid node numbers;
- the subtree includes the selected node itself.

A 64-bit integer type must be used to store sums because the total brightness may exceed the range of a 32-bit integer.

## Notes

1. The brightness of each module is an integer from 0 to 255. Fractional values are not used.
2. A brightness update affects every node in the selected subtree, including the selected node itself.
3. Nodes outside the selected subtree retain their current brightness values.
4. The order of connections in the input does not affect the result.
5. The tree depth is not limited in advance. The tree may form a long chain, so the implementation must account for the possibility of reaching the maximum depth.