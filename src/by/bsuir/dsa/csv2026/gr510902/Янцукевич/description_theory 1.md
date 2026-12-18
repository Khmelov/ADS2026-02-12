# Rolling Hash

## Why look for old blocks?

The server already has the old version of the file. If one of its blocks appears in the new version, the sender only needs to transmit its block number. The server reads the bytes from its own copy. Inserting or deleting bytes can shift intact blocks, so we check windows starting at different positions in the new file.

Hash the old blocks once and store the results in a hash table. The window hash finds candidate blocks, and a byte comparison confirms an exact match. On a long stretch with no matches, recomputing each window hash from scratch can take $O(MB)$ operations.

## How to update the hash when the window shifts

Adding a byte to a polynomial hash is like appending a digit to a number. Start at zero, multiply the current value by the base $p$, and add the next byte. With $p=100$, the window `10 20 30` gives $102030$.

Now slide the window to `20 30 40`. Subtract the first byte's contribution, $10\cdot100^2$, to get $2030$. Multiply by $100$ to make room for the last byte, then add $40$. The new hash is $203040$. We reuse the contribution of the shared bytes `20 30`.

In general, $h$ is the old hash, $u$ is the outgoing byte, $v$ is the incoming byte, and $w=p^{B-1}\bmod P$ is the precomputed weight of the first byte. The formula removes the contribution of $u$, shifts the weights of the remaining bytes, and adds $v$.

$$
h' = ((h-u\cdot w)\cdot p+v)\bmod P.
$$

The base $p$ determines the positional weights, and $\bmod P$ gives the remainder after division by $P$. This keeps the hash between $0$ and $P-1$. The reference solution uses $P=2^{31}-1$ and signed 64-bit arithmetic for intermediate values. Reduce the difference to a nonnegative remainder before multiplying.

## How to count the answer

Before each check, the hash represents the current window. An equal block will be among the candidates, and comparing bytes rules out false matches. After an exact match, count $B$ reused bytes and compute the hash for the window just past the copied block. Otherwise, slide by one byte using the formula. The answer is $M$ minus the number of reused bytes.

## Complexity

Each window shift takes $O(1)$ time. Copied blocks do not overlap, so verifying successful matches and recomputing hashes after them takes $O(M)$ in total. Two independent hashes reduce unnecessary comparisons. Under the given limits, expected time is $O(N+M)$ and space is $O(N+M)$. In the worst case, collisions can raise the running time to $O(N+M+NM)$.

## Sources

- [Sergey Slotin, “Polynomial Hashing” (in Russian)](https://ru.algorithmica.org/cs/hashing/polynomial/)
- [The rsync technical report](https://rsync.samba.org/tech_report/node2.html)