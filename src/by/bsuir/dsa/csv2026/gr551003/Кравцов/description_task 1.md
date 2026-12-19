# Path and Topic Template Matching

## Context and statement

An API gateway must route an incoming request to the registered route template that matches its concrete path (e.g. `/api/users/42/orders`). Templates follow the Express/FastAPI style:

- a **literal segment** such as `users`, `orders`, `v1`; allowed characters `[a-zA-Z0-9_.-]`;
- a **parameter** `{name}` matching exactly one non-empty path segment; the identifier is `[a-zA-Z_][a-zA-Z0-9_]*`;
- a **wildcard** `*`, allowed only as the last segment; it matches zero or more remaining segments.

Each template is a string `/seg1/seg2/.../segk`, $k \ge 1$. Each query is a concrete path with the same segmental structure, containing no `{...}` and no `*`.

For every query, output the **highest-priority** template that matches, with priority defined by comparing segments left-to-right:

1. a literal beats a parameter;
2. a parameter beats a wildcard;
3. if the higher-priority branch later fails, backtrack and try the next branch.

Structurally identical templates (differing only in parameter names) are ordered by the lexicographically smallest original string (e.g. `/users/{id}` < `/users/{name}`).

If no template matches, output `404`.

## Input format

- The first line contains the integer $N$ — the number of templates.
- The next $N$ lines contain the templates.
- The next line contains the integer $M$ — the number of queries.
- The next $M$ lines contain the queries.

## Output format

$M$ lines. The $i$-th line contains the original template string selected for the $i$-th query, exactly as it appeared in the input, or `404` if no match exists. No extra spaces or symbols are printed.

## Constraints

- $1 \le N, M \le 2\cdot 10^5$;
- total length of all templates — at most $2\cdot 10^6$ characters;
- total length of all queries — at most $2\cdot 10^6$ characters;
- each segment is at most $20$ characters long;
- path/template depth is at most $50$ segments;
- `*` occurs at most once per template and only as the last segment.

## Assumptions

- No URL-encoding, query strings or fragments; only the path part is considered.
- Paths and templates are non-empty and start with `/`; no empty segments (double slashes).
- Duplicate template strings are treated as a single template.