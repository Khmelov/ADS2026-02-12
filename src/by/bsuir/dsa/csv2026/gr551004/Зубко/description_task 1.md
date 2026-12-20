# Tab Is Too Clever

The terminal keeps a history of $n$ distinct commands, most recent first. Each query starts with an empty input line. Each of the following actions costs one keystroke.

* Press a letter from `a` to `z` to append it to the line.
* Press `Backspace` to delete the last letter. If the line is empty, nothing happens.
* Press `Tab`. The first press saves the current line and replaces it with the first command in the history that starts with the saved text. Each consecutive press of `Tab` shows the next match in history order. After the last match, the list wraps around to the first.

An empty line matches every command. An exact match also counts. If there are no matches, `Tab` leaves the line unchanged.

Typing a letter or pressing `Backspace` edits the text currently on the screen and ends the cycle. The next `Tab` starts a new search using the edited line.

For each query, find the minimum number of keystrokes needed to display the requested word. There is no need to press `Enter`. Queries are independent and the history never changes.

## Input

The input is a single line of space-separated tokens. The first two integers are $n$ and $q$ ($1 \le n, q \le 100000$). They are followed by $n$ commands from newest to oldest, then $q$ queries. Each command and each query is a nonempty word made up of lowercase English letters.

Queries may repeat and need not appear in the history. The total length of all $n+q$ words does not exceed $200000$.

## Output

Print $q$ space-separated integers on a single line, giving the minimum number of keystrokes for each query in input order.

## Example

### Input

```text
6 5 gradlew git grep graph gradlebuild gradletest gradlebuild gradle grep gradlex gradletest
```

### Output

```text
4 2 3 3 4
```

For the first query, my classmate pressed `Tab`, `Backspace`, `Tab`, `Tab`. Here is what the screen showed after each keystroke.

```text
gradlew -> gradle -> gradlew -> gradlebuild
```

After the third keystroke we see `gradlew` again. This time we are cycling only through commands starting with `gradle`. Pressing `Tab` twice at the very start would have shown `git`.