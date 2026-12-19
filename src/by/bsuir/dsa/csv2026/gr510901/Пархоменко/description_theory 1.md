# Brief Theory

## Changes in demand

A reservation $[l,r)$ adds $1$ to the change in demand at time $l$ and subtracts $1$ at time $r$. Canceling the reservation applies the opposite changes. All changes at the same timestamp are summed. This lets a reservation ending exactly when another one starts free its runner for the new reservation.

Sort the distinct endpoints from all `ADD` operations and replace each endpoint with its index in this order. Demand is constant between consecutive endpoints. At each endpoint, demand equals the sum of changes from the start of the timeline up to and including that endpoint. The peak demand is therefore the maximum prefix sum, allowing an empty prefix with value $0$.

## Segment tree

Each node stores the sum of changes $S$ and the maximum prefix sum $P$ over its segment. For a leaf with value $d$, we have $S=d$ and $P=\max(0,d)$. Combine the left and right children using the following formulas:

$$
S=S_{\mathrm{left}}+S_{\mathrm{right}},\qquad
P=\max\bigl(P_{\mathrm{left}},\,S_{\mathrm{left}}+P_{\mathrm{right}}\bigr).
$$

Each prefix of the segment either lies entirely in the left half or includes the entire left half and continues into the right half. The formula therefore preserves the node invariant. Adding or canceling a reservation changes two leaves. Once their ancestors have been recomputed, the root holds the answer to `PEAK`.

The peak number of simultaneous reservations is a lower bound on the number of runners needed. That many runners also suffice. Process reservation starts in chronological order and release runners for completed reservations first. At each start time, there are enough free runners for all reservations starting then. Otherwise, the number of simultaneous reservations would exceed the peak.

Preparing the coordinates and processing all operations takes $O(Q\log(Q+1))$ time. Each `PEAK` takes $O(1)$ time, and each `ADD` or `CANCEL` takes $O(\log(Q+1))$ time. Auxiliary space is $O(Q)$. Timestamps up to $10^{12}$ should be stored in a 64-bit integer type.