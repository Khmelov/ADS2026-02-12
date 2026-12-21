# Request Rate Limiting
Web services provide an application programming interface (API) through which client applications send requests to retrieve and modify data. As the number of users and the frequency of requests increase, the server may experience excessive load, resulting in longer request processing times and reduced service availability.

To prevent such situations, a mechanism called Rate Limiting is used. It allows a maximum number of requests that may be accepted from each client within a specified time interval to be established.

For example, a server may allow each client to send no more than $100$ requests within the last $60$ seconds. If a client exceeds this limit, new requests are temporarily rejected.

Your task is to develop an algorithm for processing an incoming stream of requests that determines whether each request is allowed, taking the configured rate limit into account.

You are given a stream of $N$ API requests. Each request is characterized by a client identifier and an arrival timestamp. Each client has a limit of no more than $K$ accepted requests within any sliding time window of length $T$.

When processing each request, only the previous accepted requests from the same client whose timestamps fall within the interval $(t_i-T,\ t_i]$ must be considered, where $t_i$ is the timestamp of the current request.

If the number of such requests is less than $K$, the current request is accepted. Otherwise, it is rejected. An accepted request is taken into account when processing subsequent requests, while a rejected request does not affect further rate limit checks.
## Input
The first line contains three integers $N$, $K$, and $T$:
- $N$ — the number of requests;
- $K$ — the maximum number of accepted requests from a single client within the time window;
- $T$ — the duration of the time window.
  The next $N$ lines each contain a pair of integers $id_i$ and $t_i$:
- $id_i$ — the identifier of the client who sent the request;
- $t_i$ — the request arrival timestamp.
  It is guaranteed that the request timestamps are given in non-decreasing order.
## Output
  For each input request, print a separate line:
- ACCEPT if the request is accepted;
- REJECT if the request is rejected.
  The order of the output lines must correspond to the order of the input requests.
## Constraints

- $1 \leq N \leq 200\,000$;
- $1 \leq K \leq 10^9$;
- $1 \leq T \leq 10^{18}$;
- $1 \leq id_i \leq 10^9$;
- $0 \leq t_i \leq 10^{18}$.

Additionally, the following condition is guaranteed:

$t_i \leq t_{i+1}$.

Timestamps may be equal. Requests are processed strictly in input order, so each request takes into account the results of processing all previous requests, including those with the same timestamp.