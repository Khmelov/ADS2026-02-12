# Campus Lights

The booths stand along a circular path of length L metres around a pond. Positions are measured clockwise from the bridge. Each string starts at any booth and runs clockwise along the path. It lights every booth on its arc, including both endpoints. Strings may cross position 0 and overlap. Any spare length can be coiled up at the last booth.

Find the smallest integer length per string that lets the council light every booth. A string of length 0 lights only its starting booth.

## Input

One line of space-separated integers. The first three are N, K and L, followed by N distinct booth positions in any order. N is the number of booths and K is the number of available strings.

- ` 1 <= K <= N <= 2000 `
- ` N <= L <= 1000000000 `
- Each position is between 0 and L − 1 inclusive.

## Output

Print one integer, the minimum length in metres per string.

## Example

Input

    5 2 20 1 3 9 12 19

Output

    4

The first string runs 4 metres from 19 to 3 across the bridge, lighting booth 1 along the way. The second runs from 9 to 12. A string of length 3 can cover at most two booths, so two such strings would leave at least one booth in the dark.