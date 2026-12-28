# The DJ Has Class

The DJ is running late for class. Before leaving, he can pick the first track and set how many tracks will play before the broadcast ends. He also has to choose one tempo for the entire broadcast.

The playlist has $n$ tracks. They play in order, looping back to the first track after the last one. Tracks cannot be skipped or rearranged.

Track $i$ has an artist ID $a_i$ and a tempo range $[L_i, R_i]$ in beats per minute (BPM). Both endpoints are allowed. For example, a track with the range $[118, 122]$ can play at either $118$ or $122$ BPM.

Find the longest run of consecutive tracks that meets both conditions.

- No artist appears twice.
- There is a single integer tempo $T$ such that $L_i \le T \le R_i$ for every track in the run.

If several runs have the same maximum length, choose the one with the smallest starting position.

## Input

The first line contains the number of tracks $n$ ($1 \le n \le 200\,000$).

Each of the next $n$ lines contains three integers $a_i$, $L_i$ and $R_i$, giving the artist ID and the minimum and maximum tempos of track $i$. The tracks are listed in playback order. Equal IDs refer to the same artist.

$$
1 \le a_i \le n, \qquad 40 \le L_i \le R_i \le 240.
$$

## Output

Print two space-separated integers, the starting position and the number of tracks in the chosen run. Positions are numbered from one. Do not print the tempo.

## Example 1

**Input**

```
5
1 118 122
2 121 125
3 124 128
2 116 121
4 120 121
```

**Output**

```
4 3
```

Starting at position $4$, we can play tracks $4, 5, 1$ at $120$ or $121$ BPM. The next track, $2$, has the same artist as track $4$. Starting at position $5$ also gives three tracks, so we choose the earlier start, $4$.

## Example 2

**Input**

```
3
1 118 122
2 121 125
3 124 128
```

**Output**

```
1 2
```

Tracks $1$ and $2$ can play at $121$ BPM, and tracks $2$ and $3$ can play at $124$ BPM. No single tempo works for all three. We choose the first of the two pairs.