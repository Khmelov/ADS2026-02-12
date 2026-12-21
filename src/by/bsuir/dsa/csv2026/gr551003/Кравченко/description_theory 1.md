## Data Structures

The solution uses a hash table and a binary min-heap.

**Hash table (`HashMap`)**

Stores the current cache entries by key. Each entry contains:

- `value` — the object value;
- `expire` — the TTL expiration time;
- `version` — the current entry version.

The average time complexity of lookup, insertion, and deletion by key is $O(1)$.

**Min-heap (`Min-Heap`)**

Stores expiration records. Each record contains:

- `key` — the object key;
- `expire` — the expiration time;
- `version` — the object version when the record was inserted into the heap.

The heap is ordered by `expire`. Accessing the minimum element takes $O(1)$, while insertion and extraction take $O(\log Q)$.

## Versioning Principle

When an object is updated, its old heap record is not removed. Instead, a new record with a new version number is created.

For example:

1. An object `pageA` is inserted with expiration time `10` and version `1`.
2. `pageA` is updated: its expiration time becomes `15`, and its version becomes `2`.
3. Both records remain in the heap.
4. When the old record is extracted, its version `1` is compared with the current version `2`.
5. Since the versions differ, the object in the hash table is not removed.

This approach is called **lazy deletion**. It avoids searching for and removing arbitrary elements from the heap during every update.

## Data Structure Invariant

For every current entry in the hash table, there is a corresponding heap record with the same key, expiration time, and version.

Stale records may remain in the heap, but they cannot modify the current cache state because the version is always checked before deletion.

## Correctness Argument

The `PUT` operation inserts the current entry into the hash table and its corresponding record into the heap. Therefore, every new version is represented in both data structures.

The `GET` operation checks whether the object exists and whether `expire > t`. Thus, expired objects are never returned.

The `CLEAN` operation extracts all records whose expiration time is less than or equal to `t`. If an extracted record has the same version as the current entry, the current entry is removed. If the versions differ, the extracted record is stale and does not affect the hash table.

Therefore, an updated object cannot be incorrectly removed by an old heap record, and all current expired entries processed by `CLEAN` are removed.

## Complexity Analysis

Each record is inserted into the heap once and extracted at most once. Therefore, the total complexity of all cleanup operations during the entire execution is $O(Q \log Q)$.

**Overall time complexity:** $O(Q \log Q)$.

---