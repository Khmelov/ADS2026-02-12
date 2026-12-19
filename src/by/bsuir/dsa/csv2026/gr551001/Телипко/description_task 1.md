# Top Tracks for a Period

A listening statistics service keeps, for a music label, a log of plays of the label's tracks: which track played and for how many seconds. The widgets of the label's analytics dashboard show the top tracks for an arbitrary period ("from March to June", "over the last year", "all time"), while new records keep arriving as long as the dashboard is open.

Recounting the whole period for every request is not an option: the log holds up to $2 \cdot 10^5$ records, there are up to $10^5$ requests, and a naive count performs about $10^{10}$ operations. Ready-made monthly tops do not help either: a track that is sixth every month can turn out to be first for the year.

Process a stream of commands of two kinds:

- `+ t s d` — a record with timestamp $t$ arrived: track number $s$ played for $d$ seconds;
- `? a b` — print the top 5 tracks for the period from $a$ to $b$ inclusive, that is, over the records with $a \le t \le b$ that arrived **before** this request.

Track $x$ ranks above track $y$ if:

1. $x$ has more records in the period;
2. with an equal number of records, the total time $d$ over the records of $x$ in the period is larger;
3. with equal time as well, $x$ has a smaller number.

The order is total, so the answer is unique.

We assume that:

- the timestamp $t$ is the moment the server received the record, in seconds, not the start of the play; the server processes records one by one, so the values of $t$ in `+` commands do not decrease, and several records may have the same $t$;
- a record lasts at most one day: a track on repeat can play for hours;
- a record that arrives after a request does not affect its answer, even if its $t$ falls into the period.

## Input format

The first line contains the number of commands $M$. Each of the next $M$ lines contains one command in the form `+ t s d` or `? a b`.

## Output format

For each `?` command print, on a separate line, the track numbers of the top separated by spaces, from first place to last. If the period has fewer than five tracks, print all of them. If the period has no records at all, print `-1`.

## Constraints

- $1 \le M \le 3 \cdot 10^5$;
- at most $2 \cdot 10^5$ commands `+` (there may be none), from $1$ to $10^5$ commands `?`;
- $0 \le t \le 10^9$, the values of $t$ in `+` commands do not decrease in input order;
- $1 \le s \le 10^5$, $1 \le d \le 86\,400$;
- $0 \le a \le b \le 10^9$;
- all numbers in the input are integers.

Time limit is 15 seconds, memory limit is 256 MB.

## Example

Input:

```
10
+ 1 1 200
+ 2 2 180
+ 3 1 30
+ 4 3 240
+ 5 2 180
? 1 5
? 3 4
+ 6 3 100
? 4 6
? 7 9
```

Output:

```
2 1 3
3 1
3 2
-1
```

## Example explanation

- Period $[1, 5]$: tracks 1 and 2 have two records each, but track 2 played longer ($360$ seconds against $230$); track 3 has one record.
- Period $[3, 4]$: tracks 1 and 3 have one record each, track 3 played longer ($240$ against $30$).
- Period $[4, 6]$: the record with timestamp $6$ arrived before the request, so track 3 has two records and track 2 has one.
- Period $[7, 9]$ has no records.
