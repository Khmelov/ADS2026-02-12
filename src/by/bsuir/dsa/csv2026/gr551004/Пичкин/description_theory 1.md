Theoretical Background

1. Hashing

Hashing is a technique that transforms input data into a numerical value within a fixed range using a special function called a hash function.

The resulting value is called a hash.

Hashing is widely used for data searching, equality checking, and efficient information storage.

2. Hash Collisions

A hash collision occurs when two different strings produce the same hash value.

Since the number of possible strings is much larger than the number of possible hash values, collisions cannot be completely eliminated.

To avoid incorrectly identifying different strings as identical, the original strings must be compared whenever their hash values match.

3. Solution Algorithm

1. Read the number of strings N.
2. Calculate the hash of each string.
3. Store the hash and the corresponding original string in a hash table.
4. When a matching hash is found, compare the original strings.
5. If a string has already appeared, mark it as a duplicate.
6. Print all duplicate strings in the order of their first appearance.

4. Complexity Analysis

Let N be the number of strings and L be the maximum string length.

* Time complexity: O(N · L) on average.
* Space complexity: O(N · L).

Hashing makes it possible to detect duplicate strings efficiently without comparing every string with every other string.