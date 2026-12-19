# Reclaiming Disk Space by Removing Docker Images

A continuous integration (CI) server is running low on disk space. Each application build leaves Docker images on the server. Before the next build, the team needs to determine how much disk space can be reclaimed by removing them sequentially.

The sum of the sizes of the removed images may significantly exceed the amount of space actually reclaimed. For example, several application versions may share a common base image and the same dependency layer. Multiple tags, such as `api:latest` and `api:build-42`, may also refer to the same image.

When the number of images is large, rechecking all dependencies after each removal becomes computationally expensive.

Process a sequence of local tag removal requests and determine the amount of disk space reclaimed in bytes after each request.

## Removal Rules

- Each tag refers to exactly one image.
- An image may have multiple tags.
- An image is deleted when its last tag is removed.
- Each layer is stored only once, regardless of the number of images using it.
- A layer is freed when the last image using it is deleted.
- Removing an already deleted tag has no effect.

Only layer sizes are considered. Assume that neither containers nor the build cache retain any layers. No new images or tags are created while processing requests.

## Input

The first line contains four integers $n$, $m$, $t$, and $q$, representing the numbers of images, layers, tags, and requests, respectively.

Images, layers, and tags are numbered independently starting from $1$.

The second line contains $m$ integers $s_1, s_2, \ldots, s_m$, representing layer sizes in bytes.

The next $n$ lines describe the images. The line corresponding to image $i$ contains an integer $k_i$ followed by $k_i$ distinct IDs of the layers used by that image.

The next line contains $t$ integers $a_1, a_2, \ldots, a_t$, where $a_j$ is the ID of the image referenced by tag $j$.

The last line contains $q$ tag IDs in removal order. IDs may repeat.

Initially, every image has at least one tag, and every layer is used by at least one image.

## Output

Print $q$ lines.

On line $r$, print the number of bytes reclaimed as a direct result of processing request $r$.

If no layer was freed, print $0$.

## Constraints

- $1 \le n \le t \le 2 \cdot 10^5$
- $1 \le m, q \le 2 \cdot 10^5$
- $1 \le s_i \le 10^{12}$
- $1 \le k_i \le m$
- $\sum_{i=1}^{n} k_i \le 10^6$
- $1 \le a_j \le n$

Layer IDs belong to the range $[1,m]$, and tag IDs in requests belong to the range $[1,t]$.

## Example

### Input

```text
3 4 4 5
80000000 400000000 50000000 70000000
3 1 2 3
3 1 2 4
1 1
1 1 2 3
1 3 1 2 4
```

### Output

```text
0
70000000
0
450000000
80000000
```

### Explanation

1. Tag $1$ is removed. Image $1$ still has tag $2$, so no space is reclaimed.
2. Tag $3$ is removed. Image $2$ is deleted along with layer $4$. Layers $1$ and $2$ remain in use.
3. Tag $1$ has already been removed. The system state remains unchanged.
4. Tag $2$ is removed. Image $1$ is deleted, freeing layers $2$ and $3$ with a combined size of $450\,000\,000$ bytes.
5. Tag $4$ is removed. The last image is deleted, freeing layer $1$ of size $80\,000\,000$ bytes.