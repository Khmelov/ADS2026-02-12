# Leakage Between Data Splits

Customer records have been divided into a training split and a validation split. One customer may have several records. If the model already saw a customer's record during training, that customer's validation records can inflate its evaluation score.

Initially, each record is in its own group. Then pairs of record numbers belonging to the same customer arrive one at a time. For each pair, merge the **entire groups** that contain the two records. For example, after the pairs `2 3` and `1 2`, records `1`, `2`, and `3` are all in the same group.

A group is **mixed** if it contains both training and validation records. After each pair, report two numbers.

1. The number of validation records across all mixed groups. These are the records to exclude from the model evaluation.
2. The number of mixed groups at that point.

Every record stays in its original split and can participate in later merges. Print a result even when both records in a pair already belong to the same group.

## Input

The first line contains two integers `n m`. The number of records `n` and the number of pairs `m` are each between 1 and 200,000.

The second line contains `n` values, each either `0` or `1`. The value at position `i` gives the split for record `i`. A value of `0` means validation, and `1` means training.

Each of the next `m` lines contains a pair of integers `a b`, the record numbers. Both numbers are from `1` to `n`. Pairs may repeat or appear in reverse order, and `a` and `b` may be equal.

## Output

Print `m` lines, one for each pair in input order. On each line, print the number of validation records across all mixed groups, then the number of mixed groups, separated by a space.

## Example

**Input**

```text
8 7
1 0 0 1 0 0 1 0
2 3
1 2
4 5
3 5
6 8
7 8
1 7
```

**Output**

```text
0 0
2 1
3 2
3 1
3 1
5 2
5 1
```

- After pair `2 3`, the new group contains two validation records, so there are no mixed groups yet. Print `0 0`.
- Pair `1 2` adds training record `1` to that group. Validation records `2` and `3` now need to be excluded. Print `2 1`.
- Pair `4 5` creates a second mixed group, containing one validation record, `5`. There are now three validation records in two mixed groups. Print `3 2`.
- Pair `3 5` merges the two mixed groups. The same three records still need to be excluded, and there is now one mixed group. Print `3 1`.
- Pair `6 8` links two validation records. The result is again `3 1`. Pair `7 8` adds a training record to their group, giving `5 2`. The last pair, `1 7`, joins the mixed groups, giving a final result of `5 1`.
