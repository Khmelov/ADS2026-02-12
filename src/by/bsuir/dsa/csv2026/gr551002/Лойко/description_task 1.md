# Instant Search Query Autocomplete

When a user types into the search bar of a marketplace or web browser, the backend must instantaneously suggest the most relevant autocomplete candidate on every keystroke—specifically, a historical search query starting with the typed prefix.

In a naive implementation, for each prefix entered by a user, the server scans all \(N\) dictionary strings to check whether they start with the given prefix. With a dictionary of \(N = 10^5\) popular queries and a load of \(Q = 10^5\) keystrokes per second, this approach requires \(O(N \cdot Q \cdot L)\) operations, violating response latency SLAs and causing UI timeouts.

You need to design an autocomplete index that preprocesses a dictionary of historical queries and answers a stream of prefix queries in time linear solely in the length of the typed prefix.

## Formal Statement

You are given a dictionary of \(N\) pairwise distinct non-empty strings \(s_1, s_2, \dots, s_N\). Each string \(s_i\) is associated with an integer \(w_i\) representing its popularity (the number of times users searched for this query in the past).

Next, you are given \(Q\) independent prefix queries \(p_1, p_2, \dots, p_Q\). For each prefix \(p_j\), find a string \(s_i\) from the dictionary such that:
1. \(p_j\) is a prefix of \(s_i\) (in particular, if \(p_j = s_i\), the condition holds).
2. Among all matching strings, the popularity \(w_i\) is maximized.
3. In case of a tie in maximum popularity \(w_i\), choose the lexicographically smallest string (according to standard ASCII character order).

If no string in the dictionary starts with \(p_j\), output -1.

Model Assumptions:
* All dictionary strings and prefixes consist exclusively of lowercase English letters (a`–`z) and the underscore character (_).
* Real-time updates to the dictionary are not required: the index is built once from a static log dump.

## Input Format

The first line contains two integers \(N\) and \(Q\) (\(1 \le N, Q \le 10^5\)) — the number of words in the dictionary and the number of prefix queries.

The next \(N\) lines describe the dictionary. Each line contains a string \(s_i\) and an integer \(w_i\) (\(1 \le w_i \le 10^{12}\)), separated by a single space. It is guaranteed that all strings \(s_i\) in the dictionary are pairwise distinct.

The next \(Q\) lines each contain a single non-empty string \(p_j\) — a prefix query.

It is guaranteed that the total length of all dictionary strings \(\sum_{i=1}^{N} \vert{}s_i\vert{}\) does not exceed \(5 \cdot 10^5\), and the total length of all prefix queries \(\sum_{j=1}^{Q} \vert{}p_j\vert{}\) also does not exceed \(5 \cdot 10^5\).

## Output Format

Print \(Q\) lines. On the \(j\)-th line, print the best autocomplete suggestion for prefix \(p_j\), or -1 if no matching string exists in the dictionary.

## Constraints

* \(1 \le N, Q \le 10^5\)
* \(1 \le w_i \le 10^{12}\) (note that popularity values can exceed the maximum limit of a 32-bit signed integer)
* \(\sum_{i=1}^{N} \vert{}s_i\vert{} \le 5 \cdot 10^5\)
* \(\sum_{j=1}^{Q} \vert{}p_j\vert{} \le 5 \cdot 10^5\)
* Time limit: 1.5 seconds
* Memory limit: 256 MB

## Example

### Input
6 6
notebook 150
notepad 200
note 200
notification 80
notice 120
keyboard 300
not
note
noti
k
mouse
notebook

### Output
note
note
notice
keyboard
-1
notebook

### Explanation
* For the prefix not, matching candidates are note ($200$), notepad ($200$), notebook ($150$), notice ($120$), and notification ($80$). The maximum popularity is $200$ (note and notepad). Since note is lexicographically smaller, it is chosen.
* For the prefix note, candidates are note ($200$), notepad ($200$), and notebook ($150$). The best match is note.
* For the prefix noti, candidates are notice ($120$) and notification ($80$). notice is chosen.
* For the prefix mouse, there are no matching words in the dictionary, so -1 is printed.