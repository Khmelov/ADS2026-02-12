## Trie (Prefix Tree)

    A **trie** (prefix tree) is a rooted tree whose edges are labeled with characters of the alphabet. Each vertex
    $v$ corresponds to the string formed by the path from the root to $v$.

    To quickly answer how many dictionary words start with a given prefix, when inserting each word $s_i$ into the
    trie we increment a counter `cnt[v]` at every vertex $v$ along the path from the root to the end of the word.
    Then, for any prefix $P$ corresponding to vertex $v$, the number of matching words in the dictionary is `cnt[v]`.

    - **Build time and memory:** $O\left(\sum_{i=1}^{N} |s_i|\right)$ for a small alphabet (such as $26$ lowercase
    Latin letters).
    - **Bottleneck for many queries:** traversing the trie from the root along a string $T$ of length $L$ takes
    $O(L)$ pointer/array hops, which causes frequent cache misses when $Q$ is large.

    ---

    ## Polynomial Hashing

    The **polynomial hash** of a string $S = s_0 s_1 \dots s_{k-1}$ of length $k$ is defined as a polynomial
    evaluated at base $p$ modulo $m$:

    $$h(S) = \left( \sum_{i=0}^{k-1} \text{code}(s_i) \cdot p^{k - 1 - i} \right) \bmod m,$$

    where $\text{code}(c)$ is the numerical code of character $c$ (e.g., $\text{code}(\text{'a'}) = 1, \dots,
    \text{code}(\text{'z'}) = 26$, avoiding zero codes), $p$ is the hash base (usually a prime larger than the
    alphabet size), and $m$ is a large modulus.

    ### Why It Pairs Well with a Trie

    When descending along an edge labeled $c$ from vertex $v$ to vertex $u$, the prefix hash updates in $O(1)$:

    $$h(u) = \big(h(v) \cdot p + \text{code}(c)\big) \bmod m.$$

    After computing hashes for all vertices in the trie, we store the mapping $h(v) \mapsto \text{cnt}[v]$ in a hash
    table. Finding the number of words with prefix $T$ then reduces to computing $h(T)$ and performing a single
    average-$O(1)$ hash table lookup.

    ### Avoiding Collisions

    If the trie has $V$ vertices, by the *birthday paradox*, the probability of a collision under a single modulus $m
    \approx 10^9$ becomes noticeable already around $V \sim 10^4 - 10^5$. To make collisions negligible, we use
    **double hashing** — a pair of independent hashes $(h_1(S), h_2(S))$ with two distinct prime moduli $m_1, m_2$
    (for example, $10^9 + 7$ and $10^9 + 9$), packed into a single $64$-bit integer.

    ---

    ## Updating the Hash During Text Area Edits

    Let the current string in the text area be $T$ of length $L$, and suppose powers $p^0, p^1, \dots, p^{100} \pmod
    m$ are precomputed.

    1. **Character replacement** `3 pos c` ($T[pos]$ changes from $c_{\text{old}}$ to $c_{\text{new}}$):
       The contribution of position $pos$ to the polynomial hash is $\text{code}(T[pos]) \cdot p^{L - 1 - pos}$.
       Thus, the new hash is computed in **$O(1)$**:

       $$h' = \Big(h + \big(\text{code}(c_{\text{new}}) - \text{code}(c_{\text{old}})\big) \cdot p^{L - 1 - pos}\Big)
       \bmod m.$$

    2. **Insertion** (`1 pos c`) and **deletion** (`2 pos`):
       Shifting the suffix $T[pos \dots L-1]$ changes the powers of $p$ for all characters to the right of $pos$.
       - **Simple approach — $O(L - pos)$:** since $L \le 100$, we can simply recompute the hash starting from
       position $pos$ (keeping the prefix hash up to $pos$) — at most $100$ fast arithmetic operations on a local
       array without touching the trie.
       - **Asymptotically faster approach — $O(\log L)$:** maintain $T$ in a segment tree or an implicit treap,
       storing the substring hash at each node.

    If $T$ becomes empty after an operation ($L = 0$), the answer is the total number of words $N$.