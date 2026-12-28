# Webhook Retry Scheduler

## Context and Problem Statement

Modern web services use webhooks to exchange notifications between independent systems. For example, a payment service may send an online store a notification about a successful order payment.

However, the receiving service is not always available: its server may be temporarily overloaded, undergoing maintenance, or experiencing network problems. In such cases, the sender stores the notification and schedules another delivery attempt.

When the number of notifications grows, the system needs an efficient way to manage retry tasks. It must quickly add new tasks, cancel unnecessary deliveries, and select the task with the earliest scheduled retry time.

A naive approach that scans all scheduled tasks before every delivery becomes inefficient under a large event load and may cause processing delays.

Your task is to implement a simplified webhook retry scheduler using a priority queue.

Each task has:
- a unique identifier;
- the earliest time at which it can be sent.

The scheduler supports three operations:

1. `ADD id time` — add a task with identifier `id`, which becomes available for delivery at time `time`.
2. `CANCEL id` — cancel the task with identifier `id`, if it is still in the queue. If no such active task exists, the operation has no effect.
3. `POLL now` — retrieve a task that can be delivered at time `now`.

During a `POLL` operation, the scheduler selects the task with the smallest scheduled time that does not exceed `now`.

If multiple tasks have the same scheduled time, the task with the lexicographically smallest identifier is selected first.

After being selected, a task is removed from the queue and cannot be selected again.

If no available task exists, output `-`.

Cancelled tasks must never appear in the results of `POLL`.

**Important:** operations must be processed in the given order. Time values in commands are not necessarily increasing. The system does not perform actual webhook delivery; it only manages the queue.

## Input Format

The first line contains an integer $Q$ — the number of operations.

Each of the following $Q$ lines contains one of three commands:

- `ADD id time`
- `CANCEL id`
- `POLL now`

Parameters:
- `id` — a unique task identifier consisting of lowercase Latin letters, digits, and the `_` character. Its length is between $1$ and $40$ characters.
- `time` — the earliest time at which the task becomes available for delivery.
- `now` — the current time used for checking task availability.

It is guaranteed that each identifier appears in an `ADD` command at most once in the entire input.

## Output Format

For each `POLL` operation, print one separate line:

- the identifier of the selected task, if an available task exists;
- `-`, if no available task exists.

Do not print anything for `ADD` and `CANCEL` operations.

## Constraints

- $1 \leq Q \leq 2 \cdot 10^5$;
- $0 \leq time, now \leq 10^{18}$;
- identifiers are unique across all `ADD` operations;
- all input commands follow the described format.

A 64-bit integer type must be used to store time values.

## Example

**Input:**
```text
7
ADD pay_2 30
ADD pay_1 20
ADD mail_1 20
POLL 19
POLL 20
POLL 20
POLL 30
```

**Output:**
```text
-
mail_1
pay_1
pay_2
```

## Example Explanation

After the first three operations, the queue contains three tasks.

At time $19$, none of them is available.

At time $20$, both `pay_1` and `mail_1` are available. Since their scheduled times are equal, `mail_1` is selected because its identifier is lexicographically smaller.

The next query selects `pay_1`.

At time $30$, the last task, `pay_2`, becomes available.