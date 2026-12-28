# Scenario

A student uses paid digital services such as GitHub Copilot, music and
video streaming platforms, cloud storage, development tools, and other
subscriptions. Each service has a monthly price and a usefulness score.
The student assigns this integer score personally: a higher score means
that the service is more valuable for studying and working.

For the next month, the student can spend at most `B` monetary units on
all subscriptions. Choose a set of subscriptions whose total price does
not exceed the budget and whose total usefulness is as large as
possible.

Each service must be either subscribed to for the whole month or not
subscribed to at all. A subscription cannot be partially purchased or
selected more than once. Different services are considered different
items, even if they have the same price and usefulness.

Print the **maximum total usefulness** of a valid selection. The
selected services themselves do not need to be printed. If no
subscription fits the budget, the answer is `0`.