# What Tab Remembers

In the example, `gradlew` appears on the screen twice. If we store only the visible text, pressing `Tab` from that word could lead to either `git` or `gradlebuild`. A search would then claim we can type `gradlebuild` in two keystrokes. Try doing that under the rules of the problem.

## The trie

Build a trie of all commands and queries. The root represents the empty line. Moving to a child appends a letter, and moving to the parent deletes one.

At each node, keep a list of matching commands in history order. A command of length $k$ belongs to exactly $k+1$ lists, including the list at the root. If $H$ is the total length of the commands, all lists together contain just $H+n$ entries.

## Breadth-first search

An ordinary trie node represents a line after editing. Each list entry is a separate state with two links. One points to the command on the screen, the other to the next suggestion.

The first `Tab` goes to the head of the list. Each consecutive `Tab` advances one entry. We can omit the wraparound edge since a full cycle spends keystrokes to return to the same state. A letter or `Backspace` always leads to the ordinary trie node for the edited text.

Could leaving the trie help? A string outside it has no suggestions, so we must return through the same node. If the goal was just to end a cycle, we can delete the last letter of the displayed command and type it again in two keystrokes. Every command is nonempty.

Each edge costs one keystroke. Run BFS once from the root. The first state removed from the queue that displays a given word gives its minimum cost. A suggestion needs no confirmation.

Let $S$ be the total length of all words. The trie has at most $S+1$ nodes, giving at most $S+1+H+n$ states including the lists. For a fixed alphabet, both time and space are $O(S)$.