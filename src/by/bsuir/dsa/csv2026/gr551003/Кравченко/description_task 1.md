# Web Cache Expiration Management

## Context and Problem Statement

A web server uses an in-memory cache to avoid repeatedly querying a database or other external services. Query results are stored in the cache for a limited period of time. This period is called TTL (Time To Live).

Each cache entry contains a unique key, a value, and an expiration time. Once the TTL expires, the entry is considered expired and must not be returned to a client.

As the number of requests grows, a performance problem appears: if every cleanup operation scans all cache entries, its execution time depends on the total size of the cache. With a large number of objects, this causes unnecessary CPU overhead.

Your task is to implement a cache management mechanism that provides fast object lookup and efficient removal of expired entries.

Two data structures must be used:

- **Hash table (`HashMap`)** — stores current entries and provides fast lookup by key.
- **Min-heap (`Min-Heap`)** — stores expiration records in ascending order of expiration time. Therefore, the entry closest to expiration is always at the root of the heap.

When an object with an existing key is updated, its old heap record is not removed immediately. Each new version of an object receives a unique version number. During cleanup, the version stored in the heap is compared with the current version in the hash table. If the versions differ, the heap record is considered stale and must not affect the cache contents.

## Supported Operations

The system must support three operations.

**1. `PUT t key value ttl`**

Insert a new object or update an existing one.

- `t` — operation timestamp.
- `key` — object key.
- `value` — value to store.
- `ttl` — time to live.

The expiration time is calculated as follows:

$$expire = t + ttl$$

If the key already exists, its value and expiration time are replaced. Each `PUT` operation creates a new version of the entry and adds the corresponding expiration record to the min-heap.

The old heap record is not removed immediately.

The `PUT` operation produces no output.

**2. `GET t key`**

Retrieve an object by its key.

An object is available if it exists in the hash table and its expiration time is strictly greater than the current time:

$$expire > t$$

If the object exists and has not expired, print:

`HIT value`

If the object does not exist or has expired, print:

`MISS`

The `GET` operation does not remove an entry from the hash table, even if it has expired. Physical removal is performed by the `CLEAN` operation.

**3. `CLEAN t`**

Remove all current entries whose expiration time is less than or equal to `t`.

While the minimum record in the heap has an expiration time less than or equal to `t`, extract it from the heap.

For each extracted record, check:

- whether the corresponding key exists in the hash table;
- whether the version in the heap record matches the current version of the entry in the hash table.

If both conditions are satisfied, remove the object from the hash table and increment the number of removed objects.

If the record is stale or the corresponding object no longer exists, simply discard the heap record without incrementing the counter.

Print the number of objects actually removed from the cache.

Important: an object is considered expired when its expiration time is equal to the current time.

## Input Format

The first line contains an integer `Q` — the number of operations.

Each of the following `Q` lines contains one command of one of the following types:

- `PUT t key value ttl`
- `GET t key`
- `CLEAN t`

All command fields are separated by spaces.

It is guaranteed that:

- operation timestamps `t` are non-decreasing;
- keys are case-sensitive;
- keys and values do not contain spaces;
- every `PUT` operation has a positive `ttl`;
- the result of `t + ttl` does not exceed the specified limit.

## Output Format

For each operation:

- `PUT` — print nothing;
- `GET` — print `HIT value` or `MISS`;
- `CLEAN` — print the number of objects actually removed.

Each result must be printed on a separate line. The order of the results must match the order of the operations.

## Constraints

$$1 \le Q \le 2 \cdot 10^5$$

$$0 \le t \le 10^{18}$$

$$1 \le ttl \le 10^{18}$$

$$t + ttl \le 10^{18}$$

The length of `key` and `value` is between 1 and 50 characters.

Keys and values contain only Latin letters, digits, `_` and `-`.

A 64-bit integer type must be used to store expiration times and version numbers.