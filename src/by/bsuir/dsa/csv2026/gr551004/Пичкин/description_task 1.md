Finding Duplicate Strings Using Hashing

Problem Statement

You are given a collection of N strings consisting of lowercase Latin letters.

Your task is to determine which strings occur more than once in the collection.

To solve the problem efficiently, you must use string hashing. A hash value is calculated for each string to allow fast comparisons and identification of possible matches.

If two strings have the same hash value, the original strings must also be compared to avoid errors caused by hash collisions.

Print all duplicate strings in the order of their first appearance in the input. Each duplicate string must be printed only once.

If there are no duplicate strings, output -1.

Input

The first line contains an integer N — the number of strings.

The next N lines contain strings consisting of lowercase Latin letters.

Output

Print all strings that occur more than once, ordered by their first appearance.

If there are no duplicate strings, output -1.

Constraints

* 1 ≤ N ≤ 100,000;
* The length of each string is between 1 and 1,000 characters.
* Strings contain only lowercase Latin letters.

Example 1

Input:

6
apple
banana
orange
apple
grape
banana

Output:

apple
banana

Example 2

Input:

5
cat
dog
bird
fish
horse

Output:

-1

Example 3

Input:

7
hello
world
hello
test
world
hello
test

Output:

hello
world
test