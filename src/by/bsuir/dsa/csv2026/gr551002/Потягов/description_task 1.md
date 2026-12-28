# Digital Trail

Vadim created a product and leaked it to a small circle. He gave each person a **unique hash**. Hashes cannot be changed: if person \(A\) passes the file to \(B\), the hash stays the same. Vadim issued each valid hash to exactly one person.

The investigation interviewed \(K\) out of \(N\) suspects. Each gave exactly one testimony: "I got it from person \(P_i\), hash is \(H\)". The set of valid hashes issued by Vadim (node 0) is known.

**A testimony is truthful (and the person is honest) if and only if:**
1. \(H\) is a valid hash.
2. \(P_i = 0\) (Vadim) OR \(P_i\) is among the \(K\) interviewed.
3. If \(P_i \neq 0\), then \(P_i\)'s testimony is truthful and their hash is exactly \(H\).

Otherwise, the person is a liar. 

**Task:** Find the minimum number of liars among the \(K\) people so that after discarding their testimonies, all remaining ones are truthful.

## Input Format
1. Three integers: \(N\) (total suspects, \(1 \le N \le 10^5\)), \(K\) (interviewed, \(1 \le K \le N\)), \(M\) (valid hashes, \(1 \le M \le N\)).
2. \(M\) space-separated strings — valid hashes (alphanumeric, length \(\le 20\)).
3. \(K\) lines in format `ID Source Hash`:
   * `ID` — unique person's ID (\(1 \le ID \le N\)). All \(K\) IDs are distinct.
   * `Source` — \(P_i\) (\(0 \le Source \le N\)). \(0\) means Vadim.
   * `Hash` — the hash presented.

## Output Format
Print a single integer — the minimum number of liars.

## Example
**Input:**
5 4 2
H1 H2
1 0 H1
2 1 H1
3 0 H2
4 2 H2

**Output:**
1

**Explanation:**
1 and 2 are truthful (chain `1->2` with `H1`). 3 is truthful (got `H2` from 0). 4 is a liar because 2 has `H1`, not `H2`.