# Browser Cache Management

Difficulty: `medium`

## Problem Statement

When loading web pages, a browser retrieves various resources from a server, including images, stylesheets, scripts, fonts, and other files. To reduce network traffic and accelerate subsequent page loads, the browser stores previously downloaded resources in a cache.

However, the amount of memory allocated to the cache is limited. When there is insufficient free space, the browser must determine which resources to remove.

Consider a simplified browser cache model using the LRU (Least Recently Used) replacement policy, which removes the least recently accessed resources first.

Unlike a model limited by the number of stored elements, the capacity of this cache is measured in bytes, and resources may have different sizes.

A browser has a cache with a capacity of $C$ bytes. Initially, the cache is empty.

A log containing $N$ consecutive resource requests is given. Each resource is characterized by an identifier and a size in bytes.

Each request is processed according to the following rules:

1. If the resource is already in the cache, it is accessed without downloading it from the network and becomes the most recently used resource.
2. If the resource is not in the cache, it is downloaded from the network.
   - If the resource size exceeds the cache capacity, the resource is not cached. The cache contents and the access order of previously cached resources remain unchanged.
   - Otherwise, if there is insufficient free space, the least recently used resources are removed one by one until enough space becomes available. The downloaded resource is then cached and becomes the most recently used resource.

The size of each resource remains unchanged throughout the processing of the request log.

Determine the number of network downloads, the total amount of downloaded data, and the number of cache evictions.

These metrics can be used to evaluate the effectiveness of the selected caching policy.

## Input

The first line contains two integers $N$ and $C$ — the number of requests and the cache capacity in bytes.

Each of the following $N$ lines contains two integers $id_i$ and $s_i$ — the identifier of the requested resource and its size in bytes.

Requests are processed in the order in which they appear in the input.

Any two requests with the same resource identifier have the same resource size.

## Constraints

- $0 \leq N \leq 2 \cdot 10^5$;
- $0 \leq C \leq 10^{12}$;
- $1 \leq id_i \leq 10^9$;
- $1 \leq s_i \leq 10^9$.

All input values are integers.

The total amount of downloaded data may exceed the range of a signed 32-bit integer.

## Output

Print three space-separated integers:

- $M$ — the number of network downloads;
- $T$ — the total amount of data downloaded from the network, in bytes;
- $E$ — the number of cache evictions.

Each subsequent download of a previously evicted resource is counted as a separate network download.

Resources exceeding the cache capacity contribute to $M$ and $T$ but do not increase $E$.

If the request log is empty, print `0 0 0`.

## Example 1

**Input**

```
7 100
1 40
2 30
1 40
3 50
2 30
4 120
1 40
```

**Output**

```
6 310 3
```

### Explanation

| Request | Network download | Cache from oldest to newest | Used bytes |
|---|---|---|---:|
| 1 | Yes | 1 | 40 |
| 2 | Yes | 1, 2 | 70 |
| 1 | No | 2, 1 | 70 |
| 3 | Yes | 1, 3 | 90 |
| 2 | Yes | 3, 2 | 80 |
| 4 | Yes | 3, 2 | 80 |
| 1 | Yes | 2, 1 | 70 |

Resource 4 has a size of 120 bytes and therefore cannot be stored in a cache with a capacity of 100 bytes.

There are 6 network downloads and 3 cache evictions.

The total amount of downloaded data is:

$$
T = 40 + 30 + 50 + 30 + 120 + 40 = 310.
$$

## Example 2

**Input**

```
4 100
1 20
2 30
3 40
4 90
```

**Output**

```
4 180 3
```

### Explanation

Before the fourth resource is downloaded, the cache contains 90 bytes of data. To store the new 90-byte resource, all three previously cached resources must be evicted.

## Example 3

**Input**

```
0 100
```

**Output**

```
0 0 0
```