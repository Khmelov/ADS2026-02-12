# Palindrome Editor

Alice is developing a text editor with an unusual feature that allows users to check whether a fragment of text is a palindrome.

Initially, the editor contains a string $s$ of length $n$ consisting of lowercase English letters.

You need to process $q$ queries of two types:

- `1 i c` — replace the character at position $i$ with the character $c$.
- `2 l r` — determine whether the substring $s_l s_{l+1} \ldots s_r$ is a palindrome.

A palindrome is a string that reads the same forwards and backwards.

The positions in the string are numbered starting from one. All modifications persist across subsequent queries.

## Input

The first line contains two integers $n$ and $q$ ($1 \leq n, q \leq 2 \cdot 10^5$) — the length of the string and the number of queries.

The second line contains a string $s$ of length $n$ consisting of lowercase English letters.

Each of the following $q$ lines contains a query in one of the following formats:

- `1 i c` ($1 \leq i \leq n$), where $c$ is a lowercase English letter.
- `2 l r` ($1 \leq l \leq r \leq n$).

It is guaranteed that there is at least one query of the second type.

## Output

For each query of the second type, print `YES` on a separate line if the specified substring is a palindrome, and `NO` otherwise.

## Example

### Input

```text
7 7
abacaba
2 1 7
2 1 4
1 2 c
2 1 3
2 2 6
1 6 c
2 1 7
```

### Output

```text
YES
NO
YES
NO
YES
```

## Explanation

Initially, the string `abacaba` is a palindrome, while the substring `abac` is not.

After replacing the second character with `c`, the string becomes `acacaba`. The substring `aca` is a palindrome, while `cacab` is not.

After replacing the sixth character with `c`, the resulting string is `acacaca`, which is a palindrome.