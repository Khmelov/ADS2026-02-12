
## Greedy choice

Let $p$ be the position of the first missing message. Request the range $[p,\min(n,p+k-1)]$.

Every recovery plan must include a request covering $p$. Its right endpoint cannot exceed $p+k-1$. Replace that request with the chosen range. All positions to the left of $p$ are already covered, and no messages to the right are lost. Thus the greedy choice preserves optimality. Repeating the argument for the next gap gives the minimum number of requests.

## Counting requests for an entire gap

Sort the stored ranges by their left endpoints. Append a sentinel range $[n+1,n+1]$ to handle a possible gap at the end of the chat.

Initially, $p=1$. Before processing each range $[l,r]$, all positions before $p$ are covered, and $p$ itself has not yet been accounted for. If $p<l$, there are $l-p$ missing messages before the range. They require

$$
c=\left\lceil\frac{l-p}{k}\right\rceil
$$

requests. Add $c$ to the answer and advance $p$ by $ck$. The last request may span the entire stored range and cover part of the next gap. In all cases, update $p=\max(p,r+1)$.

Sorting takes $O(m\log m)$ time for $m\ge 2$. The scan takes $O(m+1)$ time and the algorithm uses $O(m+1)$ space. Use 64-bit integers for positions and the answer.