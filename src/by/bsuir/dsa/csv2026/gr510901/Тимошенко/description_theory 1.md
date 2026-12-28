**Hue.** Compute the level and three sums once per input run. At each frame subtract the overwritten triple from the running sums and add the new one. The circular buffer starts with zeros, so the sums cover exactly the last $K$ frames or all available frames. Save the hue when $M_i>0$ even if $L_i=0$.

**Peak.** The deque holds increasing indices and decreasing levels. Remove indices $t\le i-H$ from the front and levels $\le L_i$ from the back. Append $(i,L_i)$. The new peak is at least as high as those removed from the back and expires later, so the front holds the maximum.

**Space.** $H$ slots suffice. Strict decrease allows $\min(H,65536)$. Stopping removal at `last >= level` keeps ties and may overflow the smaller deque. A two-stack queue (SWAG) also works but stores every window value.

Each index enters and leaves at most once. Total time is $O(N)$ and space is $O(K+\min(H,65536))$. Use `long` for squares and products. Merge equal colors and flush the last run.