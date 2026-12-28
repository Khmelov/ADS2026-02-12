# Marketplace Order Book Engine

A large digital-item marketplace (similar to *Steam Community Market*) processes a stream of user buy and sell orders for a fungible item. During major in-game events, hundreds of thousands of requests arrive per minute. Scanning active orders linearly in $O(N)$ per request or removing cancelled orders by linear search degrades throughput to $O(N^2)$ and stalls trade execution.

Your task is to implement a fast matching engine (limit order book) that processes a sequence of $N$ events:

- `BUY id price qty` — place a buy order for up to `qty` units at a price no higher than `price`.
- `SELL id price qty` — place a sell order for up to `qty` units at a price no lower than `price`.
- `CANCEL id` — cancel the remaining unfulfilled quantity of the active order with identifier `id`.

Events arrive one by one at timestamps $t = 1, 2, \dots, N$ and are processed immediately:

1. **Processing `BUY id price qty`.** While the incoming order still has remaining quantity and there is at least one active sell order with price $\le \text{price}$, pick the best active sell order: the one with the **minimum price**, breaking ties in favor of the order **placed earlier** (smaller arrival timestamp $t$). Execute a trade of volume $\text{traded} = \min(\text{qty}_{\text{rem}}, \text{sell}_{\text{rem}})$ at the **price of the passive (resting) sell order**. If any unfulfilled quantity remains after all possible matches, insert the remainder into the order book as an active buy order.
2. **Processing `SELL id price qty`.** Symmetrically, while the incoming order still has remaining quantity and there is at least one active buy order with price $\ge \text{price}$, pick the best active buy order: the one with the **maximum price**, breaking ties in favor of the order **placed earlier**. Execute a trade of volume $\text{traded} = \min(\text{qty}_{\text{rem}}, \text{buy}_{\text{rem}})$ at the **price of the passive (resting) buy order**. Any remaining quantity is inserted into the order book as an active sell order.
3. **Processing `CANCEL id`.** If an active order with identifier `id` is currently in the order book (has positive remaining quantity), remove its remaining quantity from the book. If no order with this `id` exists, or it was already completely filled or cancelled earlier, ignore the command.

*(Assumptions: marketplace fees are ignored, all prices and quantities are integers, and partial order fills are allowed.)*

## Input

The first line contains a single integer $N$ — the number of events ($1 \le N \le 20\,000$).

Each of the following $N$ lines describes one event in one of the formats:
- `BUY id price qty`
- `SELL id price qty`
- `CANCEL id`

Constraints:
- $1 \le \text{id} \le 10^9$; all `id` values across `BUY` and `SELL` commands are pairwise distinct;
- $1 \le \text{price} \le 10^6$;
- $1 \le \text{qty} \le 5 \cdot 10^8$.

## Output

Print four space-separated integers:

$$
\text{totalUnits} \quad \text{totalTurnover} \quad \text{bestBid} \quad \text{bestAsk}
$$

where:
- $\text{totalUnits}$ is the total number of item units traded across all executions;
- $\text{totalTurnover}$ is the total monetary turnover across all trades (the sum of $\text{traded} \times \text{executionPrice}$ over all trades);
- $\text{bestBid}$ is the highest price among remaining active buy orders after all $N$ events, or `-1` if no active buy orders remain;
- $\text{bestAsk}$ is the lowest price among remaining active sell orders after all $N$ events, or `-1` if no active sell orders remain.

## Example

**Input**

```text
7
SELL 10 100 5
SELL 11 95 3
BUY 12 100 6
SELL 13 105 4
BUY 14 98 5
CANCEL 10
BUY 15 99 2
```

**Output**

```text
6 585 99 105
```

### Example Explanation

1. Orders `SELL 10` (price $100$, qty $5$) and `SELL 11` (price $95$, qty $3$) enter the book.
2. `BUY 12` (price $100$, qty $6$) arrives. First, the cheaper `SELL 11` matches: $3$ units at price $95$ (turnover $+285$). The remaining $3$ units match against `SELL 10` at price $100$ (turnover $+300$), leaving $2$ units on `SELL 10`.
3. `SELL 13` ($105 \times 4$) and `BUY 14` ($98 \times 5$) do not cross ($100 > 98$) and stay in the book.
4. `CANCEL 10` removes the remaining $2$ units of `SELL 10`; `SELL 13` at price $105$ becomes the best sell order.
5. `BUY 15` ($99 \times 2$) does not cross $105$ and stays in the book.
6. In total, $6$ units were traded for $585$, the highest remaining buy price is $99$, and the lowest remaining sell price is $105$.