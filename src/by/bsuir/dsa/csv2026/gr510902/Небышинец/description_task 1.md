# Data Leakage in Neural Network Training

A team is training a neural network to recognize objects in photos. Some photos are used for training and the rest are set aside for testing. If the model has seen an original photo during training, testing it on a cropped or rotated copy can inflate the measured accuracy.

You are given the set membership of $n$ photos and $m$ pairs of photos. Each pair identifies two versions of the same original photo. Links work in both directions and extend along chains. For example, if the pairs $(1,2)$ and $(2,3)$ are given, photos $1$ and $3$ also share an original. Two distinct photos share an original only if they are linked directly or through a chain.

Remove **every** test photo linked to at least one training photo. Leave the training set unchanged. How many test photos must be removed?

## Input

- The first line contains two integers $n$ and $m$.
- The second line contains $n$ integers. The value at position $i$ is $0$ if photo $i$ belongs to the training set and $1$ if it belongs to the test set. Photos are numbered starting at $1$.
- Each of the next $m$ lines contains two integers $u$ and $v$, the IDs of two linked photos.

## Output

Print one integer, the number of test photos to remove. Count each photo once. Print $0$ if no photos need to be removed.

## Constraints

- $1\le n\le 200\,000$, $0\le m\le 200\,000$.
- $1\le u,v\le n$, $u\ne v$. Pairs may repeat, including in reverse order.
- Either set may be empty. If $m=0$, there are no lines of pairs.

## Example 1

**Input**

```text
4 2
0 1 1 1
1 2
2 3
```

**Output**

```text
2
```

Photo $1$ was used for training. Photo $2$ is linked to it directly, and photo $3$ is linked through photo $2$. Remove both. Photo $4$ stays in the test set.

## Example 2

**Input**

```text
5 3
0 0 1 1 1
1 2
3 4
4 5
```

**Output**

```text
0
```

Photos $3$, $4$, and $5$ are linked only to one another. Their group contains no training photos, so all three stay in the test set.