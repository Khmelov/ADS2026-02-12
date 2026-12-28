# Evacuation: The Last Chance

A fire alarm has gone off in a shopping mall. The building plan consists of `n` rooms and `m` corridors. The monitoring system knows where the fire has started and how fast it spreads along the corridors. Some corridors are protected by fire doors: a person can walk through such a corridor, but the fire cannot.

You are in room `s` and do not have to leave immediately, for example because you are helping others. Determine how many minutes after the alarm you can wait and still reach one of the exits.

## Rules

- All corridors are bidirectional.
- A person walks through a corridor in `w` minutes, and the fire spreads along it in `g` minutes.
- At the moment of the alarm (time 0), only the rooms where the fire started are burning.
- You must enter every room, including the starting room and the exit, strictly before the fire reaches it.
- You may wait in any room as long as the fire has not reached it.
- Danger is considered only in rooms, not inside corridors.

## Input

- The first line contains five integers `n`, `m`, `k`, `e`, `s`: the number of rooms, corridors, fire sources, exits, and the starting room.
- Each of the next `m` lines contains four integers `u`, `v`, `w`, `g`: a corridor between rooms `u` and `v`. The value `g = -1` means that the fire cannot spread along this corridor.
- The next line contains `k` distinct numbers of the rooms where the fire started.
- The last line contains `e` distinct numbers of the rooms with exits.

## Output

Print one of the following:

- the maximum integer number of minutes you can wait before you start moving;
- `-1` if you cannot escape even if you leave immediately;
- `SAFE` if you can wait arbitrarily long.

## Constraints

- `2 ≤ n ≤ 200 000`
- `1 ≤ m ≤ 300 000`
- `1 ≤ k, e ≤ n`
- `1 ≤ s, u, v ≤ n`, `u ≠ v`
- `1 ≤ w ≤ 10⁹`
- `g = -1` or `1 ≤ g ≤ 10⁹`

## Example

**Input**

```
5 5 1 1 1
1 2 2 5
2 3 2 5
3 5 2 -1
2 4 3 6
1 5 20 -1
4
5
```

**Output**

```
10
```

**Explanation.** The fire reaches room 1 at minute 11. The shortest path `1 → 2 → 3 → 5` takes 6 minutes but only allows you to wait 3 minutes. If you take the long fireproof corridor `1 → 5` instead, you can leave at minute 10.