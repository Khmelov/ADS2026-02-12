# Text Area Autocomplete

    **Time limit:** 2.0 seconds
    **Memory limit:** 512 MB

    ---

    ## Problem Statement

    You are developing an instant search engine for a text editor. The system dictionary stores a collection of $N$
    words $s_1, s_2, \dots, s_N$ consisting of lowercase Latin letters (duplicate words may appear in the dictionary
    — each occurrence is counted as a separate word).

    The user has a **text area** containing the current string $T$. Initially, the text area is empty ($T =
    \text{""}$). The user sequentially performs $Q$ editing operations on the string $T$. Three types of operations
    are supported (character indexing in $T$ is $0$-based):

    1. `1 pos c` — **Insert**: insert character $c$ at index $pos$ ($0 \le pos \le |T|$). All characters originally
    at indices $\ge pos$ are shifted one position to the right.
    2. `2 pos` — **Delete**: if a character exists at index $pos$ in $T$ ($0 \le pos < |T|$), delete it; all
    characters to the right of $pos$ are shifted one position to the left. If $pos \ge |T|$, the operation is ignored
    and $T$ remains unchanged.
    3. `3 pos c` — **Replace**: if a character exists at index $pos$ in $T$ ($0 \le pos < |T|$), replace it with
    character $c$. If $pos \ge |T|$, the operation is ignored and $T$ remains unchanged.

    After **each** operation, output a single integer — the number of words $s_i$ in the dictionary ($1 \le i \le N$)
    for which the current string $T$ is a **prefix** (in particular, when $T$ is empty, it is a prefix of all $N$
    words).

    ---

    ## Input Format

    - The first line contains two integers $N$ and $Q$ ($1 \le N \le 2 \cdot 10^5$, $1 \le Q \le 5 \cdot 10^5$) — the
    number of words in the dictionary and the number of editing operations.
    - The next $N$ lines each contain a non-empty word $s_i$ ($1 \le |s_i| \le 100$) consisting of lowercase Latin
    letters (`a`–`z`).
    - The next $Q$ lines describe the operations in one of the following three formats:
      - `1 pos c` ($0 \le pos \le 100$, $c \in [\text{'a'}, \text{'z'}]$);
      - `2 pos` ($0 \le pos \le 100$);
      - `3 pos c` ($0 \le pos \le 100$, $c \in [\text{'a'}, \text{'z'}]$).

    It is guaranteed that at any point in time the length of the text area $|T|$ does not exceed $100$ characters,
    and for type `1` operations $0 \le pos \le |T|$ always holds.

    ---

    ## Output Format

    Print $Q$ integers (one per line) — the answer after each of the $Q$ operations.

    ---

    ## Example

    ### Input
    ```text
    5 11
    apple
    app
    application
    banana
    band
    1 0 a
    1 1 p
    1 2 p
    1 3 l
    3 1 b
    2 1
    1 1 p
    2 0
    2 0
    2 0
    2 0

  Output

    3
    3
    3
    2
    0
    0
    2
    0
    0
    0
    5

  Explanation

  Initially, T = "".

  1. 1 0 a → T = "a". Matching words: apple, app, application — 3.
  2. 1 1 p → T = "ap". Matching words: apple, app, application — 3.
  3. 1 2 p → T = "app". Matching words: apple, app, application — 3.
  4. 1 3 l → T = "appl". Matching words: apple, application — 2.
  5. 3 1 b → T = "abpl". No matching words — 0.
  6. 2 1 → T = "apl". No matching words — 0.
  7. 1 1 p → T = "appl". Matching words: apple, application — 2.
  8. 2 0 → T = "ppl". No matching words — 0.
  9. 2 0 → T = "pl". No matching words — 0.
  10. 2 0 → T = "l". No matching words — 0.
  11. 2 0 → T = "". An empty string is a prefix of all 5 words — 5.