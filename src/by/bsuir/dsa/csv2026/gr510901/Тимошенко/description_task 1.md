# Adaptive RGB Lighting from an Audio Spectrum

A lighting editor gets $16$ band levels per millisecond. Compute RGB before downsampling to $100$ Hz to capture short hits. Rescanning windows in $O(N(K+H))$ time is too costly.

## Input

The first line gives $N,K,H,D$ separated by spaces — frame count, hue and peak window sizes and maximum brightness drop per frame. Each line $q\ a_1\ldots a_{16}$ then gives $q$ copies of a spectrum from bass to treble. All values are integers, $\sum q=N$. Adjacent spectra may match.

$1\le N\le 2\cdot10^5$, $1\le K,H,q\le N$, $1\le D\le65535$, $0\le a_{ij}\le65535$.

## Calculation

Process every frame, including repeats. Let $a_{ij}$ be the level of band $j$ in frame $i$. Indices start at one. $W_i(w)=\{\max(1,i-w+1),\ldots,i\}$.

$$
L_i=\left\lfloor\sqrt{\frac{1}{16}\sum_{j=1}^{16}a_{ij}^2}\right\rfloor,\quad
P_i=\max_{t\in W_i(H)}L_t.
$$

$$
B_0=0,\qquad B_i=\max(P_i,B_{i-1}-D).
$$

Peak expiry never raises gain. For R, G, B sum bands $J_c$ from 1 to 6, 6 to 11 and 11 to 16 respectively, inclusive.

$$
S_{i,c}=\sum_{t\in W_i(K)}\sum_{j\in J_c}a_{tj},\quad M_i=\max_c S_{i,c}.
$$

Let $i'$ be the latest index $t\le i$ with $M_t>0$. Until one exists, the color is black $(0,0,0)$. Otherwise compute each component by multiplying before dividing.

$$
Y_{i,c}=\left\lfloor\frac{B_i S_{i',c}}{M_{i'}}\right\rfloor.
$$

## Output

For each maximal run of $m$ identical colors print a space-separated line $m\ R\ G\ B$. Merge after rounding even across input runs. Output exactly $N$ frames.

2 s, 256 MiB. Code review requires online processing in $O(N)$ time and $O(K+H)$ space.

## Example

**Input**

```text
6 2 2 30
1 240 240 240 240 0 0 0 0 0 0 0 0 0 0 0 0
1 0 0 0 0 0 0 0 0 0 0 0 240 240 240 240 0
4 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
```

**Output**

```text
1 120 0 0
1 120 0 120
1 0 0 120
1 0 0 90
1 0 0 60
1 0 0 30
```

The peak is $120$ in frame 3, then blue fades by $30$ per step.