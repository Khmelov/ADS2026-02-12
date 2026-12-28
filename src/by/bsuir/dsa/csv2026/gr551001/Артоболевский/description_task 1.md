# Guess Terenty's Letter

Terenty has chosen a single lowercase English letter $c^*$ (`'a'`–`'z'`). You may send him queries consisting of a non-empty string $s$ of lowercase English letters.

When given a string $s$, Terenty processes it according to the following rules:
1. If the secret letter $c^*$ appears in $s$, Terenty **must remove at least one** occurrence of $c^*$ from $s$.
2. In addition, Terenty may optionally remove **any other** character occurrences from $s$ (even removing all characters), but he **cannot** add new characters or change the relative order of the remaining ones.
3. If the resulting string is empty, Terenty returns `-` (a hyphen). Otherwise, he returns the resulting string.

Your goal is to uniquely determine the secret letter $c^*$ in at most $Q = 10$ queries.

## Interaction Protocol

This is an interactive problem.

* **Query:** print a line of the form `? s`, where $s$ is a non-empty string of lowercase English letters ($1 \le |s| \le 100$), and immediately flush the output buffer (`System.out.flush()`).
* **Query response:** read a single line containing Terenty's response (a non-empty string of remaining letters or `-`).
* **Final answer:** once you know the secret letter $c$, print `! c`, flush the output buffer, and terminate the program. Printing the final answer does not count toward the query limit $Q$.

## Example

Suppose the secret letter is `'k'`:
1. Query: `? abcdefghijklm` $\rightarrow$ response: `bcdfghijlm` (`'k'` is removed by rule 1; `'a'` and `'e'` are optionally removed; returned letters cannot be the secret).
2. Query: `? bdfhjln` $\rightarrow$ response: `bdfjln`.
3. Query: `? acgikmo` $\rightarrow$ response: `acgimo`.
4. Final answer: `! k`.

## Constraints and Notes

* The alphabet consists of the $26$ lowercase English letters `'a'`–`'z'`.
* Query limit: at most $Q = 10$ per test case.
* In Java, make sure to call `System.out.flush()` after every query and read Terenty's response before issuing the next one.