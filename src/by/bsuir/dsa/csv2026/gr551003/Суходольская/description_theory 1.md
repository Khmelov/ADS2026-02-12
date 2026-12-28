One of the classic data structure problems is validating a bracket sequence. At first glance, it seems trivial: every opening bracket must eventually be closed. But when there are multiple types of brackets — `()`, `[]`, `{}` — and they can be nested in arbitrary ways, the problem becomes non-trivial.

This task appears everywhere: from parsing expressions in compilers to validating JSON files. And it is solved using one of the simplest data structures — **the stack**.

## What is a valid bracket sequence

The formal definition is recursive:

*   An empty string is a valid bracket sequence (VBS).
*   If $A$ is a VBS, then `(A)`, `[A]`, and `{A}` are also VBSs.
*   If $A$ and $B$ are VBSs, then their concatenation $AB$ is also a VBS.

Nothing else qualifies as a VBS. For example, `([)]` is not a VBS because the brackets *cross* rather than being properly nested.

This corresponds exactly to the **LIFO** (Last In, First Out) principle — the last element added is the first one to be removed. The data structure that operates on this principle is called a **stack**.

## Algorithm

Initialize an empty stack. Iterate through the string:

1.  If the character is an opening bracket `(`, `[`, or `{` — push it onto the stack.
2.  If the character is a closing bracket `)`, `]`, or `}`:
    *   If the stack is empty — there is nothing to close, so the sequence is invalid.
    *   Otherwise, pop the top element from the stack and check if it matches the current closing bracket. If not, the sequence is invalid.
3.  After processing the entire string, the stack must be empty — otherwise, there are unclosed brackets remaining.