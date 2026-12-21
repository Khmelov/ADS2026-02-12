# Microservice Startup Orchestrator

## Context and Problem Statement

In a cloud infrastructure management system (similar to Docker Compose or Kubernetes), you need to automate the startup sequence of a cluster consisting of \(N\) microservices. Each service is identified by a unique string name \(S_i\) and has a cold-start initialization time \(T_i\) (in milliseconds) required before it can accept incoming requests.

There are \(M\) directed dependencies between services of the form `A -> B`, meaning that service `B` cannot begin starting until service `A` has completely finished its initialization.

As the number of microservices scales up to \(N \le 10^5\), manual startup ordering becomes error-prone and leads to two critical failures:
1. **Deadlock:** a configuration mistake introduces a cyclic dependency (e.g., `A -> B -> C -> A`), causing the deployment pipeline to hang indefinitely.
2. **Non-determinism and resource underutilization:** launching services sequentially ignores parallelism and inflates deployment time, while picking ready services in an arbitrary order breaks log reproducibility.

You need to implement a scheduler that:
* Validates the dependency configuration for cycles. If any cycle exists, it outputs `CYCLE_DETECTED`.
* Otherwise, computes the **minimum total startup time** for the entire cluster (assuming every service starts immediately once all its prerequisites have finished, with unlimited parallel workers) and produces a **deterministic startup order**: whenever multiple services have zero remaining unfinished dependencies, the service with the **lexicographically smallest name** (in standard ASCII order) is always queued first.

## Input Format

The first line contains two integers \(N\) and \(M\) (\(1 \le N \le 10^5\), \(0 \le M \le 2 \cdot 10^5\)) — the number of microservices and the number of dependencies.

The next \(N\) lines describe the services in the format `name time`, where `name` is a non-empty string of lowercase Latin letters, digits, and hyphens of length \(1\) to \(32\), and `time` (\(1 \le T_i \le 10^9\)) is the initialization duration in milliseconds. All service names are guaranteed to be distinct.

The following \(M\) lines each describe a dependency in the format `u -> v`, where `u` and `v` are valid service names from the list above. A dependency `u -> v` means `u` must finish before `v` can start. Duplicate dependencies and self-loops (`u -> u`, which form a cycle of length \(1\)) are allowed.

## Output Format

If the dependency graph contains at least one cycle, print a single line:
`CYCLE_DETECTED`

Otherwise, print two lines:
1. On the first line, a single integer \(T_{total}\) — the minimum time (in milliseconds) required for all \(N\) microservices to finish initialization.
2. On the second line, \(N\) space-separated service names in their deterministic startup queue order.

## Constraints

* Time limit: \(2.0\) s
* Memory limit: \(256\) MB

## Example 

### Input
```text
5 5
api-gateway 150
auth-service 200
billing-service 300
postgres-db 500
redis-cache 100
postgres-db -> auth-service
postgres-db -> billing-service
redis-cache -> auth-service
auth-service -> api-gateway
billing-service -> api-gateway
```

### Output
```text
950
postgres-db redis-cache auth-service billing-service api-gateway
```

### Explanation for Example 
* Initially, `postgres-db` (\(500\) ms) and `redis-cache` (\(100\) ms) have no prerequisites. Alphabetically, `postgres-db` is chosen first, followed by `redis-cache`.
* `auth-service` waits for both `postgres-db` (\(500\)) and `redis-cache` (\(100\)), so it starts at \(500\) ms and finishes at \(500 + 200 = 700\) ms.
* `billing-service` waits only for `postgres-db` (\(500\)), starting at \(500\) ms and finishing at \(500 + 300 = 800\) ms.
* Once `postgres-db` and `redis-cache` are processed, both `auth-service` and `billing-service` become ready; `auth-service` comes first alphabetically.
* Finally, `api-gateway` waits for both `auth-service` (\(700\)) and `billing-service` (\(800\)), starting at \(800\) ms and finishing at \(800 + 150 = 950\) ms.

## Example 2

### Input
```text
3 3
service-a 100
service-b 200
service-c 150
service-a -> service-b
service-b -> service-c
service-c -> service-a
```

### Output
```text
CYCLE_DETECTED
```