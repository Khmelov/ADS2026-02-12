# Timeout Optimization

You are designing an API Gateway configuration. You have historical data on the execution time of $N$ requests to a downstream service: $A_1, A_2, \dots, A_N$ (in milliseconds).

You need to set a single global timeout $T \ge 0$ (an integer).
- If a request completes in time $A_i \le T$, we "pay" the actual wait time $A_i$ (resource holding cost).
- If the request times out and $A_i > T$, it is aborted. We pay $T$ (resource holding time until abort) plus a fixed business penalty $P$ for the failed request.

You need to find an integer $T$ that minimizes the total cost for all $N$ requests.