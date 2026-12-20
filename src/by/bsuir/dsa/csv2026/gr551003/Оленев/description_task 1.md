# Clans in an Online Game

An online game has `n` players numbered from `1` to `n`. Initially, every player is alone in their own clan. Players can form alliances: when player `u` joins the clan of player `v`, their clans merge into one.

You must process five types of queries:

- `join u v` — players `u` and `v` are now in the same clan (clans are merged);
- `size u` — how many players are in the clan of player `u`;
- `same u v` — `YES` if `u` and `v` are in the same clan, otherwise `NO`;
- `max` — the size of the largest clan;
- `count` — how many clans exist right now.

## Input

First line: `n` and `m` — number of players and number of queries.

Next `m` lines, each is one query:

```text
join u v
size u
same u v
max
count