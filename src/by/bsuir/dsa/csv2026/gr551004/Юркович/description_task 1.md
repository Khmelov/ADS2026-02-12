# Quantum Bracket Balance

A quantum register stores a string $S$ of length $N$ consisting only of characters `L` (left pulse, representing an opening bracket) and `R` (right pulse, representing a closing bracket).

A sequence of pulses is called **balanced** if every `L` can be uniquely matched with an `R` to its right, leaving no unmatched characters.

You are given $M$ operations of two types:
* `U i` — invert the character at 1-based position $i$ ($1 \le i \le N$): change `L` to `R` or `R` to `L`.
* `Q l r` — find the **maximum length** of a balanced subsequence that can be formed from the substring $S[l \dots r]$ (1-based indexing) by deleting zero or more characters.

### Input Format
All input is provided on a **single line** separated by spaces:
`S M op_1 op_2 ... op_M`

where:
* $S$ is the initial string of `L` and `R` characters ($1 \le \vert{}S\vert{} \le 10^5$);
* $M$ is the number of operations ($1 \le M \le 10^5$);
* each operation is either `U i` or `Q l r` ($1 \le l \le r \le \vert{}S\vert{}$).

### Output Format
Print the answers to all `Q` queries in order, separated by spaces on a single line.

### Example
**Input:**
`LRLR 4 U 2 Q 1 4 U 3 Q 1 4`

**Output:**
`2 4`